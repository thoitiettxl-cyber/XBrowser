# XBrowser Turbo v6.1.0 Commercial Edition

Trình duyệt web Android **bản thương mại hoàn chỉnh** (Kotlin + Jetpack Compose + R8 Release tối ưu) — tinh gọn giao diện mượt mà kiểu Chrome/Safari (**bỏ thanh tìm kiếm kép ở Trang chủ**, **thanh địa chỉ gọn gàng hiện tên miền sạch**, **thanh Video Turbo gom gọn 1 hàng mở rộng theo nhu cầu**, **thanh điều hướng đáy 5 nút chuẩn mực**, **Trung tâm Điều khiển 4 Tab gọn gàng** và **tinh chỉnh bộ lọc 4K HDR màu tự nhiên chuẩn GPU CSS, hết hoàn toàn lỗi lớp phủ trắng/X-quang**) kết hợp trọn bộ 11 nâng cấp thương mại v6.0, **Tự Sửa Link Lách Luật**, **12 nâng cấp Flagship v5.0**, **Kho Ẩn đa định dạng**, **Gọi AI Gemini** và **Đồng bộ Tài khoản Google**.

## Nâng cấp Trải nghiệm & Sửa lỗi v6.1.0

- **✨ Tinh chỉnh 4K HDR tự nhiên (Sửa lỗi lớp phủ cao / giống chụp X-quang)**: Gỡ bỏ hoàn toàn bộ lọc SVG `<feConvolveMatrix>` gây lỗi lớp phủ sáng & viền X-quang trên phần cứng WebView GPU Android, thay bằng bộ lọc màu GPU CSS tự nhiên tinh chỉnh êm mắt (giới hạn ngưỡng chống cháy sáng) và chặn đảo ngược màu 2 lần trong iframe khi bật Nền Tối.
- **🧭 Giao diện tinh gọn & thoáng mắt**: Loại bỏ thanh tìm kiếm trùng lặp ở Trang chủ, tối giản Thanh địa chỉ (chỉ hiện tên miền gọn gàng khi đang đọc, chạm mới hiện toàn bộ URL), gom Thanh Video Turbo về **1 hàng duy nhất** (`▾ Thêm` khi cần), làm dịu ánh viền Kính Lỏng, chuẩn hóa Thanh đáy **5 nút tối giản** và tổ chức lại toàn bộ Cài đặt thành **Trung tâm Điều khiển 4 Tab** (`⚡ Nhanh` · `🛡️ Bảo mật` · `🎨 Giao diện` · `🚀 Công cụ`).

## 11 Nâng cấp Bản Thương Mại v6.0.0

1. **🏗️ Build Release tối ưu R8 & ProGuard hoàn chỉnh**: Nén mã nguồn + tài nguyên gọn nhẹ, khởi động nhanh, bảo toàn đầy đủ `@JavascriptInterface`, `ZXing`, `FileProvider`, `BackgroundDownloadService`, `AppWidgetProvider`.
2. **🩺 Crash Guard & Quản Lý Bộ Nhớ (`Storage & Cache Manager`)**: Tự bắt sự cố an toàn, hiển thị dung lượng WebView Cache / Kho Ẩn / Add-on và nút **Dọn Cache 1 chạm** giữ nguyên đăng nhập.
3. **✨ Màn Hình Chào Mừng 3 Bước (First-Run Onboarding)**: Chỉ hiện lần đầu cài đặt để chọn chủ đề Kính Lỏng, lá chắn bảo mật và đặt trình duyệt mặc định.
4. **📳 Kéo Xuống Tải Lại (Pull-to-Refresh) & Rung Xúc Giác (Haptic Feedback)**: Trải nghiệm mượt 120Hz tinh tế chuẩn thương mại.
5. **📊 Trung Tâm Quyền Riêng Tư (`Privacy Dashboard`)**: Thống kê trực tiếp số QC chặn, Popup khóa, Tracker URL xóa, Link lách luật sửa, Cảnh báo lừa đảo & dung lượng Data (MB) tiết kiệm.
6. **🌐 Cập Nhật Bộ Lọc Chặn QC Động (`ABPVN` + `AdList`)**: Tải & lưu offline danh sách tên miền chặn QC Việt Nam và quốc tế trực tiếp ngay trong app.
7. **🚨 Lá Chắn Chống Lừa Đảo & Chứng Chỉ SSL (`Anti-Phishing & SSL Guard`)**: Cảnh báo tên miền giả mạo ngân hàng/ví điện tử, tấn công Punycode (`xn--`), đăng nhập qua IP lạ và lỗi SSL.
8. **🧹 Làm Sạch Link Chống Theo Dõi (`Clean URL Engine`)**: Tự cắt `fbclid`, `gclid`, `utm_*`, `si`, `igshid` khi mở và chia sẻ liên kết.
9. **🔑 Két Mật Khẩu Cục Bộ Mã Hóa `AES-256-GCM` & Tự Động Điền**: Lưu mật khẩu mã hóa bằng `AndroidKeyStore`, mở khóa bằng Vân tay, tạo mật khẩu mạnh 16 ký tự & tự điền 1 chạm.
10. **⚡ Phím Tắt Màn Hình Chính Android (`App Shortcuts`)**: Giữ lâu icon XBrowser mở ngay `Tab Ẩn Danh`, `Quét QR`, `Tìm Giọng Nói`, `Kho Ẩn`.
11. **💎 Widget Thanh Tìm Kiếm Kính Lỏng (`Home Screen Widget`)**: Đưa thanh tìm kiếm Google + Mic + Quét QR + AI Gemini ra thẳng màn hình chính điện thoại.

