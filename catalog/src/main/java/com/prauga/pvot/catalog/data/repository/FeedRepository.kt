// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package com.prauga.pvot.catalog.data.repository

import android.content.Context
import androidx.core.content.edit
import com.prauga.pvot.catalog.data.model.FeedEntry
import com.prauga.pvot.catalog.data.model.Story
import com.prauga.pvot.catalog.data.model.toStories
import com.prauga.pvot.catalog.utils.Constants
import com.prauga.pvot.coreui.UiState
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.xmlpull.v1.XmlPullParserException

/**
 * The blog's stories, kept while the app runs and on the device, so they show at once and offline.
 */
object FeedRepository {
    private const val PREFS_NAME = "feed_cache"
    private const val KEY_ENTRIES = "entries"
    private const val KEY_TIME = "time"
    private const val TIMEOUT_MILLIS = 10_000
    private const val FRESH_MILLIS = 10 * 60 * 1000L

    private val json = Json { ignoreUnknownKeys = true }
    private val loading = Mutex()
    private val mutableStories = MutableStateFlow<UiState<List<Story>>>(UiState.Loading)
    private lateinit var appContext: Context

    val stories: StateFlow<UiState<List<Story>>> = mutableStories.asStateFlow()

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /** Shows the saved stories, then fetches new ones unless the saved ones are recent. */
    suspend fun load() {
        val savedAt = withContext(Dispatchers.IO) { showSaved() }
        if (System.currentTimeMillis() - savedAt !in 0..FRESH_MILLIS) refresh()
    }

    /**
     * Fetches the stories again; false when that failed, which leaves any shown stories in place.
     */
    suspend fun refresh(): Boolean = loading.withLock {
        if (mutableStories.value is UiState.Error) mutableStories.value = UiState.Loading
        getFeedEntries()
            .onSuccess { entries ->
                withContext(Dispatchers.IO) { save(entries) }
                mutableStories.value = UiState.Success(entries.toStories())
            }
            .onFailure {
                if (mutableStories.value !is UiState.Success) {
                    mutableStories.value = UiState.Error(it.message.orEmpty(), it)
                }
            }
            .isSuccess
    }

    private fun showSaved(): Long {
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val entries = prefs.getString(KEY_ENTRIES, null)?.let(::decode)
        if (entries != null && mutableStories.value !is UiState.Success) {
            mutableStories.value = UiState.Success(entries.toStories())
        }
        return if (entries == null) 0L else prefs.getLong(KEY_TIME, 0L)
    }

    private fun decode(body: String): List<FeedEntry>? =
        try {
            json.decodeFromString<List<FeedEntry>>(body)
        } catch (_: SerializationException) {
            null
        }

    private fun save(entries: List<FeedEntry>) {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_ENTRIES, json.encodeToString(entries))
            putLong(KEY_TIME, System.currentTimeMillis())
        }
    }

    private suspend fun getFeedEntries(): Result<List<FeedEntry>> =
        withContext(Dispatchers.IO) {
            val connection = URL(Constants.FEED_URL).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = TIMEOUT_MILLIS
                connection.readTimeout = TIMEOUT_MILLIS
                Result.success(connection.inputStream.use(::parseFeed))
            } catch (e: IOException) {
                Result.failure(e)
            } catch (e: XmlPullParserException) {
                Result.failure(e)
            } finally {
                connection.disconnect()
            }
        }
}
