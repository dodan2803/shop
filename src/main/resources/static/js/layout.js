/* =====================================================================
   layout.js: vẽ header và footer chung cho mọi trang KHÁCH.

   Cách dùng trong một trang html:
     <body>
       <div id="site-header"></div>
       <main class="page"><div class="container"> ...nội dung trang... </div></main>
       <div id="site-footer"></div>
       <script src="/js/api.js"></script>
       <script src="/js/layout.js"></script>
       <script> ...code riêng của trang... </script>
     </body>

   Vì sao vẽ bằng JS mà không chép header vào từng file html?
   Chép tay thì 8 trang có 8 bản header; sửa một chữ phải sửa 8 chỗ.
   Ở đây header chỉ viết MỘT lần, trang nào có <div id="site-header"> là có header.
   ===================================================================== */

const ICON_CART = `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/><path d="M1 1h4l2.7 13.4a2 2 0 0 0 2 1.6h9.7a2 2 0 0 0 2-1.6L23 6H6"/></svg>`;
const ICON_USER = `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>`;

function renderHeader() {
    const holder = document.getElementById('site-header');
    if (!holder) return;

    // Giữ lại từ khoá đang tìm trong ô tìm kiếm (khi đang ở products.html?q=...)
    const q = getParam('q') || '';

    holder.outerHTML = `
        <header class="site-header">
            <div class="container header-top">
                <a href="/" class="logo"><span>PC</span>SHOP</a>

                <!-- Form GET: bấm Tìm thì trình duyệt tự mở /products.html?q=<chữ đã gõ> -->
                <form class="search-form" action="/products.html" method="get" role="search">
                    <input type="search" name="q" placeholder="Bạn cần tìm gì? (laptop, RTX 4060...)"
                           value="${escapeHtml(q)}" aria-label="Tìm sản phẩm">
                    <button type="submit">Tìm</button>
                </form>

                <div class="header-actions">
                    <a href="/cart.html" class="header-link cart-link">
                        ${ICON_CART}<span class="label">Giỏ hàng</span>
                        <span class="cart-badge hidden" id="cart-badge">0</span>
                    </a>
                    <!-- Phần này đổi theo trạng thái đăng nhập, xem renderUserArea() -->
                    <div id="user-area" class="header-actions"></div>
                </div>
            </div>
            <nav class="category-nav" aria-label="Danh mục sản phẩm">
                <div class="container"><ul id="category-menu"></ul></div>
            </nav>
        </header>`;

    loadCategoryMenu();
    renderUserArea();
}

/** Menu danh mục: lấy từ GET /api/categories, không viết cứng trong html. */
async function loadCategoryMenu() {
    const menu = document.getElementById('category-menu');
    try {
        const categories = await getCategories();
        const current = getParam('category');
        menu.innerHTML = categories.map(c => `
            <li><a href="/products.html?category=${encodeURIComponent(c.slug)}"
                   class="${c.slug === current ? 'active' : ''}">${escapeHtml(c.name)}</a></li>`
        ).join('');
    } catch {
        menu.innerHTML = '';
    }
}

/** Góc phải header: chưa đăng nhập → nút Đăng nhập; đã đăng nhập → tên + menu. */
async function renderUserArea() {
    const area = document.getElementById('user-area');
    const user = await getCurrentUser();

    if (!user) {
        // Đăng nhập xong thì quay lại đúng trang đang xem (trừ khi đang ở chính trang đăng nhập/đăng ký)
        const onAuthPage = ['/login.html', '/register.html'].includes(location.pathname);
        const next = onAuthPage ? '' : `?next=${encodeURIComponent(location.pathname + location.search)}`;
        area.innerHTML = `
            <a href="/login.html${next}" class="header-link">${ICON_USER}<span class="label">Đăng nhập</span></a>
            <a href="/register.html${next}" class="header-link"><span class="label">Đăng ký</span></a>`;
        return;
    }

    area.innerHTML = `
        <a href="/profile.html" class="header-link">${ICON_USER}<span class="label">${escapeHtml(user.fullName)}</span></a>
        <button type="button" class="header-link" id="logout-btn">Đăng xuất</button>`;

    document.getElementById('logout-btn').addEventListener('click', logout);
    refreshCartBadge();
}

