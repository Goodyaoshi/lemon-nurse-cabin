package io.github.goodyaoshi.lemonnursecabin.data.repository

import android.content.Context
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SavedPracticeSession(
    val questionIds: List<String>,
    val currentIndex: Int,
    val subjectFilter: String,
    val typeFilter: String,
    val mode: PracticeMode
)

/** 保存“继续刷题”的断点；只保存题号顺序、当前位置与筛选条件。 */
class SessionStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _session = MutableStateFlow(readSession())
    val session: StateFlow<SavedPracticeSession?> = _session.asStateFlow()

    @Synchronized
    fun save(session: SavedPracticeSession) {
        _session.value = session
        prefs.edit().putString(KEY_SESSION, json.encodeToString(session)).apply()
    }

    @Synchronized
    fun clear() {
        _session.value = null
        prefs.edit().remove(KEY_SESSION).apply()
    }

    private fun readSession(): SavedPracticeSession? {
        val raw = prefs.getString(KEY_SESSION, null) ?: return null
        return runCatching { json.decodeFromString<SavedPracticeSession>(raw) }.getOrNull()
    }

    private companion object {
        const val PREFS_NAME = "lemon_practice_session"
        const val KEY_SESSION = "saved_session"
    }
}
