package com.xbrowser.turbo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.compose.runtime.mutableStateListOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

enum class QueueTaskStatus(val label: String) {
    QUEUED("Đang chờ"),
    RUNNING("Đang tải"),
    PAUSED("Tạm dừng"),
    COMPLETED("Hoàn tất"),
    FAILED("Lỗi")
}

data class DownloadQueueTask(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val fileName: String,
    val saveToVault: Boolean,
    val threads: Int,
    val referer: String,
    val userAgent: String,
    val cookie: String?,
    val partPath: String = "",
    val status: QueueTaskStatus = QueueTaskStatus.QUEUED,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val errorMessage: String = ""
) {
    val progressPercent: Int
        get() = if (totalBytes > 0L) ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100) else 0
}

/**
 * Quản lý Hàng đợi tải ngầm có Tạm dừng / Tiếp tục (HTTP Range Resume) và giữ kết nối qua Foreground Service.
 */
object DownloadQueueManager {
    val tasks = mutableStateListOf<DownloadQueueTask>()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = mutableMapOf<String, Job>()
    var onTaskCompletedCallback: ((DownloadQueueTask, String) -> Unit)? = null

    fun enqueue(
        context: Context,
        url: String,
        titleHint: String,
        saveToVault: Boolean,
        threads: Int,
        referer: String,
        userAgent: String,
        cookie: String?
    ): DownloadQueueTask {
        val cleanName = buildQuickName(url, titleHint)
        val partDir = File(context.cacheDir, "xb_queue_parts").apply { mkdirs() }
        val partFile = File(partDir, "${System.currentTimeMillis()}_$cleanName.part")
        val task = DownloadQueueTask(
            url = url,
            fileName = cleanName,
            saveToVault = saveToVault,
            threads = threads,
            referer = referer,
            userAgent = userAgent,
            cookie = cookie,
            partPath = partFile.absolutePath,
            status = QueueTaskStatus.QUEUED
        )
        tasks.add(0, task)
        startNextIfIdle(context.applicationContext)
        return task
    }

    fun pauseTask(context: Context, taskId: String) {
        activeJobs.remove(taskId)?.cancel()
        updateTask(taskId) { it.copy(status = QueueTaskStatus.PAUSED, speedBytesPerSec = 0L) }
        syncForegroundService(context.applicationContext)
    }

    fun resumeTask(context: Context, taskId: String) {
        updateTask(taskId) { it.copy(status = QueueTaskStatus.QUEUED, errorMessage = "") }
        startNextIfIdle(context.applicationContext)
    }

    fun cancelAndRemove(context: Context, taskId: String) {
        activeJobs.remove(taskId)?.cancel()
        val idx = tasks.indexOfFirst { it.id == taskId }
        if (idx >= 0) {
            val part = tasks[idx].partPath
            if (part.isNotBlank()) runCatching { File(part).delete() }
            tasks.removeAt(idx)
        }
        syncForegroundService(context.applicationContext)
        startNextIfIdle(context.applicationContext)
    }

    private fun updateTask(taskId: String, transform: (DownloadQueueTask) -> DownloadQueueTask) {
        val idx = tasks.indexOfFirst { it.id == taskId }
        if (idx >= 0) {
            tasks[idx] = transform(tasks[idx])
        }
    }

    private fun startNextIfIdle(appContext: Context) {
        if (activeJobs.size >= 2) return
        val next = tasks.firstOrNull { it.status == QueueTaskStatus.QUEUED } ?: run {
            syncForegroundService(appContext)
            return
        }
        startTaskWorker(appContext, next.id)
    }

