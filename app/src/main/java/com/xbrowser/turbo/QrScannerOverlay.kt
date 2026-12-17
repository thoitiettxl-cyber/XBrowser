package com.xbrowser.turbo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.SurfaceTexture
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.net.Uri
import android.os.Handler
import android.os.HandlerThread
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer

object QrDecodeHelper {
    private fun newReader(): MultiFormatReader = MultiFormatReader().apply {
        setHints(mapOf(DecodeHintType.TRY_HARDER to true))
    }

    fun decodeFromYuvBytes(yBytes: ByteArray, width: Int, height: Int): String? {
        return runCatching {
            val source = PlanarYUVLuminanceSource(yBytes, width, height, 0, 0, width, height, false)
            newReader().decodeWithState(BinaryBitmap(HybridBinarizer(source)))?.text
        }.getOrNull()
    }

    fun decodeFromBitmap(bitmap: Bitmap): String? {
        return runCatching {
            val w = bitmap.width
            val h = bitmap.height
            val pixels = IntArray(w * h)
            bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
            val source = RGBLuminanceSource(w, h, pixels)
            newReader().decodeWithState(BinaryBitmap(HybridBinarizer(source)))?.text
        }.getOrNull()
    }

    fun decodeFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while ((bounds.outWidth / sample) > 1280 || (bounds.outHeight / sample) > 1280) sample *= 2
            val bmp = BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return null
            val res = decodeFromBitmap(bmp)
            bmp.recycle()
            res
        }.getOrNull()
    }
}

