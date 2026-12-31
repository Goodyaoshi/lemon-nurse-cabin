package io.github.goodyaoshi.lemonnursecabin.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** 题目表：由 assets/questions.json 首次启动解析写入。 */
@Entity(
    tableName = "questions",
    indices = [
        Index("subject"),
        Index("type")
    ]
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val chapter: String,
    val knowledgePoint: String,
    val type: String,
    val difficulty: String,
    val cognitiveLevel: String,
    val question: String,
    val options: List<String>,
    val answer: String,
    val explanation: String,
    val scoringPoints: List<String>,
    val source: String,
    val needsReview: Boolean,
    val orderIndex: Int
)

/** 每次作答（含主观题自评）都会追加一条记录。 */
@Entity(
    tableName = "answer_records",
    indices = [
        Index("questionId"),
        Index("timestamp")
    ]
)
data class AnswerRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val questionId: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val timestamp: Long
)

/** 错题表：以 questionId 为主键，同一道题重复答错时累计次数（错题本页面在下一阶段实现）。 */
@Entity(tableName = "wrong_questions")
data class WrongQuestionEntity(
    @PrimaryKey val questionId: String,
    val wrongCount: Int,
    val lastWrongAt: Long
)

/** 错题表与题目表的只读关联投影，不新增表、不改变表结构。 */
data class WrongQuestionWithQuestion(
    @Embedded val wrong: WrongQuestionEntity,
    @Relation(parentColumn = "questionId", entityColumn = "id")
    val question: QuestionEntity?
)

/** 错题科目分布统计结果。 */
data class SubjectWrongCount(
    val subject: String,
    val count: Int
)

/** 单题学习进度：用于首页的已刷题数、正确率和分科目进度。 */
@Entity(
    tableName = "study_progress",
    indices = [Index("subject")]
)
data class StudyProgressEntity(
    @PrimaryKey val questionId: String,
    val subject: String,
    val lastPracticedAt: Long,
    val attemptCount: Int,
    val correctCount: Int
)
