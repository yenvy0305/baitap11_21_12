# Chat hỗ trợ khách hàng bằng WebSocket

## Chọn cách hỗ trợ

Khách hàng mở `/support/chat` và chọn một trong hai cách:

- **Trợ lý ảo:** trả lời tự động theo kịch bản, có thể đọc danh mục sản phẩm, giá và số lượng tồn kho từ database. Không cần API key dịch vụ AI.
- **Chat với người bán:** kết nối nhân viên admin qua phòng WebSocket riêng của khách; tin nhắn được lưu vào MySQL.

Trợ lý ảo hiện là chatbot theo luật và dữ liệu của cửa hàng; câu hỏi ngoài các chủ đề đã hỗ trợ sẽ được gợi ý chuyển sang người bán.

## Cách hoạt động của WebSocket

HTTP thường tạo một request rồi server trả response và kết thúc request đó. Với WebSocket, trình duyệt bắt đầu bằng HTTP handshake tới server; sau khi handshake thành công, kết nối hai chiều được giữ mở. Vì vậy khách hàng hoặc nhân viên hỗ trợ có thể gửi tin ngay khi có tin mới mà không cần tải lại trang hoặc liên tục hỏi server.

Trong project này, trình duyệt dùng WebSocket nguyên bản, không dùng STOMP. Server xác thực kết nối bằng phiên đăng nhập Spring Security hiện có. Mỗi khách hàng có một phòng mang ID tài khoản của họ. Khách chỉ được vào phòng của chính mình; admin có thể chọn một phòng trong hộp thư hỗ trợ.

## Luồng tin nhắn

1. Khách mở `/support/chat`; trang tải lịch sử qua `GET /api/support/me/messages`.
2. Trình duyệt kết nối `ws://localhost:8080/ws/support/{customerId}` (hoặc `wss://` khi website dùng HTTPS).
3. Khi gửi tin, trình duyệt truyền JSON `{"content":"Tôi cần tư vấn sản phẩm"}` qua kết nối WebSocket đang mở.
4. `SupportChatWebSocketHandler` kiểm tra tài khoản và phòng, sau đó `SupportChatService` kiểm tra độ dài và lưu tin vào bảng `support_messages`.
5. Server phát tin đã lưu cho các phiên đang mở trong cùng phòng. Admin xem các phòng đã có tin tại `/support/inbox` và trả lời trực tiếp.

## Các thành phần chính

- `SupportWebSocketConfig`: đăng ký endpoint `/ws/support/**`.
- `SupportChatWebSocketHandler`: xác thực quyền vào phòng, nhận JSON và phát tin qua WebSocket.
- `SupportMessage`: entity lưu khách hàng, người gửi, nội dung và thời điểm gửi.
- `SupportChatService`: đọc lịch sử, lưu tin và tạo danh sách phòng cho admin.
- `SupportChatController`: API lấy lịch sử và danh sách phòng; quyền USER/ADMIN được giới hạn bằng Spring Security.
- `templates/support/chat.html` và `templates/support/inbox.html`: giao diện khách hàng và admin.

## Cách kiểm tra thủ công

1. Chạy ứng dụng với MySQL đã cấu hình theo `application.properties` hoặc file `.env` cục bộ.
2. Đăng nhập một tài khoản có vai trò `USER`, vào **Hỗ trợ**, rồi gửi tin nhắn đầu tiên.
3. Đăng nhập tài khoản có vai trò `ADMIN` trong một cửa sổ trình duyệt khác, mở **Chat hỗ trợ**, chọn khách hàng và trả lời.
4. Xác nhận tin xuất hiện ngay ở cả hai phía. Tải lại trang chat để kiểm tra lịch sử vẫn còn trong database.
5. Mở devtools Network và xem kết nối `/ws/support/{customerId}` có trạng thái WebSocket `101 Switching Protocols`.

Tin nhắn dài tối đa 2000 ký tự. Endpoint WebSocket yêu cầu đăng nhập; khách hàng không thể truy cập ID phòng của tài khoản khác.
