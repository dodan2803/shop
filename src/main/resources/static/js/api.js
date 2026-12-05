/* =====================================================================
   api.js: các hàm dùng chung cho MỌI trang. Nạp file này TRƯỚC các file js khác.

   Hàm chính:
     api(method, url, body, options)  gọi API của server, trả về dữ liệu JSON
     getCurrentUser()                 ai đang đăng nhập (null nếu chưa)
     getCategories()                  danh sách danh mục (chỉ gọi server một lần)
     getParam(name)                   đọc tham số trên đường dẫn (?q=asus)
     getSafeNext()                    trang cần quay lại sau khi đăng nhập (?next=...)
     requireLogin() / requireAdmin()  chặn trang nếu chưa đăng nhập / không phải admin
     showToast(message, type)         hiện thông báo nổi góc phải
     formatPrice(number)              25990000 → "25.990.000₫"
     escapeHtml(text)                 chống chèn mã HTML khi in dữ liệu ra trang
   ===================================================================== */

/**
 * Gọi API của server.
 *
 * Ví dụ:
 *   const categories = await api('GET', '/api/categories');
 *   const user = await api('POST', '/api/auth/login', { email, password });
 *
 * - Thành công: trả về dữ liệu JSON server gửi về (hoặc null nếu server không gửi gì).
 * - Lỗi: server luôn trả { "message": "..." }; hàm này hiện câu đó lên màn hình
 *   rồi NÉM lỗi ra, để code phía sau dừng lại. Lỗi có thêm thuộc tính .status (401, 404...).
 * - options.silent = true: không tự hiện thông báo (khi trang muốn tự xử lý lỗi).
 *
 * Cookie phiên đăng nhập (JSESSIONID): trình duyệt TỰ gửi kèm vì trang và API
 * cùng một địa chỉ (localhost:8080). Không phải tự lưu hay gửi id người dùng.
 */
async function api(method, url, body, options = {}) {
    const request = { method, headers: {} };

    if (body !== undefined) {
        request.headers['Content-Type'] = 'application/json';
        request.body = JSON.stringify(body);
    }

    let response;
    try {
        response = await fetch(url, request);
    } catch (networkError) {
        // fetch chỉ ném lỗi khi KHÔNG kết nối được (server tắt, mất mạng)
        const error = new Error('Không kết nối được tới máy chủ');
        error.status = 0;
        if (!options.silent) showToast(error.message, 'error');
        throw error;
    }

    // Đọc nội dung trả về. Có API không trả gì (body rỗng) nên đọc dạng chữ trước.
    const text = await response.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = null;
        }
    }

    // response.ok = mã 200..299. Mã khác (400, 401, 403, 404, 500...) là lỗi.
    if (!response.ok) {
        const message = (data && data.message) || `Có lỗi xảy ra (mã ${response.status})`;
        const error = new Error(message);
        error.status = response.status;
        if (!options.silent) showToast(message, 'error');
        throw error;
    }

    return data;
}

/* ---------------------------------------------------------- đăng nhập */

// Lưu kết quả /api/auth/me trong lúc trang đang mở, để header và trang
// cùng hỏi mà chỉ tốn MỘT lần gọi server.
let currentUserPromise = null;

/**
 * Người đang đăng nhập: { id, fullName, email, phone, role } hoặc null.
 * Chỉ để GIAO DIỆN biết nên hiện gì. Việc chặn thật nằm ở server.
 */
function getCurrentUser() {
    if (!currentUserPromise) {
        currentUserPromise = api('GET', '/api/auth/me', undefined, { silent: true })
            .catch(() => null); // 401 = chưa đăng nhập: không phải lỗi, trả null
    }
    return currentUserPromise;
}

/** Gọi sau khi đăng nhập / đăng xuất để lần sau hỏi lại server. */
function clearCurrentUser() {
    currentUserPromise = null;
}

/**
 * Trang bắt buộc đăng nhập (giỏ hàng, đơn hàng...). Đặt ở đầu code của trang:
 *   const user = await requireLogin();
 * Chưa đăng nhập: chuyển sang trang đăng nhập, đăng nhập xong quay lại đúng trang này.
 */
async function requireLogin() {
    const user = await getCurrentUser();
    if (!user) {
        const next = encodeURIComponent(location.pathname + location.search);
        location.href = `/login.html?next=${next}`;
        return new Promise(() => {}); // dừng code phía sau trong lúc trình duyệt chuyển trang
    }
    return user;
}

/**
 * Trang quản trị. Không phải admin thì về trang chủ.
 * Chỉ cho đẹp: dù ai đó tắt JavaScript hay gõ thẳng API, interceptor ở server vẫn chặn.
 */
async function requireAdmin() {
    const user = await requireLogin();
    if (user.role !== 'ADMIN') {
        location.href = '/';
        return new Promise(() => {});
    }
    return user;
}

/**
 * Trang cần quay lại sau khi đăng nhập/đăng ký, lấy từ ?next=... trên đường dẫn.
 * Chỉ nhận đường dẫn TRONG web này (bắt đầu bằng một dấu "/"). Nếu không kiểm tra,
 * kẻ xấu gửi link login.html?next=https://web-gia-mao.com là đăng nhập xong người dùng
 * bị đưa sang trang lừa đảo.
 */
function getSafeNext() {
    const next = getParam('next');
    if (next && next.startsWith('/') && !next.startsWith('//')) {
        return next;
    }
    return null;
}

/** Đăng xuất rồi về trang chủ. */
async function logout() {
    try {
        await api('POST', '/api/auth/logout');
    } finally {
        clearCurrentUser();
        location.href = '/';
    }
}

/* ---------------------------------------------------------- danh mục */

let categoriesPromise = null;

/**
 * Danh sách danh mục [{ id, name, slug }]. Header và trang danh sách cùng cần,
 * nên lưu lại để chỉ gọi server MỘT lần mỗi trang.
 */
function getCategories() {
    if (!categoriesPromise) {
        categoriesPromise = api('GET', '/api/categories', undefined, { silent: true })
            .catch(() => []);
    }
    return categoriesPromise;
}

/* ---------------------------------------------------------- tiện ích */

/** Hiện thông báo nổi góc phải, tự tắt sau 3,5 giây. type: 'info' | 'success' | 'error'. */
function showToast(message, type = 'info') {
    let box = document.querySelector('.toast-box');
    if (!box) {
        box = document.createElement('div');
        box.className = 'toast-box';
        document.body.appendChild(box);
    }
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message; // textContent, không phải innerHTML: chữ chỉ là chữ
    box.appendChild(toast);
    setTimeout(() => toast.remove(), 3500);
}

/** 25990000 → "25.990.000₫". Giá trong CSDL là số nguyên, đơn vị đồng. */
function formatPrice(amount) {
    if (amount === null || amount === undefined) return '';
    return amount.toLocaleString('vi-VN') + '₫';
}

/**
 * Đổi các ký tự đặc biệt của HTML thành dạng an toàn.
 * BẮT BUỘC dùng khi ghép dữ liệu (tên sản phẩm, tên người dùng...) vào chuỗi innerHTML.
 * Không có hàm này: ai đó đăng ký tên "<img src=x onerror=alert(1)>" là chạy được
 * mã JavaScript trên máy người khác (lỗi XSS).
 */
function escapeHtml(text) {
    return String(text ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

/** Đọc tham số trên đường dẫn: products.html?q=asus → getParam('q') = "asus". */
function getParam(name) {
    return new URLSearchParams(location.search).get(name);
}
