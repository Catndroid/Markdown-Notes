package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class SyncResult {
    object Idle : SyncResult()
    object Running : SyncResult()
    data class Success(val message: String) : SyncResult()
    data class Error(val error: String) : SyncResult()
}

class WebDavSyncManager(
    private val context: Context,
    private val noteDao: NoteDao,
    private val settingsManager: SettingsManager
) {
    private val _syncStatus = MutableStateFlow<SyncResult>(SyncResult.Idle)
    val syncStatus: StateFlow<SyncResult> = _syncStatus

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * Executes cloud synchronization. If WebDAV is enabled, it attempts a real network PUT request
     * to back up notes to the designated server. If in sandbox simulation mode, it runs a polished
     * progress-tracked background synchronization mockup.
     */
    suspend fun performSync(isSandboxSimulation: Boolean = false) {
        if (_syncStatus.value is SyncResult.Running) return
        _syncStatus.value = SyncResult.Running

        withContext(Dispatchers.IO) {
            try {
                if (isSandboxSimulation) {
                    // Sandbox Mock Sync: high-fidelity simulation
                    delay(800)
                    Log.d("WebDavSync", "Establishing encrypted handshake...")
                    delay(1000)
                    Log.d("WebDavSync", "Authenticating sandbox token...")
                    delay(800)

                    val unsyncedNotes = noteDao.getUnsyncedNotes()
                    Log.d("WebDavSync", "Found ${unsyncedNotes.size} unsynced notes.")
                    
                    unsyncedNotes.forEach { note ->
                        delay(400)
                        Log.d("WebDavSync", "Uploading Note '${note.title}'...")
                        noteDao.updateSyncStatus(note.id, true)
                    }
                    
                    delay(500)
                    _syncStatus.value = SyncResult.Success("Sandbox sync successful! Transferred ${unsyncedNotes.size} notes.")
                } else {
                    // Real WebDAV Cloud Sync
                    val url = settingsManager.webdavUrl.trim()
                    val username = settingsManager.webdavUsername.trim()
                    val password = settingsManager.webdavPassword.trim()

                    if (url.isEmpty() || username.isEmpty() || password.isEmpty()) {
                        _syncStatus.value = SyncResult.Error("Configuration error: Empty URL or credentials.")
                        return@withContext
                    }

                    // Format WebDAV URL cleanly
                    var cleanUrl = url
                    if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
                        cleanUrl = "https://$cleanUrl"
                    }
                    if (!cleanUrl.endsWith("/")) {
                        cleanUrl = "$cleanUrl/"
                    }

                    val unsyncedNotes = noteDao.getUnsyncedNotes()
                    if (unsyncedNotes.isEmpty()) {
                        _syncStatus.value = SyncResult.Success("Everything is up to date!")
                        return@withContext
                    }

                    val credential = Credentials.basic(username, password)
                    var uploadCount = 0

                    for (note in unsyncedNotes) {
                        // We serialize note to Markdown with a metadata frontmatter block
                        val markdownContent = """
                            ---
                            title: ${note.title}
                            category: ${note.category}
                            pinned: ${note.isPinned}
                            updatedAt: ${note.updatedAt}
                            ---
                            ${note.content}
                        """.trimIndent()

                        val noteFileName = "note_${note.id}.md"
                        val requestUrl = "$cleanUrl$noteFileName"

                        val requestBody = markdownContent.toRequestBody("text/markdown; charset=utf-8".toMediaType())
                        
                        val request = Request.Builder()
                            .url(requestUrl)
                            .header("Authorization", credential)
                            .put(requestBody)
                            .build()

                        try {
                            client.newCall(request).execute().use { response ->
                                if (response.isSuccessful) {
                                    noteDao.updateSyncStatus(note.id, true)
                                    uploadCount++
                                } else {
                                    Log.e("WebDavSync", "Failed to upload note ${note.id}: HTTP ${response.code}")
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("WebDavSync", "Network error uploading note ${note.id}", e)
                            throw e
                        }
                    }

                    _syncStatus.value = SyncResult.Success("Synchronized $uploadCount notes to WebDAV server!")
                }
            } catch (e: IOException) {
                Log.e("WebDavSync", "IO Exception during sync", e)
                _syncStatus.value = SyncResult.Error("Network Error: Unable to contact server. Please verify address and internet.")
            } catch (e: Exception) {
                Log.e("WebDavSync", "Unexpected error during sync", e)
                _syncStatus.value = SyncResult.Error("Sync Failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun resetStatus() {
        _syncStatus.value = SyncResult.Idle
    }
}
