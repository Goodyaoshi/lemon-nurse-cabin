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

/** 未完成模拟考试的断点：保存卷面、答案、当前题号与暂停时的剩余秒数。 */
@Serializable
data class SavedExamSession(
    val questionIds: List<String>,
    val points: List<Int>,
    val answers: Map<String, String>,
    val currentIndex: Int,
    val remainingSeconds: Long,
    val startedAtMillis: Long
) {
    val totalCount: Int get() = questionIds.size
    val answeredCount: Int get() = answers.count { (id, answer) ->
        id in questionIds && answer.isNotBlank()
    }
}

/** 保存“继续刷题”与“未完成考试”的断点；两者互不影响，各自独立清理。 */
class SessionStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _session = MutableStateFlow(readSession())
    val session: StateFlow<SavedPracticeSession?> = _session.asStateFlow()

    private val _examSession = MutableStateFlow(readExamSession())
    val examSession: StateFlow<SavedExamSession?> = _examSession.asStateFlow()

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

    @Synchronized
    fun saveExam(session: SavedExamSession) {
        _examSession.value = session
        prefs.edit().putString(KEY_EXAM_SESSION, json.encodeToString(session)).apply()
    }

    @Synchronized
    fun clearExam() {
        _examSession.value = null
        prefs.edit().remove(KEY_EXAM_SESSION).apply()
    }

    private fun readSession(): SavedPracticeSession? {
        val raw = prefs.getString(KEY_SESSION, null) ?: return null
        return runCatching { json.decodeFromString<SavedPracticeSession>(raw) }.getOrNull()
    }

    private fun readExamSession(): SavedExamSession? {
        val raw = prefs.getString(KEY_EXAM_SESSION, null) ?: return null
        return runCatching { json.decodeFromString<SavedExamSession>(raw) }.getOrNull()
    }

    private companion object {
        const val PREFS_NAME = "lemon_practice_session"
        const val KEY_SESSION = "saved_session"
        const val KEY_EXAM_SESSION = "saved_exam_session"
    }
}
