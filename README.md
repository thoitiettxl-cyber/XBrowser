# XBrowser Turbo v1.4.0

Trình duyệt WebView Android ẩn danh siêu tốc (Kotlin + Jetpack Compose) tích hợp **Ultra AdBlock v3.0**, tối ưu phát Video đa nền tảng (Pornhub, SpankBang, XVideos/XNXX, DoodStream, Streamtape, Filemoon, MissAV), tự nhận diện độ phân giải cao nhất/thấp nhất & tối ưu luồng phát HLS/MP4, điều khiển khung hình nâng cao (`A–B Loop`, `Fit/Cover/Fill`, `Lật gương`, `Khóa chạm`, vuốt tua), **Kho lưu trữ ẩn (`.nomedia`)**, **Boss Key ngụy trang 1 chạm**, **Smart Preconnect CDN & DoH** cùng tự cập nhật APK qua GitHub Releases.

## Tính năng nổi bật v1.4.0

- **Ultra AdBlock Engine v3.0 & Multi-Site Extractors**:
  - Chặn hơn 150 tên miền quảng cáo/popunder/VAST/tracker, chặn widget cam/quảng cáo chéo tên miền (`isCrossDomainCamOrAdWidget`), ẩn banner cá cược/casino/sponsor bằng CSS và giả lập **VAST 3.0 XML rỗng**.
  - Trích xuất luồng đa nền tảng: Pornhub (`flashvars_*` / `mediaDefinitions`), SpankBang (`stream_data`), XVideos/XNXX (`html5player`), tự gỡ lớp phủ đếm ngược trên trang embed (DoodStream, Streamtape, Filemoon, MissAV).
- **Điều khiển cảnh quay & khung hình nâng cao**:
  - Lặp đoạn **A–B Loop** (`🔁 A–B`), chuyển chế độ khung hình **Fit / Cover / Fill** (`📐 Fit`), **Lật gương ngang** (`🪞 Lật`), **Khóa chạm toàn màn hình** (`🔒 Khóa`) và vuốt ngang để tua nhanh trên cả WebView lẫn Toàn màn hình.
- **Kho lưu trữ ẩn trong ứng dụng (Private Vault)**:
  - Lưu ảnh chụp khung hình PNG và tải video MP4 ẩn trực tiếp vào thư mục `filesDir/private_vault` có `.nomedia` để ẩn khỏi thư viện ảnh thiết bị.
  - Trình xem & phát offline ngay trong app (`VideoView`/PNG preview), hỗ trợ xuất ra Downloads hoặc xóa sạch toàn bộ kho chỉ với 1 chạm.
- **Boss Key / Ngụy trang 1 chạm (`🕵️`)**:
  - Tạm dừng và tắt tiếng toàn bộ video đang phát, thoát toàn màn hình và chuyển ngay sang giao diện đọc tin `"Báo Công Nghệ 24h"` (chạm đúp tiêu đề hoặc bấm Back để quay lại).
- **Tăng tốc mạng, Smart Preconnect & DNS-over-HTTPS (DoH)**:
  - Tự động chèn `<link rel="preconnect">` cho các CDN video và hỗ trợ pre-warm DNS-over-HTTPS với **Cloudflare (`1.1.1.1`)** hoặc **AdGuard** trong phần cài đặt Lá chắn.
- **Kế thừa trọn bộ nền tảng Turbo v1.3.0**:
  - Lõi WebView phần cứng (`LAYER_TYPE_HARDWARE`), nhận diện độ phân giải Cao nhất / Thấp nhất / Tự động tối ưu, Watchdog chống đứng hình HLS, bắt link `.m3u8`/`.mp4` xuyên Iframe + Cinema Player, tương thích 12 Web Player, Siêu Nét 4K HDR, Zoom tiêu điểm 2 ngón tay `1.0x–8.0x`, vuốt Sáng/Âm lượng, giữ `2.0x`, khuếch đại âm thanh `300%`, phát nền, `FLAG_SECURE`, ẩn danh 1 chạm 🔥 & tự cập nhật APK.

![XBrowser Turbo UI Mockup](mockups/xbrowser_turbo_ui.jpg)
