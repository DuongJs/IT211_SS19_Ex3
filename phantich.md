# Phần 1 - Phân tích logic: Tối ưu hoá quy trình Refresh Token

## 1. Phân tích các phương thức hiện có
Trong mô hình chuẩn của Spring Boot cho JWT (như `RefreshTokenService` và `RefreshTokenRepository`), thông thường có các hàm như:
- `findByToken(String token)`: Tìm token trong DB.
- `createRefreshToken(Long userId)`: Sinh token mới cho người dùng.
- `verifyExpiration(RefreshToken token)`: Kiểm tra token còn hiệu lực không.
- `deleteByUserId(Long userId)`: (Có thể có hoặc chưa) Xoá token khi đăng xuất.
- **Tuy nhiên**, đa phần chỉ xóa token dựa vào chuỗi token do client gửi lên hoặc xóa toàn bộ mà thiếu đi tính chọn lọc.

## 2. Đánh giá tính hiệu quả của cơ chế thu hồi token hiện tại
Khi người dùng đăng xuất trên một thiết bị (ví dụ điện thoại), hệ thống hiện tại chỉ truyền `refresh_token` từ thiết bị đó lên và gọi hàm delete nó khỏi CSDL. 
- **Ưu điểm**: Đơn giản, thực hiện dễ dàng.
- **Nhược điểm**: Nếu người dùng muốn vô hiệu hóa phiên ở máy tính vì nghi ngờ bị lộ, họ không thể làm điều đó từ điện thoại do thiếu cơ chế định danh thiết bị. Hệ thống chưa hỗ trợ đa phiên (multi-sessions) một cách tinh tế.

## 3. Các hạn chế hiện có và đề xuất phương án cải tiến
**Hạn chế:**
- Không phân biệt được token thuộc thiết bị nào. Nếu thu hồi nhầm sẽ làm gián đoạn trải nghiệm ở thiết bị khác.
- Việc đăng xuất thiết bị khác từ thiết bị hiện tại là không khả thi do thiếu tham chiếu.
- Rác dữ liệu từ các token đã hết hạn không được tự động xoá, tăng gánh nặng lưu trữ và giảm hiệu suất query.

**Đề xuất cải tiến chi tiết:**
1. **Định danh thiết bị (Device Tracking)**: Bổ sung trường `deviceId` vào bảng `RefreshToken`. `deviceId` có thể được quản lý bởi Frontend (tạo mã UUID hoặc sử dụng fingerprint của browser/app) và gửi kèm trong header hoặc body khi đăng nhập.
2. **Cơ chế Logout Linh hoạt**:
    - **Logout một thiết bị**: Tìm và xoá Refresh Token theo `userId` & `deviceId`.
    - **Logout tất cả thiết bị**: Xóa tất cả token theo `userId` (Clear vĩnh viễn mọi phiên làm việc hiện tại).
3. **Tự động dọn dẹp**: Xây dựng job (chạy ngầm mỗi ngày hoặc tuỳ thời điểm ít tải) để quét và `DELETE` toàn bộ record mà `expiryDate < NOW()`.

Với các cơ chế này, hệ thống sẽ linh hoạt, sạch sẽ và an toàn hơn trước các nguy cơ tấn công đánh cắp token.