/**
 * Cập nhật số trên biểu tượng giỏ hàng. Bước 4 (giỏ hàng) sẽ gọi hàm này
 * sau khi thêm/xoá sản phẩm. 0 thì ẩn số đi.
 */
function updateCartBadge(count) {
    const badge = document.getElementById('cart-badge');
    if (!badge) return;
    badge.textContent = count;
    badge.classList.toggle('hidden', !count);
}

/**
 * Vẽ MỘT thẻ sản phẩm (ảnh, tên, giá). Dùng ở trang chủ, danh sách, tìm kiếm.
 * product là một phần tử của API danh sách: { id, name, thumbnail, brandName, price, salePrice, inStock }.
 * Trả về chuỗi HTML; nơi gọi tự ghép nhiều thẻ lại: products.map(renderProductCard).join('').
 */
function renderProductCard(product) {
    const onSale = product.salePrice !== null && product.salePrice < product.price;
    const currentPrice = onSale ? product.salePrice : product.price;
    const percent = onSale ? Math.round((product.price - product.salePrice) * 100 / product.price) : 0;

    return `
        <a class="product-card" href="/product.html?id=${product.id}">
            <div class="product-thumb">
                <img src="${escapeHtml(product.thumbnail || '/images/no-image.svg')}"
                     alt="${escapeHtml(product.name)}" loading="lazy">
                ${onSale ? `<span class="discount-tag">-${percent}%</span>` : ''}
                ${product.inStock ? '' : '<span class="soldout-tag">Hết hàng</span>'}
            </div>
            <div class="product-brand">${escapeHtml(product.brandName)}</div>
            <div class="product-name">${escapeHtml(product.name)}</div>
            <div class="product-price">
                <span class="price">${formatPrice(currentPrice)}</span>
                ${onSale ? `<span class="price-old">${formatPrice(product.price)}</span>` : ''}
            </div>
        </a>`;
}

/** Hỏi server giỏ hiện có bao nhiêu món rồi cập nhật số trên biểu tượng giỏ. */
async function refreshCartBadge() {
    try {
        const cart = await api('GET', '/api/cart', undefined, { silent: true });
        updateCartBadge(cart.totalQuantity);
    } catch {
        updateCartBadge(0);
    }
}

/**
 * Nút "Thêm vào giỏ". Chưa đăng nhập thì đưa sang trang đăng nhập rồi quay lại.
 * Chỉ gửi productId và quantity: giá do server tự lấy từ CSDL.
 */
async function addToCart(productId, quantity = 1) {
    const user = await getCurrentUser();
    if (!user) {
        location.href = `/login.html?next=${encodeURIComponent(location.pathname + location.search)}`;
        return;
    }
    const cart = await api('POST', '/api/cart/items', { productId, quantity });  // lỗi (hết hàng...) api() tự báo
    updateCartBadge(cart.totalQuantity);
    showToast('Đã thêm vào giỏ hàng', 'success');
}

function renderFooter() {
    const holder = document.getElementById('site-footer');
    if (!holder) return;

    holder.outerHTML = `
        <footer class="site-footer">
            <div class="container">
                <div class="footer-grid">
                    <div>
                        <h4>PC SHOP</h4>
                        <p>Máy tính, laptop và linh kiện chính hãng.</p>
                        <p class="muted">Bài tập lớn môn Công nghệ Web.</p>
                    </div>
                    <div>
                        <h4>Hỗ trợ khách hàng</h4>
                        <p>Tư vấn cấu hình miễn phí</p>
                        <p>Giao hàng toàn quốc</p>
                        <p>Đổi trả trong 7 ngày</p>
                    </div>
                    <div>
                        <h4>Liên hệ</h4>
                        <p>Hotline: 1900 0000 (8h–21h)</p>
                        <p>Email: hotro@pcshop.local</p>
                    </div>
                </div>
                <div class="footer-bottom">© ${new Date().getFullYear()} PC SHOP</div>
            </div>
        </footer>`;
}

// Chạy ngay khi file được nạp. Thẻ <script> đặt cuối <body> nên lúc này
// các <div id="site-header"> / "site-footer" đã có sẵn trên trang.
renderHeader();
renderFooter();