## Nâng cấp v5.1.0 & Flagship v5.0

- **🔗 Tự Động Nhận Dạng & Chỉnh Sửa Link Sai / Link Lách Luật (`SmartLinkRepairEngine`)**: Tự động phát hiện, bóc tách và sửa chuẩn xác link bị lách kiểm duyệt trên Facebook/TikTok/Zalo/Telegram/diễn đàn — xử lý dấu ngoặc `[.]`/`(.)`/`[dot]`/`[chấm]`, chữ `"chấm com"`/`"cham vn"`, dấu phẩy `,com`, ký tự ẩn zero-width/Cyrillic/Fullwidth (`。`/`／`), giao thức sai `hxxps://`/`htps://`/`ttps://`/`https;//`/`h t t p s : / /`, khoảng trắng chèn giữa tên miền (`youtube . com / watch`), link mã hóa **Base64 (`aHR0cHM6Ly...`)**, URL-encoded (`https%3A%2F%2F...`) và gỡ link bọc chuyển tiếp (`l.facebook.com`, `google.com/url`, `youtube.com/redirect`). Hoạt động tự động trên **Thanh địa chỉ**, **Chia sẻ từ app khác (`ACTION_SEND`)**, **Menu bôi đen chữ (`🔗 Mở link đã sửa`)**, **Quét mã QR** và nút 1 chạm **`🔗 Sửa link Clipboard`**.

## 12 Nâng cấp Cao cấp Flagship

- **🔐 Khóa Vân Tay / Khuôn Mặt (`BiometricPrompt`)**: Mở Kho Ẩn & Tab Ẩn Danh bằng sinh trắc học 1 chạm, tự động khóa lại khi rời ứng dụng.
- **🛡️ Mã Hóa Kho Ẩn chuẩn `AES-256-GCM` (`AndroidKeyStore`)**: Tự động mã hóa tệp PDF/Ảnh/Video/File trong Kho Ẩn và giải mã an toàn trong bộ nhớ đệm tạm khi mở xem.
- **⚙️ Quyền Riêng Theo Từng Trang Web (`Per-Site Controls`)**: Chạm biểu tượng khóa `🔒` trên thanh địa chỉ để bật/tắt riêng Chặn QC, JavaScript, Cookie, Chế độ PC và Cỡ chữ cho từng tên miền.
- **📑 Vuốt Thanh Địa Chỉ Chuyển Tab & Nhóm Tab Theo Màu (`Tab Groups`)**: Vuốt trái/phải ngay trên thanh Omnibox để chuyển tab cực mượt + phân nhóm tab (Công việc, Video, Đọc báo, Mua sắm, Riêng tư).
- **🔊 Đọc Báo Bằng Giọng Nói (`Read Aloud TTS`)**: Đọc to nội dung bài viết Tiếng Việt/Tiếng Anh chạy nền kèm tốc độ `0.8x–2.0x` và chuyển câu trước/sau.
- **📸 Chụp Ảnh Cuộn Toàn Trang Dài (`Full-Page Screenshot`)**: Chụp toàn bộ chiều dài website thành 1 ảnh nét cao và cất thẳng vào Kho Ẩn.
- **❄️ Tiết Kiệm RAM Thông Minh (`Tab Freezer`)**: Tự ngủ đông tab nền lâu không mở (và nút đóng băng 1 chạm trong Quản lý Tab).
- **🚀 Hàng Đợi Tải Nền Pause/Resume (`BackgroundDownloadService`)**: Tải nhiều file liên tiếp với HTTP Range Resume, giữ kết nối qua Foreground Service ngay cả khi tắt màn hình.
- **🪟 Video Nổi Thu Nhỏ Trong App (`In-App Mini Player`)**: Kéo thả cửa sổ video nổi ngay trong XBrowser để vừa xem vừa lướt tab khác.
- **🌐 Phụ Đề Song Ngữ AI Việt-Anh**: Tự bắt phụ đề YouTube/`.vtt` và dịch sang Tiếng Việt song ngữ thời gian thực chuẩn `TrustedHTML`.
- **✍️ Menu AI Nổi Khi Bôi Đen Chữ (`Smart Text Selection`)**: Bôi đen bất kỳ đoạn chữ nào hiện ngay `✨ Hỏi Gemini`, `🌐 Dịch nhanh tại chỗ`, `🔊 Đọc to`, `🔍 Tìm Google`.
- **📷 Quét Mã QR & Mã Vạch Tích Hợp (`Camera2` + `ZXing`)**: Quét trực tiếp từ camera (có đèn flash) hoặc giải mã QR từ ảnh máy/Kho Ẩn.

