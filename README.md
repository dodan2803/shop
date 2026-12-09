# Shop máy tính – bài tập lớn Công nghệ Web

Web bán máy tính, linh kiện. Giao diện HTML/CSS/JS nằm trong `src/main/resources/static`, server Spring Boot, CSDL MySQL 8.
Kế hoạch, danh sách chức năng và danh sách API: xem doc kế hoạch.

## Cần cài

- JDK 17 trở lên (`java -version` để kiểm tra)
- MySQL 8 + MySQL Workbench
- VS Code + Extension Pack for Java + Spring Boot Extension Pack
- Git, Postman

## Chạy lần đầu trên máy bạn

1. Clone về:
   ```
   git clone <link repo>
   cd shop
   ```
2. Tạo database: mở MySQL Workbench, chạy `database/schema.sql` rồi `database/seed.sql`.
   `schema.sql` xoá `shop_db` cũ trên máy bạn và tạo lại từ đầu. Tài khoản đăng nhập thử ghi ở đầu `seed.sql`.
3. Tạo cấu hình riêng: chép `src/main/resources/application-local.properties.example`
   thành `src/main/resources/application-local.properties`, sửa mật khẩu MySQL của bạn.
   File này không bị đưa lên GitHub.
4. Chạy: mở `ShopApplication.java` trong VS Code, bấm **Run** phía trên hàm `main`.
5. Mở http://localhost:8080 thấy header đỏ có menu danh mục (Laptop, PC, Màn hình...) là xong.

## Lỗi hay gặp

| Thông báo lỗi | Nguyên nhân |
| --- | --- |
| `Access denied for user 'root'@'localhost'` | Chưa tạo `application-local.properties` hoặc sai mật khẩu trong đó |
| `Unknown database 'shop_db'` | Chưa chạy bước 2 |
| `Port 8080 was already in use` | Đang có một bản server khác chạy, tắt nó đi |
| `Schema validation: missing table [...]` hoặc `missing column [...]` | Database trên máy bạn cũ hơn code: chạy lại `schema.sql` và `seed.sql` |
| `Non-resolvable parent POM ... status code: 403` | Mạng của bạn bị Maven Central chặn: làm theo mục "Maven báo lỗi 403" bên dưới |
| `Main method not found in the file` | Project chưa biên dịch được, thường do lỗi 403 ở trên: sửa lỗi đó trước |

### Maven báo lỗi 403

Kiểm tra trong Terminal:
```
curl -sI https://repo.maven.apache.org/maven2/org/springframework/boot/spring-boot-starter-parent/maven-metadata.xml | head -1
```
Ra `403` thì cho Maven tải qua bản sao của Google:
1. Tạo file `~/.m2/settings.xml` (Windows: `C:\Users\<tên>\.m2\settings.xml`) với nội dung:
   ```xml
   <settings>
     <mirrors>
       <mirror>
         <id>google-maven-central-asia</id>
         <url>https://maven-central-asia.storage-download.googleapis.com/maven2/</url>
         <mirrorOf>central</mirrorOf>
       </mirror>
     </mirrors>
   </settings>
   ```
2. Xoá các lần tải lỗi đã lưu: xoá mọi file đuôi `.lastUpdated` trong `~/.m2/repository`
   (macOS: `find ~/.m2/repository -name "*.lastUpdated" -delete`).
3. VS Code: `Cmd/Ctrl+Shift+P` → **Java: Clean Java Language Server Workspace** → **Reload and delete**.

Khi VS Code hỏi nâng cấp Java hoặc bật null analysis: chọn **Not Now** và **Disable**.

## Cấu trúc thư mục

```
shop/
  src/main/java/com/shop/
    controller/   nhận yêu cầu, trả JSON
    service/      xử lý và kiểm tra
    repository/   truy vấn CSDL
    entity/       lớp Java ứng với bảng
    dto/          dữ liệu gửi/nhận
    config/       cấu hình chung, xử lý lỗi
  src/main/resources/
    static/       html, css, js, ảnh
    application.properties
  database/       schema.sql, seed.sql
  postman/        bộ API mẫu đã export
```

## Thêm một API mới

Làm theo đúng khuôn của chức năng mẫu "danh mục" (`GET /api/categories`):

1. **DTO** (`dto/`): hình dạng JSON trả về, ví dụ `CategoryResponse`. Không trả thẳng Entity.
2. **Repository** (`repository/`): thêm hàm truy vấn nếu `JpaRepository` chưa có sẵn.
3. **Service** (`service/`): mọi kiểm tra và xử lý nằm ở đây. Gặp lỗi thì `throw new ApiException(HttpStatus..., "câu báo lỗi")`.
4. **Controller** (`controller/`): chỉ nhận request, gọi Service, trả kết quả.
5. **Postman**: thử API, lưu request vào thư mục `postman/`.
6. **Giao diện**: gọi bằng `api('GET', '/api/...')` trong `js/api.js`.

API cần đăng nhập: gọi `authService.requireUser(session)` ở đầu hàm Service/Controller.

## Giao diện chung

| File | Để làm gì |
| --- | --- |
| `css/common.css` | Màu, nút, form, bảng, thẻ sản phẩm |
| `css/shop.css` | Riêng các trang khách xem hàng: banner, cột lọc, phân trang, trang chi tiết |
| `js/api.js` | `api()`, `getCurrentUser()`, `requireLogin()`, `showToast()`, `formatPrice()`, `escapeHtml()` |
| `js/layout.js` | Header, menu danh mục, footer cho trang khách: trang chỉ cần `<div id="site-header">` và `<div id="site-footer">`. Có `renderProductCard(product)` vẽ một thẻ sản phẩm |

Xem `index.html` làm mẫu.

## Ảnh sản phẩm

Web không có chức năng tải ảnh lên. Muốn thêm ảnh cho sản phẩm:

1. Chép file ảnh vào `src/main/resources/static/images/products/` (đặt tên không dấu, không khoảng trắng).
2. Chạy lại server.
3. Trong `database/seed.sql`, ghi đường dẫn `/images/products/<tên file>` vào cột `thumbnail` của bảng `products`.

## Git

Git dùng để sao lưu: làm xong một phần chạy được thì commit thẳng lên `main` rồi push.
```
git add -A
git commit -m "mô tả ngắn"
git push
```
