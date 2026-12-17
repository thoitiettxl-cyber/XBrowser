# XBrowser Turbo v4.2.0

Trình duyệt web Android toàn diện (Kotlin + Jetpack Compose) sẵn sàng thay thế trình duyệt mặc định trên điện thoại — kết hợp đầy đủ tính năng duyệt web hằng ngày (**Trình duyệt mặc định hệ thống**, **Dấu trang / Lịch sử / Quản lý tải xuống**, **Gợi ý tìm kiếm Google trực tiếp**, **Tab Thường & Tab Ẩn Danh**, **Khôi phục phiên Tab**, **Tải tệp HTML5**, **Tìm trong trang**, **Dịch Tiếng Việt 1 chạm**, **Lưu PDF / In**, **Menu giữ lâu liên kết & ảnh**, **Hỗ trợ Add-on Google Chrome**) cùng lõi **Siêu Phân Luồng 32/64/128 luồng**, **Kho Ẩn PIN 4 số** và trình phát video đa nền tảng.

## Tính năng chính

- **Giao Diện Kính Lỏng Tùy Chỉnh (Liquid Glass) & Bố Cục Kiểu Chrome**: Thanh địa chỉ dạng viên thuốc trong mờ có ánh viền pha lê, nút `[N]` quản lý Tab dạng lưới 2 cột và menu `⋮` chuẩn Chrome, Trang chủ logo Google + ô tìm kiếm kính lỏng + lưới lối tắt tròn 4 cột, 7 chủ đề (gồm **Kính Lỏng Tối** & **Kính Lỏng Sáng**), thanh trượt chỉnh trực tiếp Độ trong suốt kính (`35%–95%`), Độ sáng viền pha lê (`15%–100%`), Độ bo góc (`12–28dp`), 6 màu ánh kính khúc xạ và tùy chọn chuyển **Thanh Địa Chỉ Xuống Dưới (1 Tay)**.
- **Trình Duyệt Mặc Định Hệ Thống (`ROLE_BROWSER`)**: Đăng ký đầy đủ `ACTION_VIEW` (`http`/`https`), `ACTION_SEND`, `ACTION_WEB_SEARCH` để mở trực tiếp mọi liên kết từ Zalo, Telegram, Messenger, SMS và đặt làm trình duyệt mặc định ngay trong Cài đặt.
- **Tab Thường & Tab Ẩn Danh + Khôi Phục Phiên**: Giữ đăng nhập hằng ngày cho tab thường, mở tab ẩn danh riêng biệt không lưu lịch sử, tự khôi phục tab khi mở lại app và tùy chọn tự xóa dữ liệu khi thoát.
- **Thư Viện Trình Duyệt (`BrowserDataStore.kt`) & Tìm Kiếm Giọng Nói Lõi Kép**: Dấu trang vĩnh viễn (`★`), Lịch sử duyệt web có lọc tìm kiếm, Danh sách Tải xuống, Lối tắt Trang chủ lưu lâu dài, Gợi ý tìm kiếm Google trực tiếp và **Tìm kiếm bằng giọng nói (`🎤`)** nhận diện Tiếng Việt / Tiếng Anh theo thời gian thực kèm lệnh nhanh (`"Mở YouTube"`, `"Tìm trên YouTube ..."`).
- **Tương Thích Web App Toàn Diện**: Hỗ trợ tải lên tệp & nhiều ảnh (`onShowFileChooser`), hộp thoại JS (`alert`/`confirm`/`prompt`), cấp quyền Camera/Micro/GPS có xác nhận, mở liên kết ứng dụng ngoài (`tel:`, `mailto:`, `intent://`, thanh toán) có hỏi xác nhận chống quảng cáo tự chuyển hướng.
- **Công Cụ Trang Hàng Ngày**: Tìm từ khóa trong trang, Dịch sang Tiếng Việt 1 chạm, Lưu trang thành PDF / In, Chia sẻ liên kết, Cỡ chữ trang web (`80%–150%`), Chế độ Máy tính theo từng tab và Menu giữ lâu liên kết/ảnh.
- **5 Bộ Giao Diện, Add-on Chrome & Siêu Phân Luồng**: Tùy chọn 5 giao diện (`AppThemePreset`), cài tiện ích `.crx`/`.zip`/Chrome Web Store/`.user.js`, tải song song 32/64/128 luồng, Kho Ẩn khóa PIN 4 số và trình phát video chuẩn TrustedHTML mượt mà trên YouTube, XVideos, Videoxx.

![XBrowser Turbo UI Mockup](mockups/xbrowser_turbo_ui.jpg)
