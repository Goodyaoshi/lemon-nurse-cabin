package io.github.goodyaoshi.lemonnursecabin.ui.navigation

object Routes {
    const val HOME = "home"
    const val PRACTICE = "practice"
    const val WRONG_BOOK = "wrong_book"
    const val EXAM = "exam"
    const val EXAM_SESSION = "exam_session"
    const val EXAM_RESULT = "exam_result"
    const val PRACTICE_SESSION = "practice_session"

    /** 只有这四个一级页面显示底部导航。 */
    val topLevelRoutes: Set<String> = setOf(HOME, PRACTICE, WRONG_BOOK, EXAM)
}
