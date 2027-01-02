package io.github.goodyaoshi.lemonnursecabin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT COUNT(*) FROM questions")
    suspend fun count(): Int

    @Query("SELECT * FROM questions ORDER BY orderIndex ASC")
    fun observeAll(): Flow<List<QuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)

    @Query("DELETE FROM questions")
    suspend fun deleteAll()
}

@Dao
interface AnswerRecordDao {
    @Insert
    suspend fun insert(record: AnswerRecordEntity)

    /** 观察某个时间点之后的作答流水（按时间升序），供每日目标按本地日聚合。 */
    @Query("SELECT * FROM answer_records WHERE timestamp >= :sinceMillis ORDER BY timestamp ASC")
    fun observeSince(sinceMillis: Long): Flow<List<AnswerRecordEntity>>
}

@Dao
interface WrongQuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(wrong: WrongQuestionEntity)

    @Query("SELECT * FROM wrong_questions WHERE questionId = :questionId")
    suspend fun get(questionId: String): WrongQuestionEntity?

    @Query("SELECT COUNT(*) FROM wrong_questions")
    fun observeCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM wrong_questions ORDER BY lastWrongAt DESC")
    fun observeAllWithQuestion(): Flow<List<WrongQuestionWithQuestion>>

    @Transaction
    @Query(
        "SELECT w.* FROM wrong_questions w " +
            "INNER JOIN questions q ON w.questionId = q.id " +
            "WHERE q.subject = :subject ORDER BY w.lastWrongAt DESC"
    )
    fun observeBySubject(subject: String): Flow<List<WrongQuestionWithQuestion>>

    @Query(
        "SELECT q.subject AS subject, COUNT(*) AS count FROM wrong_questions w " +
            "INNER JOIN questions q ON w.questionId = q.id " +
            "GROUP BY q.subject"
    )
    fun observeSubjectCounts(): Flow<List<SubjectWrongCount>>

    @Query("DELETE FROM wrong_questions WHERE questionId = :questionId")
    suspend fun delete(questionId: String)

    @Transaction
    @Query("SELECT * FROM wrong_questions ORDER BY lastWrongAt DESC")
    suspend fun getAllWithQuestion(): List<WrongQuestionWithQuestion>

    @Transaction
    @Query(
        "SELECT w.* FROM wrong_questions w " +
            "INNER JOIN questions q ON w.questionId = q.id " +
            "WHERE q.subject = :subject ORDER BY w.lastWrongAt DESC"
    )
    suspend fun getBySubject(subject: String): List<WrongQuestionWithQuestion>
}

@Dao
interface StudyProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: StudyProgressEntity)

    @Query("SELECT * FROM study_progress WHERE questionId = :questionId")
    suspend fun get(questionId: String): StudyProgressEntity?

    @Query("SELECT * FROM study_progress")
    fun observeAll(): Flow<List<StudyProgressEntity>>
}
