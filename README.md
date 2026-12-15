# XBrowser Turbo v2.0.0 Flagship

Trình duyệt WebView Android ẩn danh siêu tốc (Kotlin + Jetpack Compose) phiên bản **Flagship v2.0.0**, tích hợp bộ tải **Siêu Phân Luồng 32 / 64 / 128 Luồng (HTTP Byte-Range & HLS `.m3u8`)**, trình phát Cinema đa nền tảng, **Ultra AdBlock v3.0 + Deep Extractor v4.0**, giao diện Cyber-Cinema cao cấp, **Kho Ẩn khóa PIN 4 số (`.nomedia`)** và tự cập nhật APK qua GitHub Releases.

## 20 Nâng Cấp Trọng Tâm v2.0.0 Flagship

1. **Siêu Phân Luồng 32 / 64 / 128 Luồng (HTTP Range + HLS `.m3u8`)**: Chia nhỏ tệp thành 32/64/128 kết nối song song (`RandomAccessFile`), hỗ trợ nối lại tự động khi rớt mạng & tải song song phân đoạn HLS rồi ghép nối tự động.
2. **Hủy Tải Tức Thì (`✕ Hủy`)**: Dừng coroutine và dọn sạch file `.part` / phân đoạn tạm ngay lập tức.
3. **Bắt Tải Tự Động Trên WebView (`DownloadListener`)**: Tự động bắt mọi liên kết tải từ trang web bằng bộ tải 32/64/128 luồng.
4. **Tải Nhanh URL Trực Tiếp Từ Trang Chủ**: Dán trực tiếp link `.mp4`, `.m3u8`, `.zip`, `.apk` ở màn hình chính để tải về Download hoặc Kho Ẩn.
5. **5 Bộ Lọc Màu Điện Ảnh (`VideoColorPreset`)**: Chuẩn Tự Nhiên, Sống Động HDR, Ấm Áp Điện Ảnh, Dịu Mắt Ban Đêm, Đen Trắng Cổ Điển.
6. **Thanh Nhảy Phân Cảnh Thông Minh (`10%`, `25%`, `50%`, `75%`, `90%`, `⏭ +90s`)**: Tua nhanh tới từng mốc thời lượng video chỉ với 1 chạm.
7. **Cinema Overlay Player v2.0**: Trình phát Cinema nổi với nút `-15s`, `+15s`, `+60s`, tốc độ `1x/1.5x/2x` và lật gương `🪞`.
8. **Deep Network Hook (`fetch` & `XMLHttpRequest`)**: Tự động bắt link `.m3u8`/`.mpd`/`.mp4` gọi ngầm qua AJAX và hiển thị trong `🚀 Nguồn`.
9. **Multi-Site Deep Extractor v4.0**: Bóc luồng cho xHamster (`xplayerSettings`), RedTube/YouPorn (`page_params`), XVideos/XNXX/`videoxx.com` (`html5player` với `sUrlHls`/`hlsobj`), Pornhub (`flashvars_*`), SpankBang (`stream_data`) và các trang nhúng iframe.
10. **HLS Buffer Turbo v2.0**: Tăng bộ đệm lên `maxBufferLength = 90s`, `maxMaxBufferLength = 180s`, `fragLoadingMaxRetry = 6`.
11. **Khóa PIN 4 Số Cho Kho Ẩn (`PrivateVaultManager`)**: Bảo vệ riêng kho video & ảnh ẩn trong app bằng bàn phím số PIN 4 ký tự.
12. **Quản Lý Kho Ẩn Nâng Cao**: Bộ lọc `Tất cả / 🎬 Video / 🖼 Ảnh`, thống kê tổng dung lượng và đổi tên tệp trực tiếp.
13. **Trình Phát Offline Kho Ẩn Pro (`VaultMediaPlayerOverlay v2.0`)**: Hỗ trợ tua `-10s/+10s`, đổi tốc độ `1.0x/1.5x/2.0x` và lật gương `🪞`.
14. **Hẹn Giờ Ngủ & Tự Ngụy Trang (`15 / 30 / 60 phút`)**: Tự dừng & tắt tiếng toàn bộ video rồi bật màn hình ngụy trang `"Báo Công Nghệ 24h"` khi hết giờ.
15. **3 Hồ Sơ Trình Duyệt (`UserAgentProfile`)**: Chuyển nhanh `📱 Android Di động`, `🖥 Máy tính (Desktop PC)`, `🍎 iPhone Safari (HLS Gốc)`.
16. **Ghi Nhớ Vị Trí Phát Trong Phiên**: Tự lưu giây đang xem trong RAM (tự hủy khi bấm 🔥 hoặc thoát app) và tự tua lại khi mở lại video.
17. **Khiên Chống Lấy Dấu Vân Tay & Beacon Tracker**: Giả lập thông số phần cứng chuẩn và chặn `navigator.sendBeacon` gửi tới tên miền quảng cáo.
18. **Tự Động Vượt Cổng 18+ & Cookie Banner**: Tự ẩn/bấm qua màn hình xác nhận tuổi hoặc banner cookie che trình phát.
19. **Giao Diện Cyber-Cinema Flagship & Trang Chủ Dán-Đi 1 Chạm**: Bảng màu AMOLED viền neon, nút `📋 Dán` 1 chạm ở thanh tìm kiếm và thêm lối tắt tùy chỉnh.
20. **Boss Key (`🕵️`) + Đốt Dấu Vết 1 Chạm (`🔥`) + Smart DoH (`Cloudflare / AdGuard`)**: Ngụy trang tức thì, dọn sạch Cookie/Cache/WebStorage, che Đa nhiệm `FLAG_SECURE` & tự cập nhật APK qua GitHub Releases.

![XBrowser Turbo UI Mockup](mockups/xbrowser_turbo_ui.jpg)
