package ru.arckontyr.profile.common

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.arckontyr.profile.R
import java.io.IOException
import androidx.core.content.edit

class ResumeDownloader(private val context: Context) {
    private val manager = context.getSystemService(DownloadManager::class.java)
    private val downloads = context.getSharedPreferences("resume_download", Context.MODE_PRIVATE)

    suspend fun downloadOrOpen(url: String): Uri? = withContext(Dispatchers.IO) {
        if (downloads.getString("url", null) == url) {
            val id = downloads.getLong("id", -1)
            if (id >= 0) {
                manager.query(DownloadManager.Query().setFilterById(id))?.use { result ->
                    if (result.moveToFirst()) {
                        when (result.getInt(result.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))) {
                            DownloadManager.STATUS_SUCCESSFUL ->
                                manager.getUriForDownloadedFile(id)?.let { return@withContext it }
                            DownloadManager.STATUS_FAILED -> {
                                downloads.edit { clear() }
                                throw IOException("Resume download failed")
                            }
                            else -> return@withContext null
                        }
                    }
                }
            }
        }

        val request = DownloadManager.Request(url.toUri())
            .setTitle(context.getString(R.string.profile_resume))
            .setMimeType("application/pdf")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        val id = manager.enqueue(request)
        downloads.edit { putString("url", url).putLong("id", id) }
        null
    }
}