    private fun startTaskWorker(appContext: Context, taskId: String) {
        val snapshot = tasks.firstOrNull { it.id == taskId } ?: return
        updateTask(taskId) { it.copy(status = QueueTaskStatus.RUNNING, errorMessage = "") }
        syncForegroundService(appContext)

        val job = serviceScope.launch {
            try {
                val partFile = File(snapshot.partPath)
                partFile.parentFile?.mkdirs()
                val existingBytes = if (partFile.exists()) partFile.length() else 0L

                val isHls = snapshot.url.contains(".m3u8", ignoreCase = true)
                if (isHls || (existingBytes == 0L && snapshot.threads >= 32)) {
                    val result = PrivateVaultManager.downloadHyperThreaded(
                        context = appContext,
                        url = snapshot.url,
                        fileNameHint = snapshot.fileName,
                        referer = snapshot.referer,
                        userAgent = snapshot.userAgent,
                        cookie = snapshot.cookie,
                        threadCount = snapshot.threads,
                        saveToVault = snapshot.saveToVault
                    ) { st ->
                        updateTask(taskId) {
                            it.copy(
                                fileName = st.fileName.ifBlank { it.fileName },
                                downloadedBytes = st.downloadedBytes,
                                totalBytes = st.totalBytes,
                                speedBytesPerSec = st.speedBytesPerSec
                            )
                        }
                        BackgroundDownloadService.updateProgress(
                            appContext,
                            st.fileName.ifBlank { snapshot.fileName },
                            st.progressPercent
                        )
                    }
                    if (snapshot.saveToVault && result.vaultFile != null && VaultCryptoEngine.isVaultEncryptionEnabled(appContext)) {
                        VaultCryptoEngine.encryptFileInPlace(appContext, result.vaultFile)
                    }
                    withContext(Dispatchers.Main) {
                        updateTask(taskId) {
                            it.copy(
                                fileName = result.fileName,
                                downloadedBytes = result.sizeBytes,
                                totalBytes = result.sizeBytes,
                                speedBytesPerSec = 0L,
                                status = QueueTaskStatus.COMPLETED
                            )
                        }
                        onTaskCompletedCallback?.invoke(
                            tasks.firstOrNull { it.id == taskId } ?: snapshot,
                            result.displayLocation
                        )
                    }
                } else {
                    // HTTP Range Resumable Streaming Download (tiếp nối chính xác byte đã tải!)
                    val finalFile = runResumableStream(appContext, snapshot, partFile, existingBytes)
                    val savedLocation = if (snapshot.saveToVault) {
                        val vaultDir = File(appContext.filesDir, "private_vault").apply { mkdirs() }
                        val dest = File(vaultDir, finalFile.name.removeSuffix(".part"))
                        finalFile.copyTo(dest, overwrite = true)
                        finalFile.delete()
                        if (VaultCryptoEngine.isVaultEncryptionEnabled(appContext)) {
                            VaultCryptoEngine.encryptFileInPlace(appContext, dest)
                        }
                        "Kho Ẩn (.nomedia)"
                    } else {
                        val exported = PrivateVaultManager.exportToDownloads(
                            appContext,
                            VaultMediaItem(
                                file = finalFile,
                                name = snapshot.fileName,
                                kind = PrivateVaultManager.classifyFile(snapshot.fileName),
                                sizeBytes = finalFile.length(),
                                modifiedMs = System.currentTimeMillis()
                            )
                        )
                        finalFile.delete()
                        if (exported) "Download/XBrowserTurbo" else "Đã lưu"
                    }
                    withContext(Dispatchers.Main) {
                        val curSize = tasks.firstOrNull { it.id == taskId }?.downloadedBytes ?: 0L
                        updateTask(taskId) {
                            it.copy(
                                totalBytes = maxOf(it.totalBytes, curSize),
                                speedBytesPerSec = 0L,
                                status = QueueTaskStatus.COMPLETED
                            )
                        }
                        onTaskCompletedCallback?.invoke(
                            tasks.firstOrNull { it.id == taskId } ?: snapshot,
                            savedLocation
                        )
                    }
                }
            } catch (_: CancellationException) {
                // Tạm dừng hoặc hủy chủ động
            } catch (err: Exception) {
                withContext(Dispatchers.Main) {
                    updateTask(taskId) {
                        it.copy(
                            status = QueueTaskStatus.FAILED,
                            speedBytesPerSec = 0L,
                            errorMessage = err.message ?: "Mất kết nối — bấm Tiếp tục để nối lại"
                        )
                    }
                }
            } finally {
                withContext(Dispatchers.Main) {
                    activeJobs.remove(taskId)
                    startNextIfIdle(appContext)
                }
            }
        }
        activeJobs[taskId] = job
    }

    private suspend fun runResumableStream(
        appContext: Context,
        task: DownloadQueueTask,
        partFile: File,
        resumeFrom: Long
    ): File = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(task.url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 45_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", task.userAgent)
                if (task.referer.isNotBlank()) setRequestProperty("Referer", task.referer)
                if (!task.cookie.isNullOrBlank()) setRequestProperty("Cookie", task.cookie)
                if (resumeFrom > 0L) setRequestProperty("Range", "bytes=$resumeFrom-")
            }
            val code = conn.responseCode
            val append = (code == 206 && resumeFrom > 0L)
            if (code !in 200..299) error("HTTP $code")