@Composable
fun QrScannerOverlay(
    scannedValue: String?,
    onResultDetected: (String) -> Unit,
    onPickImageQr: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onAskGemini: (String) -> Unit,
    onRequestCameraPermission: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasCameraPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    var torchOn by remember { mutableStateOf(false) }
    var activeCameraId by remember { mutableStateOf<String?>(null) }
    var captureSessionRef by remember { mutableStateOf<CameraCaptureSession?>(null) }
    var previewBuilderRef by remember { mutableStateOf<CaptureRequest.Builder?>(null) }
    var cameraDeviceRef by remember { mutableStateOf<CameraDevice?>(null) }
    var imageReaderRef by remember { mutableStateOf<ImageReader?>(null) }
    var bgThreadRef by remember { mutableStateOf<HandlerThread?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { captureSessionRef?.close() }
            runCatching { cameraDeviceRef?.close() }
            runCatching { imageReaderRef?.close() }
            runCatching { bgThreadRef?.quitSafely() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05060A))
    ) {
        if (hasCameraPerm) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            @SuppressLint("MissingPermission")
                            override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                                runCatching {
                                    val cm = ctx.getSystemService(CameraManager::class.java) ?: return
                                    val camId = cm.cameraIdList.firstOrNull { id ->
                                        cm.getCameraCharacteristics(id)
                                            .get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                                    } ?: cm.cameraIdList.firstOrNull() ?: return
                                    activeCameraId = camId

                                    val thread = HandlerThread("xb_qr_cam").apply { start() }
                                    bgThreadRef = thread
                                    val handler = Handler(thread.looper)

                                    val reader = ImageReader.newInstance(640, 480, ImageFormat.YUV_420_888, 2)
                                    imageReaderRef = reader
                                    var lastScanMs = 0L
                                    reader.setOnImageAvailableListener({ ir ->
                                        val img = ir.acquireLatestImage() ?: return@setOnImageAvailableListener
                                        try {
                                            val now = System.currentTimeMillis()
                                            if (now - lastScanMs < 260L) return@setOnImageAvailableListener
                                            lastScanMs = now
                                            val yPlane = img.planes[0]
                                            val buf = yPlane.buffer
                                            val bytes = ByteArray(buf.remaining())
                                            buf.get(bytes)
                                            val decoded = QrDecodeHelper.decodeFromYuvBytes(bytes, img.width, img.height)
                                            if (!decoded.isNullOrBlank()) {
                                                post { onResultDetected(decoded) }
                                            }
                                        } finally {
                                            img.close()
                                        }
                                    }, handler)

                                    cm.openCamera(camId, object : CameraDevice.StateCallback() {
                                        override fun onOpened(camera: CameraDevice) {
                                            cameraDeviceRef = camera
                                            st.setDefaultBufferSize(1280, 720)
                                            val previewSurface = Surface(st)
                                            val builder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW).apply {
                                                addTarget(previewSurface)
                                                addTarget(reader.surface)
                                                set(CaptureRequest.CONTROL_AF_MODE, CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE)
                                            }
                                            previewBuilderRef = builder
                                            @Suppress("DEPRECATION")
                                            camera.createCaptureSession(
                                                listOf(previewSurface, reader.surface),
                                                object : CameraCaptureSession.StateCallback() {
                                                    override fun onConfigured(session: CameraCaptureSession) {
                                                        captureSessionRef = session
                                                        runCatching { session.setRepeatingRequest(builder.build(), null, handler) }
                                                    }
                                                    override fun onConfigureFailed(session: CameraCaptureSession) {}
                                                },
                                                handler
                                            )
                                        }

                                        override fun onDisconnected(camera: CameraDevice) {
                                            camera.close()
                                        }

                                        override fun onError(camera: CameraDevice, error: Int) {
                                            camera.close()
                                        }
                                    }, handler)
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) {}
                            override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean = true
                            override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                        }
                    }
                }
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("📷", fontSize = 44.sp)
                Text(
                    text = "Cần quyền Camera để quét mã QR trực tiếp",
                    color = CinemaColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaColors.Cyan.copy(alpha = 0.2f))
                        .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(12.dp))
                        .clickable { onRequestCameraPermission() }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text("Cấp quyền Camera", color = CinemaColors.Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Center Reticle Frame
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(240.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(2.5.dp, CinemaColors.Cyan, RoundedCornerShape(22.dp))
        )

        // Top Bar
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Color(0xAA05060A))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📷 Quét Mã QR & Mã Vạch", color = CinemaColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasCameraPerm) {
                    Text(
                        text = if (torchOn) "🔦 Bật" else "🔦 Đèn",
                        color = if (torchOn) CinemaColors.Gold else CinemaColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(CinemaColors.Surface)
                            .clickable {
                                torchOn = !torchOn
                                runCatching {
                                    previewBuilderRef?.set(
                                        CaptureRequest.FLASH_MODE,
                                        if (torchOn) CaptureRequest.FLASH_MODE_TORCH else CaptureRequest.FLASH_MODE_OFF
                                    )
                                    val builder = previewBuilderRef ?: return@runCatching
                                    captureSessionRef?.setRepeatingRequest(builder.build(), null, null)
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = "🖼 Từ ảnh",
                    color = CinemaColors.Cyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CinemaColors.Surface)
                        .clickable { onPickImageQr() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Text(
                    text = "✕",
                    color = CinemaColors.Crimson,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CinemaColors.Surface)
                        .clickable { onDismiss() }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Bottom Result Card
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xE60B0E17))
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (scannedValue.isNullOrBlank()) {
                Text(
                    text = "Đưa mã QR / mã vạch vào giữa khung hoặc chọn \"🖼 Từ ảnh\" để quét từ ảnh có sẵn",
                    color = CinemaColors.TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                val repairedQr = SmartLinkRepairEngine.tryRepair(scannedValue)
                val targetOpenUrl = repairedQr?.repairedUrl
                val isLink = !targetOpenUrl.isNullOrBlank()
                Text(
                    text = if (repairedQr?.wasRepaired == true) "✅ Đã nhận diện & sửa link QR:" else "✅ Đã quét được mã:",
                    color = CinemaColors.Emerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = targetOpenUrl ?: scannedValue,
                    color = CinemaColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLink && targetOpenUrl != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CinemaColors.Emerald.copy(alpha = 0.22f))
                                .border(1.dp, CinemaColors.Emerald, RoundedCornerShape(10.dp))
                                .clickable { onOpenUrl(targetOpenUrl) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🌐 Mở liên kết", color = CinemaColors.Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CinemaColors.Cyan.copy(alpha = 0.18f))
                            .border(1.dp, CinemaColors.Cyan, RoundedCornerShape(10.dp))
                            .clickable { onCopyText(scannedValue) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📋 Sao chép", color = CinemaColors.Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.2f))
                            .border(1.dp, Color(0xFF8B5CF6), RoundedCornerShape(10.dp))
                            .clickable { onAskGemini(scannedValue) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✨ Hỏi Gemini", color = Color(0xFFC4B5FD), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