## Tính năng cốt lõi đã có sẵn

- **Kho Ẩn Tích Hợp Đa Định Dạng (PDF, Ảnh, File, Video, Âm Thanh & File Nén)**: Bảo vệ bằng mã PIN 4 số & `.nomedia`, cho phép thêm trực tiếp nhiều tệp từ máy (`➕ Thêm PDF / Ảnh / File / Video`), lọc theo `PDF / Ảnh / Video / File` và mở trực tiếp bên trong app: **trình đọc PDF gốc** (`PdfRenderer`, thu phóng 2 ngón 5x, chuyển trang), **trình xem Ảnh** (zoom 6x, xoay 90°, lật gương), **trình phát Video** (-10s/+10s, tốc độ 2x, lặp), **trình phát Âm thanh**, **trình đọc Tài liệu/Code/JSON/HTML**, **xem danh sách file nén `.zip`** và mở ngoài/xuất Download cho mọi định dạng.
- **Gọi Nhanh AI Gemini Khi Đăng Nhập Google (`✨ Gemini AI`)**: Khi đã đăng nhập Tài khoản Google, nút **`✨ Gemini`** tự động xuất hiện ngay trên thanh địa chỉ và Trang chủ (hỗ trợ gọi bằng giọng nói `"Hỏi Gemini ..."` / `"Mở Gemini"`). Mở ngăn trượt Gemini Kính Lỏng dùng chung phiên Google (không thoát trang hiện tại, giữ nguyên cuộc trò chuyện), hỗ trợ 1 chạm **`📄 Tóm tắt trang này`**, **`🌐 Dịch & Giải thích`**, **`🎤 Hỏi giọng nói`** và mở toàn tab.
- **Đồng Bộ Tài Khoản Google (`☁️ Google Account Sync`)**: Đăng nhập Tài khoản Google mượt mà (tự gỡ dấu hiệu WebView `; wv` chống lỗi `403 disallowed_useragent`), tự nhận diện tên/email & giữ phiên đăng nhập trên YouTube/Gmail/Drive/Chrome Web Store; liên kết & đồng bộ Dấu trang, Lối tắt, Lịch sử, Add-on Chrome và Giao diện Kính Lỏng trực tiếp qua **Google Drive** (SAF persistable URI), hỗ trợ **Tự động đồng bộ**, **Nhập Dấu trang Chrome (`bookmarks.html`)** và mở nhanh Mật khẩu Google / Google Drive / Hoạt động Google.

