/* =====================================================================
   admin-layout.js: khung chung cho mọi trang trong /admin/ (menu trái + thanh trên).

   Cách dùng trong một trang admin:
     <body>
       <div class="admin-shell">
         <aside id="admin-sidebar" class="admin-sidebar"></aside>
         <div class="admin-content">
           <div id="admin-topbar" class="admin-topbar"></div>
           <main class="admin-main"> ...nội dung trang... </main>
         </div>
       </div>
       <script src="/js/api.js"></script>
       <script src="/js/admin-layout.js"></script>
       <script> ...code riêng của trang... </script>
     </body>

   Mở trang mà không phải admin: requireAdmin() chuyển đi trước khi vẽ gì.
   ===================================================================== */

const ADMIN_MENU = [
    { href: '/admin/dashboard.html',  label: 'Tổng quan' },
    { href: '/admin/products.html',   label: 'Sản phẩm' },
    { href: '/admin/categories.html', label: 'Danh mục & hãng' },
    { href: '/admin/orders.html',     label: 'Đơn hàng' },
    { href: '/admin/users.html',      label: 'Người dùng' },
];

/**
 * Trang admin gọi: const admin = await adminReady;
 * rồi mới tải dữ liệu, để không gọi API admin khi chưa chắc là admin.
 */
const adminReady = (async () => {
    const admin = await requireAdmin();

    document.getElementById('admin-sidebar').innerHTML = `
        <a href="/admin/dashboard.html" class="logo"><span>PC</span>ADMIN</a>
        <ul class="admin-menu">
            ${ADMIN_MENU.map(item => `
                <li><a href="${item.href}"
                       class="${location.pathname === item.href ? 'active' : ''}">${item.label}</a></li>`
            ).join('')}
        </ul>`;

    document.getElementById('admin-topbar').innerHTML = `
        <a href="/" class="btn btn-sm">Xem trang khách</a>
        <span>Xin chào, <strong>${escapeHtml(admin.fullName)}</strong></span>
        <button type="button" class="btn btn-sm" id="admin-logout">Đăng xuất</button>`;

    document.getElementById('admin-logout').addEventListener('click', logout);
    return admin;
})();