            val contentLen = conn.contentLengthLong.coerceAtLeast(0L)
            val totalExpected = if (append) resumeFrom + contentLen else contentLen
            var downloaded = if (append) resumeFrom else 0L
            var lastTickMs = System.currentTimeMillis()
            var lastTickBytes = downloaded

            FileOutputStream(partFile, append).use { out ->
                conn.inputStream.use { inp ->
                    val buf = ByteArray(64 * 1024)
                    while (isActive) {
                        val r = inp.read(buf)
                        if (r <= 0) break
                        out.write(buf, 0, r)
                        downloaded += r
                        val now = System.currentTimeMillis()
                        if (now - lastTickMs >= 250L) {
                            val speed = ((downloaded - lastTickBytes) * 1000L) / (now - lastTickMs).coerceAtLeast(1L)
                            lastTickMs = now
                            lastTickBytes = downloaded
                            val dlSnap = downloaded
                            withContext(Dispatchers.Main) {
                                updateTask(task.id) {
                                    it.copy(
                                        downloadedBytes = dlSnap,
                                        totalBytes = totalExpected,
                                        speedBytesPerSec = speed
                                    )
                                }
                            }
                            val pct = if (totalExpected > 0L) ((dlSnap * 100L) / totalExpected).toInt().coerceIn(0, 100) else 0
                            BackgroundDownloadService.updateProgress(appContext, task.fileName, pct)
                        }
                    }
                }
                out.flush()
            }
            partFile
        } finally {
            conn?.disconnect()
        }
    }

    private fun syncForegroundService(appContext: Context) {
        val running = tasks.firstOrNull { it.status == QueueTaskStatus.RUNNING }
        if (running != null) {
            BackgroundDownloadService.start(appContext, running.fileName, running.progressPercent)
        } else {
            BackgroundDownloadService.stop(appContext)
        }
    }

    private fun buildQuickName(url: String, hint: String): String {
        val cleanHint = hint.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(36).trim('_')
        val pathSeg = runCatching { URL(url).path.substringAfterLast('/') }.getOrDefault("")
        val ext = pathSeg.substringAfterLast('.', "").takeIf { pathSeg.contains('.') && it.length in 2..5 } ?: "bin"
        val base = cleanHint.ifBlank { pathSeg.substringBeforeLast('.').ifBlank { "XBrowser_DL" } }
        return if (base.contains('.')) base else "$base.$ext"
    }
}

class BackgroundDownloadService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val title = intent?.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Đang tải tệp nền..." }
        val pct = intent?.getIntExtra(EXTRA_PROGRESS, 0) ?: 0
        ensureChannel()
        val notif = buildNotification(title, pct)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(NOTIF_ID, notif)
            }
        }
        return START_NOT_STICKY
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Tải xuống nền XBrowser",
                    NotificationManager.IMPORTANCE_LOW
                )
                nm.createNotificationChannel(ch)
            }
        }
    }

    private fun buildNotification(title: String, percent: Int): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("XBrowser Turbo • Đang tải ($percent%)")
            .setContentText(title)
            .setOngoing(true)
            .setProgress(100, percent.coerceIn(0, 100), percent <= 0)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "xb_bg_download_ch"
        private const val NOTIF_ID = 5042
        private const val ACTION_STOP = "com.xbrowser.turbo.STOP_BG_DL"
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_PROGRESS = "extra_progress"

        fun start(context: Context, title: String, percent: Int) {
            runCatching {
                val intent = Intent(context, BackgroundDownloadService::class.java).apply {
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_PROGRESS, percent)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun updateProgress(context: Context, title: String, percent: Int) {
            runCatching {
                val nm = context.getSystemService(NotificationManager::class.java) ?: return
                val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Notification.Builder(context, CHANNEL_ID)
                } else {
                    @Suppress("DEPRECATION")
                    Notification.Builder(context)
                }
                val n = builder
                    .setSmallIcon(android.R.drawable.stat_sys_download)
                    .setContentTitle("XBrowser Turbo • Đang tải ($percent%)")
                    .setContentText(title)
                    .setOngoing(true)
                    .setProgress(100, percent.coerceIn(0, 100), percent <= 0)
                    .build()
                nm.notify(NOTIF_ID, n)
            }
        }

        fun stop(context: Context) {
            runCatching {
                context.startService(Intent(context, BackgroundDownloadService::class.java).apply {
                    action = ACTION_STOP
                })
            }
        }
    }
}
