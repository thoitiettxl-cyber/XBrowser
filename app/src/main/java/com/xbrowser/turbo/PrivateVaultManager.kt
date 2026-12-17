package com.xbrowser.turbo

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

enum class VaultFileKind(val icon: String, val label: String) {
    VIDEO("🎬", "Video"),
    IMAGE("🖼", "Ảnh"),
    PDF("📄", "PDF"),
    AUDIO("🎵", "Âm thanh"),
    TEXT("📝", "Tài liệu"),
    ARCHIVE("📦", "File nén"),
    OTHER("📁", "Tệp")
}

data class VaultMediaItem(
    val file: File,
    val name: String,
    val kind: VaultFileKind,
    val sizeBytes: Long,
    val modifiedMs: Long,
    val isEncrypted: Boolean = false
) {
    val isVideo: Boolean get() = kind == VaultFileKind.VIDEO
}

data class HyperDownloadResult(
    val fileName: String,
    val sizeBytes: Long,
    val savedToVault: Boolean,
    val vaultFile: File?,
    val displayLocation: String
)

private data class ProbeResult(
    val finalUrl: String,
    val contentType: String,
    val totalBytes: Long,
    val supportsRange: Boolean,
    val suggestedName: String?
)

object PrivateVaultManager {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val hyperIoDispatcher = Dispatchers.IO.limitedParallelism(128)

    private fun vaultDir(context: Context): File {
        val dir = File(context.filesDir, "private_vault")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val nomedia = File(dir, ".nomedia")
        if (!nomedia.exists()) {
            runCatching { nomedia.createNewFile() }
        }
        return dir
    }