- **Sử Dụng Chung Add-on Google Chrome Toàn Trình Duyệt**: Tự động bật chế độ Chrome PC khi mở Chrome Web Store để cài 1 chạm không bị chặn di động; cài từ file `.crx`/`.zip`/`.user.js` trực tiếp trên máy (`📂 Cài .crx/.zip`), xuất/nhập bộ đồng bộ Add-on qua Clipboard (`📤 Chép bộ Add-on` / `📥 Nhập đồng bộ`) và dùng chung đồng thời trên mọi tab (Thường, Ẩn danh, Trang máy tính) với lớp tương thích `chrome.storage.sync/local`, `chrome.i18n`, `chrome.tabs`, `GM_*`.
- **Truy Cập Trang Máy Tính (Desktop Site PC)**: Nút bật nhanh `PC` 1 chạm ngay trên thanh địa chỉ, tùy chọn `🖥 Luôn Truy Cập Trang Máy Tính (PC)` cho toàn trình duyệt hoặc theo từng tab — kết hợp User-Agent Chrome Desktop và khung nhìn PC `1280px` chuẩn `TrustedHTML` giúp mọi website hiển thị trọn vẹn bố cục máy tính.
- **Bộ Gõ Tiếng Việt Tích Hợp (`🇻🇳 Telex / VNI`)**: Hỗ trợ gõ Tiếng Việt có dấu trực tiếp trong mọi ô nhập web (`<input>`, `<textarea>`, `contenteditable` như YouTube, mạng xã hội, diễn đàn) với chế độ **Telex** / **VNI** / **Tắt**, tự động đặt dấu đúng vần Tiếng Việt và hoàn tác khi gõ lặp phím.
- **Đo Tốc Độ Mạng Trực Tiếp (`⚡ Speed Test`)**: Đo **Ping (ms)**, **Jitter (ms)**, tốc độ **Tải xuống đa luồng (Mbps)** và **Tải lên (Mbps)** theo thời gian thực ngay trong ứng dụng, kèm xếp hạng chất lượng xem video 4K/Full HD và lưu kết quả đo gần nhất.
- **Chặn Quảng Cáo YouTube Chuyên Biệt (`▶️ Chặn Quảng Cáo YouTube`)**: Tùy chọn bật/tắt riêng trong Cài đặt — cắt luồng quảng cáo YouTube ngay tầng mạng & JSON `youtubei/v1/player`, ẩn banner tài trợ/thông báo chặn QC chuẩn `TrustedHTML` và tự tắt tiếng/tua bỏ qua ngay lập tức nếu quảng cáo video xuất hiện.
- **Giao Diện Kính Lỏng Tùy Chỉnh (Liquid Glass) & Bố Cục Kiểu Chrome**: Thanh địa chỉ dạng viên thuốc trong mờ có ánh viền pha lê, nút `[N]` quản lý Tab dạng lưới 2 cột và menu `⋮` chuẩn Chrome, Trang chủ logo Google + ô tìm kiếm kính lỏng + lưới lối tắt tròn 4 cột, 7 chủ đề (gồm **Kính Lỏng Tối** & **Kính Lỏng Sáng**), thanh trượt chỉnh trực tiếp Độ trong suốt kính (`35%–95%`), Độ sáng viền pha lê (`15%–100%`), Độ bo góc (`12–28dp`), 6 màu ánh kính khúc xạ và tùy chọn chuyển **Thanh Địa Chỉ Xuống Dưới (1 Tay)**.
- **Trình Duyệt Mặc Định Hệ Thống (`ROLE_BROWSER`)**: Đăng ký đầy đủ `ACTION_VIEW` (`http`/`https`), `ACTION_SEND`, `ACTION_WEB_SEARCH` để mở trực tiếp mọi liên kết từ Zalo, Telegram, Messenger, SMS và đặt làm trình duyệt mặc định ngay trong Cài đặt.
- **Thư Viện Trình Duyệt & Tìm Kiếm Giọng Nói Lõi Kép**: Dấu trang vĩnh viễn (`★`), Lịch sử duyệt web, Quản lý Tải xuống, Lối tắt Trang chủ, Gợi ý tìm kiếm Google trực tiếp và **Tìm kiếm bằng giọng nói (`🎤`)** Tiếng Việt / Tiếng Anh kèm lệnh nhanh (`"Mở YouTube"`, `"Tìm trên YouTube ..."`).
- **Siêu Phân Luồng 32/64/128L, Thanh Tải Đính Kèm, Kho Ẩn PIN & Trình Phát Video 4K**: Tải song song tối đa 128 luồng, tùy chọn **📌 Đính Kèm Thanh Tải Trên Màn Hình** trong Cài đặt (ghim cố định thanh tải nhanh 32/64/128L, tải video 1 chạm, dán link tải & tiến trình trực tiếp ngay trên thanh điều hướng), Kho Ẩn khóa PIN 4 số, nhận diện độ phân giải cao nhất/thấp nhất, zoom tiêu điểm 2 ngón tay 8x và phát video chuẩn TrustedHTML mượt mà trên YouTube, XVideos, Videoxx.

![XBrowser Turbo UI Mockup](mockups/xbrowser_turbo_ui.jpg)
