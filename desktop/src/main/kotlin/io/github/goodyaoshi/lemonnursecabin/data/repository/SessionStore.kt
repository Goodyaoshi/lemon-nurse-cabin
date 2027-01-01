package io.github.goodyaoshi.lemonnursecabin.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * 桌面端断点存储：与 Android 的 SharedPreferences 版 SessionStore 保持相同 API，
 * 改为读写用户数据目录下的 sessions.json。
 */
class SessionStore(private val dataDir: File) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = File(dataDir, "sessions.json")
    private val persistLock = Any()

    private val _session = MutableStateFlow(read().practice)
    val session: StateFlow<SavedPracticeSession?> = _session.asStateFlow()

    private val _examSession = MutableStateFlow(read().exam)
    val examSession: StateFlow<SavedExamSession?> = _examSession.asStateFlow()

    @Synchronized
    fun save(session: SavedPracticeSession) {
        _session.value = session
        persist()
    }

    @Synchronized
    fun clear() {
        _session.value = null
        persist()
    }

    @Synchronized
    fun saveExam(session: SavedExamSession) {
        _examSession.value = session
        persist()
    }

    @Synchronized
    fun clearExam() {
        _examSession.value = null
        persist()
    }

    private fun read(): SessionsPayload {
        if (!file.exists()) return SessionsPayload()
        return runCatching {
            json.decodeFromString<SessionsPayload>(file.readText(Charsets.UTF_8))
        }.getOrDefault(SessionsPayload())
    }

    private fun persist() {
        synchronized(persistLock) {
            runCatching {
                dataDir.mkdirs()
                val payload = SessionsPayload(practice = _session.value, exam = _examSession.value)
                AtomicFile.write(file, json.encodeToString(payload))
            }
        }
    }

    @Serializable
    private data class SessionsPayload(
        val practice: SavedPracticeSession? = null,
        val exam: SavedExamSession? = null
    )
}

/** 先写临时文件再原子替换，避免应用意外退出时留下半截 JSON。 */
internal object AtomicFile {
    fun write(target: File, content: String) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeText(content, Charsets.UTF_8)
        try {
            Files.move(
                tmp.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: Exception) {
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
