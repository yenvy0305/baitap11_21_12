# UTE Fashion

Ứng dụng bán hàng Spring Boot với quản lý sản phẩm, tài khoản, xác nhận email OTP và chat hỗ trợ khách hàng bằng WebSocket.

## Yêu cầu

- Java 17+
- Maven 3.9+
- MySQL 8+

## Chạy project

1. Tạo database bằng script [`database.sql`](database.sql), hoặc để ứng dụng tự tạo database `ute_fashion` nếu user MySQL có quyền tạo database.
2. Sao chép `.env.example` thành `.env` trong thư mục project.
3. Điền `DB_USERNAME` và `DB_PASSWORD` theo MySQL trên máy đang chạy. Không commit `.env` lên GitHub.
4. Chạy ứng dụng:

   ```powershell
   mvn spring-boot:run
   ```

5. Mở [http://localhost:8080](http://localhost:8080).

Lần khởi động đầu tiên, ứng dụng tạo vai trò và tài khoản demo từ các biến `ADMIN_*` và `USER_*` trong `.env`. Các tài khoản demo mặc định có trong `.env.example`; đổi mật khẩu trước khi dùng ngoài môi trường chấm bài.

## Kiểm tra chat hỗ trợ

1. Đăng nhập bằng tài khoản demo USER và mở `/support/chat`.
2. Chọn **Trợ lý ảo** để hỏi về sản phẩm, giá, tồn kho hoặc các câu hỏi thường gặp. Trợ lý dùng kịch bản và dữ liệu sản phẩm trong database; không cần API key AI.
3. Hoặc chọn **Chat với người bán** và gửi tin nhắn.
4. Đăng nhập tài khoản ADMIN ở cửa sổ trình duyệt khác, mở `/support/inbox`, chọn khách hàng và trả lời.
5. Tin nhắn giữa khách hàng và người bán được lưu trong bảng `support_messages`. Bảng được Hibernate tạo/cập nhật khi ứng dụng khởi động.

## OTP email

SMTP chỉ cần cấu hình nếu muốn chấm luồng đăng ký hoặc đặt lại mật khẩu qua email. Điền `MAIL_USERNAME` và `MAIL_PASSWORD` trong `.env`; với Gmail hãy dùng App Password. Luồng chat có thể kiểm tra bằng tài khoản demo mà không cần cấu hình SMTP.

## Cấu hình an toàn

- `.env` đã được `.gitignore` bỏ qua. Chỉ commit `.env.example` với giá trị mẫu.
- Không commit mật khẩu database, mật khẩu email, App Password hoặc thông tin tài khoản cá nhân.
- `application.properties` lấy cấu hình máy chạy qua biến môi trường, giữ giá trị mặc định dành cho phát triển/chấm bài.
