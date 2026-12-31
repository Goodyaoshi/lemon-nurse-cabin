package io.github.goodyaoshi.lemonnursecabin

import io.github.goodyaoshi.lemonnursecabin.data.model.ALL_FILTER
import io.github.goodyaoshi.lemonnursecabin.data.model.PracticeMode
import io.github.goodyaoshi.lemonnursecabin.data.repository.SavedPracticeSession
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PracticeModeSessionTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun wrongRetryMode_hasExpectedLabel() {
        assertEquals("错题重练", PracticeMode.WRONG_RETRY.label)
    }

    @Test
    fun legacySavedSession_stillDecodesWithNewModeEnum() {
        val raw = """
            {
              "questionIds": ["q1", "q2"],
              "currentIndex": 1,
              "subjectFilter": "全部",
              "typeFilter": "全部",
              "mode": "SEQUENTIAL"
            }
        """.trimIndent()

        val session = json.decodeFromString<SavedPracticeSession>(raw)

        assertEquals(listOf("q1", "q2"), session.questionIds)
        assertEquals(1, session.currentIndex)
        assertEquals(PracticeMode.SEQUENTIAL, session.mode)
    }

    @Test
    fun wrongRetrySession_roundTripsAndKeepsFilter() {
        val session = SavedPracticeSession(
            questionIds = listOf("q3"),
            currentIndex = 0,
            subjectFilter = "内科护理学",
            typeFilter = ALL_FILTER,
            mode = PracticeMode.WRONG_RETRY
        )

        val restored = json.decodeFromString<SavedPracticeSession>(json.encodeToString(session))

        assertEquals(session, restored)
        assertEquals(PracticeMode.WRONG_RETRY, restored.mode)
        assertEquals("内科护理学", restored.subjectFilter)
    }
}
