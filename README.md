# Shop máy tính – bài tập lớn Công nghệ Web

Web bán máy tính, linh kiện. Giao diện HTML/CSS/JS nằm trong `src/main/resources/static`, server Spring Boot, CSDL MySQL 8.
Kế hoạch, phân công và danh sách API: xem doc kế hoạch của nhóm.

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
5. Mở http://localhost:8080 thấy chữ "Server đang chạy" là xong.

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
    config/       interceptor phân quyền
  src/main/resources/
    static/       html, css, js, ảnh (admin/ cho trang quản trị)
    application.properties
  database/       schema.sql, seed.sql
  postman/        bộ API mẫu đã export
```

## Quy tắc Git

- Nhánh `main` lúc nào cũng phải chạy được; mọi thay đổi vào `main` đi qua Pull Request, Người 1 xem và gộp.
- Mỗi người làm trên nhánh riêng `feature/<chuc-nang>`, ví dụ `feature/gio-hang`.
- Đầu mỗi buổi: `git pull origin main` vào nhánh của mình.
- Cần thêm bảng hoặc cột: nhắn nhóm, Người 1 sửa `database/schema.sql`.
