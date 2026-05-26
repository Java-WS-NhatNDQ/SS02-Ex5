Phần 1 - Phân tích thiết kế API cho "3 điều ước"

1) Thiết kế endpoints (tóm tắt):
- POST /api/wishes/items
  - Mô tả: Tạo một "item" mới (ví dụ: ước được một vật phẩm, một cơ hội).
  - Method: POST (tạo resource mới).
- PUT /api/wishes/items/{id}/status
  - Mô tả: Thay đổi trạng thái của item (ví dụ: đánh dấu là "đã nhận" hoặc cập nhật trạng thái).
  - Method: PUT (cập nhật resource hiện có).
- GET /api/wishes/lucky
  - Mô tả: Lấy một kết quả ngẫu nhiên (ví dụ: một lời khuyên may mắn hoặc số may mắn).
  - Method: GET (lấy thông tin).
- GET /api/wishes/history
  - Mô tả: Lấy lịch sử các điều ước đã thực hiện hoặc bị từ chối.
  - Method: GET.

2) HTTP status codes - trả về cho các trường hợp:
- Điều ước thành công:
  - POST tạo item thành công -> 201 Created (với body JSON chứa resource mới).
  - PUT cập nhật thành công -> 200 OK (với resource đã cập nhật).
  - GET phục vụ thông tin (lucky) -> 200 OK.
- Điều ước bị từ chối do hết lượt:
  - 403 Forbidden + body JSON rõ ràng như {"message": "Thần đèn đã hết lượt ước!"}.
- Điều ước bị từ chối do dữ liệu không hợp lệ:
  - 400 Bad Request + body JSON mô tả lỗi (ví dụ missing field: {"message": "Trường 'name' là bắt buộc."}).
- Resource không tìm thấy (ví dụ cập nhật item không tồn tại):
  - 404 Not Found + JSON message.

Ghi chú: Chỉ những điều ước "thực hiện thành công" mới được tính vào giới hạn 3 điều ước; các yêu cầu bị từ chối do dữ liệu sai hay resource không tồn tại không nên tiêu tốn lượt.

3) Lưu trữ và truy xuất lịch sử điều ước:
- Lưu tạm thời (in-memory) trong một cấu trúc thread-safe như ConcurrentLinkedQueue hoặc Collections.synchronizedList.
- Mỗi entry lịch sử gồm: id, endpoint, request payload (tùy biến), kết quả (SUCCESS/REJECTED), httpStatus, message, timestamp.
- Cung cấp endpoint GET /api/wishes/history trả về danh sách các bản ghi (mới nhất hoặc theo thời gian). Vì lưu trong bộ nhớ, dữ liệu sẽ mất khi service khởi động lại; nếu cần bền lâu dùng DB.

Tổng kết: Sử dụng các HTTP method đúng theo REST, trả status code tiêu chuẩn (201/200/400/403/404) cho từng tình huống, chỉ đếm những điều ước thực sự "thành công" vào giới hạn 3 lượt, và lưu lại tất cả lần tương tác (thành công hoặc bị từ chối) để phục vụ truy vấn lịch sử.
