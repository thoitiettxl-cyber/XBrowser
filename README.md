# XBrowser Turbo v1.2.0

Trình duyệt WebView Android ẩn danh siêu tốc (Kotlin + Jetpack Compose) tối ưu phát Video đa nền tảng, tích hợp AdBlock v2.0, bắt link luồng `.m3u8`/`.mp4` xuyên mọi Iframe, trình phát Cinema, chế độ Siêu Nét HD+/4K HDR, Zoom theo tiêu điểm 2 ngón tay 1.0x–8.0x, cử chỉ vuốt độ sáng/âm lượng, khuếch đại âm thanh 300%, phát nền & tự cập nhật APK qua GitHub Releases.

## Tính năng nổi bật

- **Lõi WebView thuần tăng tốc phần cứng (`LAYER_TYPE_HARDWARE`)**: Mở trang tức thì, giữ nguyên luồng phát khi chuyển tab, xoay ngang toàn màn hình giữ nguyên phiên video và hỗ trợ PiP 16:9.
- **Trình phát Video Đa Nền Tảng**:
  - Bắt link luồng video gốc (`.m3u8`, `.mpd`, `.mp4`, `.webm`, `.mkv`) xuyên mọi Iframe (`🚀 Nguồn`), hỗ trợ **Bung Iframe toàn trang** và **Trình phát Cinema** riêng.
  - Bộ điều khiển tương thích 12 Web Player (HTML5, JWPlayer, Video.js, Plyr, FluidPlayer, DPlayer, ArtPlayer, Clappr, Flowplayer, Hls.js, Dash.js, Shaka) & xóa rào cản ép mở App ngoài (YouTube, TikTok, Facebook, X, Reddit...).
  - **Cử chỉ & Trợ lực**: Vuốt rìa trái chỉnh Độ sáng / rìa phải chỉnh Âm lượng, nhấn giữ 1 ngón tay tăng tốc `2.0x`, khuếch đại âm thanh `100%–300%` (`WebAudio GainNode`), phát nền khi tắt màn hình và chụp khung hình PNG vào thư viện ảnh.
- **AdBlock v2.0 chuyên trị Web Video**:
  - Giả lập **VAST 3.0 XML rỗng** (`isVastOrPrerollRequest`) giúp trình phát bỏ qua quảng cáo đầu video không bị chờ timeout.
  - Khóa bẫy click ngầm (`popMagic`, `BetterJsPop`, listener pop-under), ẩn banner GIF cá cược/catfish, gỡ lớp phủ trong suốt đè video và tự bấm Skip QC.
  - Mở mượt mọi kết quả tìm kiếm (DuckDuckGo, Google, Bing Video) và liên kết hợp lệ.
- **Chế độ Siêu Nét HD+ / 4K HDR & Zoom Tiêu Điểm 2 Ngón Tay (`1.0x–8.0x`)**: Lọc nét tích chập SVG GPU + ép luồng chất lượng cao, chụm/tách giữ đúng tâm 2 ngón tay hoặc chạm đúp phóng `2.5x` kèm vòng ngắm Cyan trên cả WebView lẫn Toàn màn hình ngang.
- **Ẩn danh tự động & Tự cập nhật APK**: Che màn hình Đa nhiệm (`FLAG_SECURE`), dọn sạch Cookie/Cache/WebStorage khi thoát hoặc bấm 🔥, kiểm tra và cài đặt bản mới trực tiếp từ GitHub Releases (`nguyenthanhmrt/XBrowser`).

![XBrowser Turbo UI Mockup](mockups/xbrowser_turbo_ui.jpg)
