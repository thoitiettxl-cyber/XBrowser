# XBrowser Turbo v1.1.0

Trình duyệt WebView Android ẩn danh siêu tốc (Kotlin + Jetpack Compose) tối ưu phát Video trực tiếp, tích hợp AdBlock v2.0, chế độ Siêu Nét HD+/4K HDR, Zoom theo tiêu điểm 2 ngón tay 1.0x–8.0x và tự cập nhật APK qua GitHub Releases.

## Tính năng nổi bật

- **Lõi WebView thuần tăng tốc phần cứng (`LAYER_TYPE_HARDWARE`)**: Mở trang tức thì, giữ nguyên luồng phát khi chuyển tab, xoay ngang toàn màn hình giữ nguyên phiên video và hỗ trợ PiP 16:9.
- **AdBlock v2.0 chuyên trị Web Video**:
  - Giả lập **VAST 3.0 XML rỗng** (`isVastOrPrerollRequest`) giúp trình phát bỏ qua quảng cáo đầu video không bị chờ timeout.
  - Khóa bẫy click ngầm (`popMagic`, `BetterJsPop`, listener pop-under) và chặn điều hướng ép mở app ngoài (`intent://`, `market://`).
  - Tự động dọn banner GIF cá cược/catfish, gỡ lớp phủ trong suốt đè lên video và tự bấm nút Skip QC.
  - Vẫn mở mượt mọi kết quả tìm kiếm (DuckDuckGo, Google, Bing Video) và liên kết hợp lệ.
- **Chế độ Siêu Nét HD+ / 4K HDR**: Giả lập mạng tốc độ cao đẩy luồng độ phân giải tối đa kết hợp bộ lọc tích chập SVG GPU (`<feConvolveMatrix>`) làm sắc nét video trực tiếp.
- **Zoom theo tiêu điểm 2 ngón tay & Chạm đúp (`1.0x–8.0x`)**: Chụm/tách giữ cố định điểm ảnh nằm giữa 2 ngón tay, chạm đúp để phóng `2.5x` đúng vào điểm chạm, kèm vòng ngắm tiêu điểm Cyan ở cả màn hình thường lẫn Toàn màn hình xoay ngang.
- **Ẩn danh tự động & Nút đốt dấu vết 1 chạm (🔥)**: Che màn hình Đa nhiệm (`FLAG_SECURE`), tự động xóa Cookie, Cache, WebStorage khi thoát hoặc bấm 🔥.
- **Kiểm tra & Tự cập nhật APK**: Kết nối trực tiếp GitHub Releases (`nguyenthanhmrt/XBrowser`) để kiểm tra, tải và cài đặt bản cập nhật mới ngay trong ứng dụng.

![XBrowser Turbo UI Mockup](mockups/xbrowser_turbo_ui.jpg)
