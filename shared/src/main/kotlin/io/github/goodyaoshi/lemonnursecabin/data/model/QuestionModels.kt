package io.github.goodyaoshi.lemonnursecabin.data.model

import io.github.goodyaoshi.lemonnursecabin.data.local.QuestionEntity

/** 题库约定的三个科目，顺序即页面展示顺序。 */
enum class Subject(val label: String) {
    INTERNAL("内科护理学"),
    SURGERY("外科护理学"),
    FUNDAMENTALS("护理学基础")
}

/** 题型编码与 JSON 中的 type 字段一一对应。 */
enum class QuestionType(val code: String, val label: String, val shortLabel: String) {
    SINGLE("single", "单选题", "单选"),
    MULTIPLE("multiple", "多选题", "多选"),
    JUDGE("judge", "判断题", "判断"),
    SHORT("short", "简答题", "简答"),
    CASE("case", "案例分析题", "案例");

    companion object {
        fun fromCode(code: String): QuestionType? = entries.firstOrNull { it.code == code }
    }
}

/** 刷题模式；WRONG_RETRY 由错题本发起，不出现在常规刷题页的选项中。 */
enum class PracticeMode(val label: String) {
    SEQUENTIAL("顺序练习"),
    RANDOM("随机练习"),
    WRONG_RETRY("错题重练")
}

const val ALL_FILTER = "全部"
const val OPTION_JUDGE_TRUE = "正确"
const val OPTION_JUDGE_FALSE = "错误"

fun QuestionEntity.questionType(): QuestionType? = QuestionType.fromCode(type)

fun QuestionEntity.typeLabel(): String = questionType()?.label ?: type