    fun classifyFile(fileName: String): VaultFileKind {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "mp4", "webm", "mkv", "ts", "mov", "m4v", "3gp", "avi", "flv" -> VaultFileKind.VIDEO
            "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif" -> VaultFileKind.IMAGE
            "pdf" -> VaultFileKind.PDF
            "mp3", "m4a", "wav", "ogg", "aac", "flac", "opus" -> VaultFileKind.AUDIO
            "txt", "md", "json", "xml", "csv", "log", "html", "htm", "css", "js", "kt", "java", "py", "yml", "yaml", "ini", "conf", "sh", "sql" -> VaultFileKind.TEXT
            "zip", "crx", "jar" -> VaultFileKind.ARCHIVE
            else -> VaultFileKind.OTHER
        }
    }

    fun listItems(context: Context): List<VaultMediaItem> {
        val dir = vaultDir(context)
        return dir.listFiles()
            ?.filter { file ->
                file.isFile && !file.name.startsWith(".") && !file.name.endsWith(".part")
            }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                VaultMediaItem(
                    file = file,
                    name = file.name,
                    kind = classifyFile(file.name),
                    sizeBytes = file.length(),
                    modifiedMs = file.lastModified(),
                    isEncrypted = VaultCryptoEngine.isEncryptedFile(file)
                )
            }
            .orEmpty()
    }

    suspend fun importUriToVault(
        context: Context,
        uri: Uri,
        displayName: String?
    ): VaultMediaItem = withContext(Dispatchers.IO) {
        val dir = vaultDir(context)
        val rawName = displayName?.trim().orEmpty().ifBlank {
            uri.lastPathSegment?.substringAfterLast('/')?.trim().orEmpty()
        }
        val mime = context.contentResolver.getType(uri).orEmpty()
        val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime).orEmpty()
        val existingExt = rawName.substringAfterLast('.', "").takeIf { rawName.contains('.') && it.length in 1..6 }.orEmpty()
        val finalExt = existingExt.ifBlank { extFromMime }.lowercase()
        val rawBase = if (rawName.contains('.')) rawName.substringBeforeLast('.') else rawName
        val cleanBase = rawBase
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(48)
            .trim('_', '.')
            .ifBlank { "Vault_File" }
        val candidateName = if (finalExt.isNotBlank()) "$cleanBase.$finalExt" else cleanBase
        var dest = File(dir, candidateName)
        if (dest.exists()) {
            val stamp = System.currentTimeMillis() % 100000
            dest = File(
                dir,
                if (finalExt.isNotBlank()) "${cleanBase}_$stamp.$finalExt" else "${cleanBase}_$stamp"
            )
        }
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dest).use { output ->
                input.copyTo(output, bufferSize = 64 * 1024)
            }
        } ?: error("Không thể đọc tệp đã chọn")
        if (dest.length() <= 0L) {
            dest.delete()
            error("Tệp đã chọn trống")
        }
        if (VaultCryptoEngine.isVaultEncryptionEnabled(context)) {
            VaultCryptoEngine.encryptFileInPlace(context, dest)
        }
        VaultMediaItem(
            file = dest,
            name = dest.name,
            kind = classifyFile(dest.name),
            sizeBytes = dest.length(),
            modifiedMs = dest.lastModified(),
            isEncrypted = VaultCryptoEngine.isEncryptedFile(dest)
        )
    }

    suspend fun encryptAllVaultItems(context: Context): Int = withContext(Dispatchers.IO) {
        var count = 0
        listItems(context).forEach { item ->
            if (!item.isEncrypted && VaultCryptoEngine.encryptFileInPlace(context, item.file)) {
                count++
            }
        }
        count
    }

    suspend fun decryptAllVaultItems(context: Context): Int = withContext(Dispatchers.IO) {
        var count = 0
        listItems(context).forEach { item ->
            if (item.isEncrypted && VaultCryptoEngine.decryptFileInPlace(context, item.file)) {
                count++
            }
        }
        count
    }

    fun decodeSampledBitmap(file: File, maxDim: Int = 2400): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val w = bounds.outWidth
            val h = bounds.outHeight
            if (w <= 0 || h <= 0) return null
            var sample = 1
            while ((w / sample) > maxDim || (h / sample) > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    fun readTextPreview(file: File, maxBytes: Int = 180_000): String {
        return runCatching {
            val len = file.length().coerceAtMost(maxBytes.toLong()).toInt()
            val buf = ByteArray(len)
            FileInputStream(file).use { inp ->
                var offset = 0
                while (offset < len) {
                    val r = inp.read(buf, offset, len - offset)
                    if (r <= 0) break
                    offset += r
                }
                val text = String(buf, 0, offset, Charsets.UTF_8)
                if (file.length() > maxBytes) "$text\n\n... (Đã rút gọn hiển thị ${maxBytes / 1000} KB đầu tiên)" else text
            }
        }.getOrDefault("Không thể đọc nội dung văn bản của tệp này.")
    }

    fun listZipEntries(file: File, limit: Int = 200): List<String> {
        return runCatching {
            val out = mutableListOf<String>()
            java.util.zip.ZipInputStream(FileInputStream(file)).use { zis ->
                while (out.size < limit) {
                    val entry = zis.nextEntry ?: break
                    val sizeKb = if (entry.size > 0) " (${entry.size / 1024} KB)" else ""
                    out.add((if (entry.isDirectory) "📁 " else "📄 ") + entry.name + sizeKb)
                    zis.closeEntry()
                }
            }
            out
        }.getOrDefault(emptyList())
    }

    fun openItemExternally(context: Context, item: VaultMediaItem): Boolean {
        return runCatching {
            val readable = if (item.isEncrypted) VaultCryptoEngine.decryptToTempFile(context, item.file) else item.file
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", readable)
            val mime = guessMimeType(item.name, "application/octet-stream")
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Mở tệp với..."))
            true
        }.getOrDefault(false)
    }

    fun saveSnapshotToVault(context: Context, pngBytes: ByteArray): File {
        val dir = vaultDir(context)
        val outFile = File(dir, "Snap_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { it.write(pngBytes) }
        if (VaultCryptoEngine.isVaultEncryptionEnabled(context)) {
            VaultCryptoEngine.encryptFileInPlace(context, outFile)
        }
        return outFile
    }

    suspend fun downloadMp4ToVault(
        context: Context,
        mp4Url: String,
        titleHint: String,
        referer: String,
        userAgent: String,
        cookie: String?,
        onProgress: (Long, Long) -> Unit
    ): File {
        val result = downloadHyperThreaded(
            context = context,
            url = mp4Url,
            fileNameHint = titleHint,
            mimeTypeHint = "video/mp4",
            referer = referer,
            userAgent = userAgent,
            cookie = cookie,
            threadCount = 64,
            saveToVault = true
        ) { state ->
            onProgress(state.downloadedBytes, state.totalBytes)
        }
        return result.vaultFile ?: error("Không tìm thấy tệp sau khi tải")
    }

    suspend fun downloadHyperThreaded(
        context: Context,
        url: String,
        fileNameHint: String,
        mimeTypeHint: String = "",
        referer: String,
        userAgent: String,
        cookie: String?,
        threadCount: Int,
        saveToVault: Boolean,
        onProgress: (HyperDownloadState) -> Unit
    ): HyperDownloadResult = withContext(hyperIoDispatcher) {
        val requestedThreads = threadCount.coerceIn(1, 128)
        val targetLabel = if (saveToVault) "Kho Ẩn" else "Download"

        val probe = probeRemoteFile(
            rawUrl = url,
            referer = referer,
            userAgent = userAgent,
            cookie = cookie
        )

        val isHls = isHlsSource(probe.finalUrl, probe.contentType, mimeTypeHint)
        val finalName = buildCleanFileName(
            url = probe.finalUrl,
            hint = fileNameHint,
            suggested = probe.suggestedName,
            mimeType = probe.contentType.ifBlank { mimeTypeHint },
            forceTsForHls = isHls
        )
        val mime = guessMimeType(finalName, probe.contentType.ifBlank { mimeTypeHint })

        val workDir = if (saveToVault) {
            vaultDir(context)
        } else {
            File(context.cacheDir, "xb_hyper_dl").apply { mkdirs() }
        }
        val tmpFile = File(workDir, "$finalName.part")
        if (tmpFile.exists()) tmpFile.delete()

        val downloadedCounter = AtomicLong(0L)
        val activeWorkers = AtomicInteger(0)
        val totalRef = AtomicLong(probe.totalBytes.coerceAtLeast(0L))

        try {
            coroutineScope {
                val reporterJob = launch {
                    var prevBytes = 0L
                    var prevTime = System.currentTimeMillis()
                    while (isActive) {
                        delay(180L)
                        val now = System.currentTimeMillis()
                        val curBytes = downloadedCounter.get()
                        val elapsedMs = (now - prevTime).coerceAtLeast(1L)
                        val speed = ((curBytes - prevBytes).coerceAtLeast(0L) * 1000L) / elapsedMs
                        prevBytes = curBytes
                        prevTime = now
                        val total = totalRef.get()
                        val pct = if (total > 0L) {
                            ((curBytes * 100L) / total).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        val snapshot = HyperDownloadState(
                            active = true,
                            fileName = finalName,
                            progressPercent = pct,
                            downloadedBytes = curBytes,
                            totalBytes = total,
                            speedBytesPerSec = speed,
                            activeThreads = activeWorkers.get().coerceAtLeast(1),
                            targetLabel = targetLabel
                        )
                        withContext(Dispatchers.Main) {
                            onProgress(snapshot)
                        }
                    }
                }

                try {
                    when {
                        isHls -> {
                            downloadHlsMultiThreaded(
                                context = context,
                                playlistUrl = probe.finalUrl,
                                tmpOutFile = tmpFile,
                                referer = referer,
                                userAgent = userAgent,
                                cookie = cookie,
                                maxConcurrency = requestedThreads,
                                downloadedCounter = downloadedCounter,
                                totalRef = totalRef,
                                activeWorkers = activeWorkers
                            )
                        }

                        probe.supportsRange && probe.totalBytes > 256L * 1024L -> {
                            downloadRangeMultiThreaded(
                                fileUrl = probe.finalUrl,
                                tmpFile = tmpFile,
                                totalBytes = probe.totalBytes,
                                workerThreads = requestedThreads,
                                referer = referer,
                                userAgent = userAgent,
                                cookie = cookie,
                                downloadedCounter = downloadedCounter,
                                activeWorkers = activeWorkers
                            )
                        }

                        else -> {
                            downloadSingleStream(
                                fileUrl = probe.finalUrl,
                                tmpFile = tmpFile,
                                referer = referer,
                                userAgent = userAgent,
                                cookie = cookie,
                                downloadedCounter = downloadedCounter,
                                totalRef = totalRef,
                                activeWorkers = activeWorkers
                            )
                        }
                    }
                } finally {
                    reporterJob.cancel()
                }
            }

            val finalSize = tmpFile.length()
            if (finalSize <= 0L) {
                error("Tệp tải xuống rỗng")
            }

            if (saveToVault) {
                val outFile = File(workDir, finalName)
                if (outFile.exists()) outFile.delete()
                if (!tmpFile.renameTo(outFile)) {
                    FileInputStream(tmpFile).use { inp ->
                        FileOutputStream(outFile).use { out -> inp.copyTo(out) }
                    }
                    tmpFile.delete()
                }
                if (VaultCryptoEngine.isVaultEncryptionEnabled(context)) {
                    VaultCryptoEngine.encryptFileInPlace(context, outFile)
                }
                HyperDownloadResult(
                    fileName = outFile.name,
                    sizeBytes = outFile.length(),
                    savedToVault = true,
                    vaultFile = outFile,
                    displayLocation = "Kho Ẩn (.nomedia)"
                )
            } else {
                val loc = savePublicDownload(context, tmpFile, finalName, mime)
                tmpFile.delete()
                HyperDownloadResult(
                    fileName = finalName,
                    sizeBytes = finalSize,
                    savedToVault = false,
                    vaultFile = null,
                    displayLocation = loc
                )
            }
        } catch (t: Throwable) {
            tmpFile.delete()
            throw t
        }
    }

    private fun openResolvedConnection(
        rawUrl: String,
        referer: String,
        userAgent: String,
        cookie: String?,
        rangeHeader: String? = null,
        readTimeoutMs: Int = 45_000
    ): Pair<String, HttpURLConnection> {
        var currentUrl = rawUrl
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", userAgent)
                setRequestProperty("Accept-Encoding", "identity")
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                if (!cookie.isNullOrBlank()) setRequestProperty("Cookie", cookie)
                if (!rangeHeader.isNullOrBlank()) setRequestProperty("Range", rangeHeader)
            }
            val code = conn.responseCode
            if (code in 301..308) {
                val loc = conn.getHeaderField("Location") ?: run {
                    conn.disconnect()
                    error("Thiếu tiêu đề chuyển hướng")
                }
                conn.disconnect()
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                return currentUrl to conn
            }
        }
        error("Quá nhiều chuyển hướng HTTP")
    }

    private fun probeRemoteFile(
        rawUrl: String,
        referer: String,
        userAgent: String,
        cookie: String?
    ): ProbeResult {
        val (finalUrl, conn) = openResolvedConnection(
            rawUrl = rawUrl,
            referer = referer,
            userAgent = userAgent,
            cookie = cookie,
            rangeHeader = "bytes=0-0",
            readTimeoutMs = 20_000
        )
        try {
            val code = conn.responseCode
            if (code !in 200..299 && code != 416) {
                error("HTTP $code")
            }
            val contentType = conn.contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
            val dispositionName = parseContentDispositionName(conn.getHeaderField("Content-Disposition"))
            val contentRange = conn.getHeaderField("Content-Range")
            var totalBytes = -1L
            var supportsRange = false

            if (code == 206 && !contentRange.isNullOrBlank()) {
                val slashIdx = contentRange.lastIndexOf('/')
                if (slashIdx >= 0) {
                    val parsedTotal = contentRange.substring(slashIdx + 1).trim().toLongOrNull()
                    if (parsedTotal != null && parsedTotal > 0L) {
                        totalBytes = parsedTotal
                        supportsRange = true
                    }
                }
            } else if (code == 416 && !contentRange.isNullOrBlank()) {
                val slashIdx = contentRange.lastIndexOf('/')
                if (slashIdx >= 0) {
                    totalBytes = contentRange.substring(slashIdx + 1).trim().toLongOrNull() ?: -1L
                }
            }

            if (totalBytes <= 0L && code in 200..299 && code != 206) {
                totalBytes = conn.contentLengthLong
            }

            return ProbeResult(
                finalUrl = finalUrl,
                contentType = contentType,
                totalBytes = totalBytes,
                supportsRange = supportsRange,
                suggestedName = dispositionName
            )
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun downloadRangeMultiThreaded(
        fileUrl: String,
        tmpFile: File,
        totalBytes: Long,
        workerThreads: Int,
        referer: String,
        userAgent: String,
        cookie: String?,
        downloadedCounter: AtomicLong,
        activeWorkers: AtomicInteger
    ) = coroutineScope {
        val minChunkSize = 64L * 1024L
        val actualThreads = minOf(
            workerThreads.coerceIn(1, 128),
            maxOf(1, (totalBytes / minChunkSize).toInt())
        )
        RandomAccessFile(tmpFile, "rw").use { raf ->
            raf.setLength(totalBytes)
        }

        val chunkSize = totalBytes / actualThreads
        val jobs = (0 until actualThreads).map { index ->
            val start = index.toLong() * chunkSize
            val end = if (index == actualThreads - 1) {
                totalBytes - 1L
            } else {
                start + chunkSize - 1L
            }
            async(hyperIoDispatcher) {
                downloadByteChunkWithRetry(
                    fileUrl = fileUrl,
                    tmpFile = tmpFile,
                    rangeStart = start,
                    rangeEnd = end,
                    referer = referer,
                    userAgent = userAgent,
                    cookie = cookie,
                    downloadedCounter = downloadedCounter,
                    activeWorkers = activeWorkers
                )
            }
        }
        jobs.awaitAll()
    }

    private suspend fun downloadByteChunkWithRetry(
        fileUrl: String,
        tmpFile: File,
        rangeStart: Long,
        rangeEnd: Long,
        referer: String,
        userAgent: String,
        cookie: String?,
        downloadedCounter: AtomicLong,
        activeWorkers: AtomicInteger
    ) {
        var currentOffset = rangeStart
        var lastError: Throwable? = null

        for (attempt in 1..4) {
            if (currentOffset > rangeEnd) return
            activeWorkers.incrementAndGet()
            var conn: HttpURLConnection? = null
            try {
                val (_, opened) = openResolvedConnection(
                    rawUrl = fileUrl,
                    referer = referer,
                    userAgent = userAgent,
                    cookie = cookie,
                    rangeHeader = "bytes=$currentOffset-$rangeEnd"
                )
                conn = opened
                val code = opened.responseCode
                if (code != HttpURLConnection.HTTP_PARTIAL && code != HttpURLConnection.HTTP_OK) {
                    error("HTTP $code ở phân đoạn $currentOffset-$rangeEnd")
                }
                if (code == HttpURLConnection.HTTP_OK && currentOffset > 0L) {
                    error("Máy chủ từ chối Range ở offset $currentOffset")
                }

                RandomAccessFile(tmpFile, "rw").use { raf ->
                    raf.seek(currentOffset)
                    opened.inputStream.use { inp ->
                        val buf = ByteArray(32 * 1024)
                        while (currentOffset <= rangeEnd) {
                            val remaining = (rangeEnd - currentOffset + 1L).coerceAtMost(buf.size.toLong()).toInt()
                            val n = inp.read(buf, 0, remaining)
                            if (n <= 0) break
                            raf.write(buf, 0, n)
                            currentOffset += n
                            downloadedCounter.addAndGet(n.toLong())
                        }
                    }
                }

                if (currentOffset > rangeEnd) {
                    return
                }
                lastError = IllegalStateException("Kết nối đóng sớm tại byte $currentOffset/$rangeEnd")
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                lastError = t
            } finally {
                conn?.disconnect()
                activeWorkers.decrementAndGet()
            }
            if (attempt < 4) {
                delay(250L * attempt)
            }
        }
        throw lastError ?: IllegalStateException("Lỗi tải phân đoạn $rangeStart-$rangeEnd")
    }

    private suspend fun downloadHlsMultiThreaded(
        context: Context,
        playlistUrl: String,
        tmpOutFile: File,
        referer: String,
        userAgent: String,
        cookie: String?,
        maxConcurrency: Int,
        downloadedCounter: AtomicLong,
        totalRef: AtomicLong,
        activeWorkers: AtomicInteger
    ) = coroutineScope {
        var resolvedPlaylistUrl = playlistUrl
        var playlistText = fetchTextResource(resolvedPlaylistUrl, referer, userAgent, cookie)

        // Pick highest bandwidth/resolution variant if this is a Master Playlist
        if (playlistText.contains("#EXT-X-STREAM-INF")) {
            val bestVariant = pickBestHlsVariant(resolvedPlaylistUrl, playlistText)
            if (bestVariant != null) {
                resolvedPlaylistUrl = bestVariant
                playlistText = fetchTextResource(resolvedPlaylistUrl, referer, userAgent, cookie)
            }
        }

        val segmentUrls = parseHlsSegmentUrls(resolvedPlaylistUrl, playlistText)
        if (segmentUrls.isEmpty()) {
            error("Playlist HLS không có phân đoạn video")
        }

        val segTempDir = File(context.cacheDir, "xb_hls_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val semaphore = Semaphore(maxConcurrency.coerceIn(1, 128))
            val completedSegments = AtomicInteger(0)
            // Estimate virtual progress denominator using average segment size scaled by total count
            totalRef.set(segmentUrls.size.toLong() * 256L * 1024L)

            val jobs = segmentUrls.mapIndexed { idx, segUrl ->
                async(hyperIoDispatcher) {
                    semaphore.withPermit {
                        val segFile = File(segTempDir, String.format("seg_%05d.bin", idx))
                        downloadSegmentWithRetry(
                            segUrl = segUrl,
                            destFile = segFile,
                            referer = referer,
                            userAgent = userAgent,
                            cookie = cookie,
                            downloadedCounter = downloadedCounter,
                            activeWorkers = activeWorkers
                        )
                        val doneCount = completedSegments.incrementAndGet()
                        val avgSegBytes = (downloadedCounter.get() / doneCount.coerceAtLeast(1)).coerceAtLeast(64L * 1024L)
                        totalRef.set(avgSegBytes * segmentUrls.size.toLong())
                        segFile
                    }
                }
            }

            val orderedSegFiles = jobs.awaitAll()
            FileOutputStream(tmpOutFile).use { out ->
                val copyBuf = ByteArray(64 * 1024)
                for (segFile in orderedSegFiles) {
                    FileInputStream(segFile).use { inp ->
                        while (true) {
                            val n = inp.read(copyBuf)
                            if (n <= 0) break
                            out.write(copyBuf, 0, n)
                        }
                    }
                    segFile.delete()
                }
            }
            totalRef.set(tmpOutFile.length())
            downloadedCounter.set(tmpOutFile.length())
        } finally {
            segTempDir.deleteRecursively()
        }
    }

    private suspend fun downloadSegmentWithRetry(
        segUrl: String,
        destFile: File,
        referer: String,
        userAgent: String,
        cookie: String?,
        downloadedCounter: AtomicLong,
        activeWorkers: AtomicInteger
    ) {
        var lastError: Throwable? = null
        for (attempt in 1..4) {
            activeWorkers.incrementAndGet()
            var conn: HttpURLConnection? = null
            var segBytes = 0L
            try {
                val (_, opened) = openResolvedConnection(
                    rawUrl = segUrl,
                    referer = referer,
                    userAgent = userAgent,
                    cookie = cookie
                )
                conn = opened
                if (opened.responseCode !in 200..299) {
                    error("HTTP ${opened.responseCode}")
                }
                FileOutputStream(destFile).use { fos ->
                    opened.inputStream.use { inp ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val n = inp.read(buf)
                            if (n <= 0) break
                            fos.write(buf, 0, n)
                            segBytes += n
                            downloadedCounter.addAndGet(n.toLong())
                        }
                    }
                }
                return
            } catch (t: Throwable) {
                if (segBytes > 0L) {
                    downloadedCounter.addAndGet(-segBytes)
                }
                destFile.delete()
                if (t is CancellationException) throw t
                lastError = t
            } finally {
                conn?.disconnect()
                activeWorkers.decrementAndGet()
            }
            if (attempt < 4) {
                delay(200L * attempt)
            }
        }
        throw lastError ?: IllegalStateException("Lỗi tải phân đoạn HLS")
    }

    private fun downloadSingleStream(
        fileUrl: String,
        tmpFile: File,
        referer: String,
        userAgent: String,
        cookie: String?,
        downloadedCounter: AtomicLong,
        totalRef: AtomicLong,
        activeWorkers: AtomicInteger
    ) {
        activeWorkers.incrementAndGet()
        var conn: HttpURLConnection? = null
        try {
            val (_, opened) = openResolvedConnection(
                rawUrl = fileUrl,
                referer = referer,
                userAgent = userAgent,
                cookie = cookie,
                readTimeoutMs = 60_000
            )
            conn = opened
            if (opened.responseCode !in 200..299) {
                error("HTTP ${opened.responseCode}")
            }
            val len = opened.contentLengthLong
            if (len > 0L) totalRef.set(len)

            FileOutputStream(tmpFile).use { fos ->
                opened.inputStream.use { inp ->
                    val buf = ByteArray(32 * 1024)
                    while (true) {
                        val n = inp.read(buf)
                        if (n <= 0) break
                        fos.write(buf, 0, n)
                        downloadedCounter.addAndGet(n.toLong())
                    }
                }
            }
        } finally {
            conn?.disconnect()
            activeWorkers.decrementAndGet()
        }
    }

    private fun fetchTextResource(
        rawUrl: String,
        referer: String,
        userAgent: String,
        cookie: String?
    ): String {
        val (_, conn) = openResolvedConnection(
            rawUrl = rawUrl,
            referer = referer,
            userAgent = userAgent,
            cookie = cookie,
            readTimeoutMs = 20_000
        )
        try {
            if (conn.responseCode !in 200..299) {
                error("HTTP ${conn.responseCode} khi đọc playlist")
            }
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun pickBestHlsVariant(masterUrl: String, masterText: String): String? {
        val base = URL(masterUrl)
        val lines = masterText.lines()
        var bestScore = -1L
        var bestUrl: String? = null
        for (i in lines.indices) {
            val line = lines[i].trim()
            if (!line.startsWith("#EXT-X-STREAM-INF")) continue
            val resMatch = Regex("RESOLUTION=\\s*\\d+x(\\d+)", RegexOption.IGNORE_CASE).find(line)
            val height = resMatch?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
            val bwMatch = Regex("BANDWIDTH=(\\d+)", RegexOption.IGNORE_CASE).find(line)
            val bw = bwMatch?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
            val score = height * 100_000_000L + bw

            var targetLine = ""
            for (j in (i + 1) until lines.size) {
                val cand = lines[j].trim()
                if (cand.isNotEmpty() && !cand.startsWith("#")) {
                    targetLine = cand
                    break
                }
            }
            if (targetLine.isNotEmpty() && score >= bestScore) {
                bestScore = score
                bestUrl = URL(base, targetLine).toString()
            }
        }
        return bestUrl
    }

    private fun parseHlsSegmentUrls(playlistUrl: String, playlistText: String): List<String> {
        val base = URL(playlistUrl)
        val out = ArrayList<String>()
        for (rawLine in playlistText.lines()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("#EXT-X-MAP:", ignoreCase = true)) {
                val uriMatch = Regex("URI=\"([^\"]+)\"").find(line)
                val mapUri = uriMatch?.groupValues?.getOrNull(1)
                if (!mapUri.isNullOrBlank()) {
                    out.add(URL(base, mapUri).toString())
                }
                continue
            }
            if (line.startsWith("#")) continue
            out.add(URL(base, line).toString())
        }
        return out
    }

    private fun savePublicDownload(
        context: Context,
        sourceFile: File,
        fileName: String,
        mimeType: String
    ): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/XBrowserTurbo")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(sourceFile).use { inp -> inp.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return "Download/XBrowserTurbo"
            }
        }
        val appDownloads = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: vaultDir(context)
        if (!appDownloads.exists()) appDownloads.mkdirs()
        val destFile = File(appDownloads, fileName)
        if (destFile.exists()) destFile.delete()
        FileInputStream(sourceFile).use { inp ->
            FileOutputStream(destFile).use { out -> inp.copyTo(out) }
        }
        return "Android/Downloads"
    }

    private fun isHlsSource(url: String, contentType: String, mimeHint: String): Boolean {
        val path = runCatching { Uri.parse(url).path?.lowercase() }.getOrNull().orEmpty()
        return path.endsWith(".m3u8") ||
            url.lowercase().contains(".m3u8?") ||
            contentType.contains("mpegurl") ||
            mimeHint.contains("mpegurl", ignoreCase = true)
    }

    private fun parseContentDispositionName(header: String?): String? {
        if (header.isNullOrBlank()) return null
        val utf8Match = Regex("filename\\*=UTF-8''([^;]+)", RegexOption.IGNORE_CASE).find(header)
        val encoded = utf8Match?.groupValues?.getOrNull(1)?.trim()?.trim('"')
        if (!encoded.isNullOrBlank()) {
            return runCatching { URLDecoder.decode(encoded, "UTF-8") }.getOrDefault(encoded)
        }
        val plainMatch = Regex("filename=\"?([^\";]+)\"?", RegexOption.IGNORE_CASE).find(header)
        return plainMatch?.groupValues?.getOrNull(1)?.trim()
    }

    private fun buildCleanFileName(
        url: String,
        hint: String,
        suggested: String?,
        mimeType: String,
        forceTsForHls: Boolean
    ): String {
        val urlSegment = runCatching {
            Uri.parse(url).lastPathSegment.orEmpty()
        }.getOrDefault("")
        val rawCandidate = suggested?.takeIf { it.isNotBlank() }
            ?: hint.takeIf { it.isNotBlank() }
            ?: urlSegment

        val existingExt = when {
            forceTsForHls -> "ts"
            rawCandidate.substringAfterLast('.', "").length in 2..5 && rawCandidate.contains('.') ->
                rawCandidate.substringAfterLast('.').lowercase().replace(Regex("[^a-z0-9]"), "")
            urlSegment.substringAfterLast('.', "").length in 2..5 && urlSegment.contains('.') ->
                urlSegment.substringAfterLast('.').lowercase().replace(Regex("[^a-z0-9]"), "")
            mimeType.contains("mp4") -> "mp4"
            mimeType.contains("webm") -> "webm"
            mimeType.contains("matroska") -> "mkv"
            mimeType.contains("mpeg") -> "mp3"
            mimeType.contains("png") -> "png"
            mimeType.contains("jpeg") -> "jpg"
            mimeType.contains("pdf") -> "pdf"
            mimeType.contains("zip") -> "zip"
            mimeType.contains("android.package-archive") -> "apk"
            else -> "mp4"
        }.ifBlank { "mp4" }

        val rawBase = rawCandidate.substringBeforeLast('.')
        val cleanBase = rawBase
            .ifBlank { "XBrowser_File" }
            .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .take(40)
            .trim('_', '.')
            .ifBlank { "XBrowser_File" }

        return "${cleanBase}_${System.currentTimeMillis() % 100000}.$existingExt"
    }

    private fun guessMimeType(fileName: String, fallbackMime: String): String {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        val mapped = if (ext == "ts") {
            "video/mp2t"
        } else if (ext.isNotEmpty()) {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
        } else {
            null
        }
        return mapped ?: fallbackMime.takeIf { it.contains("/") } ?: "application/octet-stream"
    }

    fun exportToDownloads(context: Context, item: VaultMediaItem): Boolean {
        var tempDec: File? = null
        return try {
            val sourceFile = if (item.isEncrypted) {
                VaultCryptoEngine.decryptToTempFile(context, item.file).also { tempDec = it }
            } else {
                item.file
            }
            val fallbackMime = when (item.kind) {
                VaultFileKind.VIDEO -> "video/mp4"
                VaultFileKind.IMAGE -> "image/png"
                VaultFileKind.PDF -> "application/pdf"
                VaultFileKind.AUDIO -> "audio/mpeg"
                VaultFileKind.TEXT -> "text/plain"
                VaultFileKind.ARCHIVE -> "application/zip"
                VaultFileKind.OTHER -> "application/octet-stream"
            }
            val mime = guessMimeType(item.name, fallbackMime)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val (collection, relDir) = when (item.kind) {
                    VaultFileKind.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI to Environment.DIRECTORY_MOVIES
                    VaultFileKind.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI to Environment.DIRECTORY_PICTURES
                    else -> MediaStore.Downloads.EXTERNAL_CONTENT_URI to Environment.DIRECTORY_DOWNLOADS
                }
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, item.name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mime)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "$relDir/XBrowserTurbo")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(collection, values) ?: return false
                resolver.openOutputStream(uri)?.use { out ->
                    sourceFile.inputStream().use { inp -> inp.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                @Suppress("DEPRECATION")
                val outDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "XBrowserTurbo"
                ).apply { mkdirs() }
                val dest = File(outDir, item.name)
                sourceFile.inputStream().use { inp ->
                    FileOutputStream(dest).use { out -> inp.copyTo(out) }
                }
                true
            }
        } catch (_: Throwable) {
            false
        } finally {
            if (tempDec != null && tempDec?.absolutePath != item.file.absolutePath) {
                runCatching { tempDec?.delete() }
            }
        }
    }

    fun getVaultPin(context: Context): String {
        val prefs = context.getSharedPreferences("xb_vault_prefs", Context.MODE_PRIVATE)
        return prefs.getString("vault_pin", "").orEmpty()
    }

    fun setVaultPin(context: Context, pin: String) {
        val cleanPin = pin.filter { it.isDigit() }.take(4)
        val prefs = context.getSharedPreferences("xb_vault_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("vault_pin", if (cleanPin.length == 4) cleanPin else "").apply()
    }

    fun verifyVaultPin(context: Context, inputPin: String): Boolean {
        val saved = getVaultPin(context)
        return saved.isEmpty() || saved == inputPin
    }

    fun totalVaultSizeBytes(context: Context): Long {
        return listItems(context).sumOf { it.sizeBytes }
    }

    fun renameItem(item: VaultMediaItem, newBaseName: String): Boolean {
        return runCatching {
            val ext = item.name.substringAfterLast('.', "")
            val sanitized = newBaseName
                .trim()
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .take(48)
                .trim('_', '.')
            if (sanitized.isBlank()) return false
            val targetName = if (ext.isNotEmpty() && !sanitized.endsWith(".$ext", ignoreCase = true)) {
                "$sanitized.$ext"
            } else {
                sanitized
            }
            val dest = File(item.file.parentFile, targetName)
            if (dest.exists()) return false
            item.file.renameTo(dest)
        }.getOrDefault(false)
    }

    fun deleteItem(item: VaultMediaItem): Boolean {
        return runCatching { item.file.delete() }.getOrDefault(false)
    }

    fun wipeVault(context: Context) {
        runCatching {
            val dir = vaultDir(context)
            dir.listFiles()?.forEach { file ->
                if (file.name != ".nomedia") file.deleteRecursively()
            }
        }
    }
}
