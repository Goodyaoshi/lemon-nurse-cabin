package io.github.goodyaoshi.lemonnursecabin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        QuestionEntity::class,
        AnswerRecordEntity::class,
        WrongQuestionEntity::class,
        StudyProgressEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class CabinDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun answerRecordDao(): AnswerRecordDao
    abstract fun wrongQuestionDao(): WrongQuestionDao
    abstract fun studyProgressDao(): StudyProgressDao

    companion object {
        private const val DATABASE_NAME = "lemon_nurse_cabin.db"

        @Volatile
        private var instance: CabinDatabase? = null

        fun getInstance(context: Context): CabinDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CabinDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
