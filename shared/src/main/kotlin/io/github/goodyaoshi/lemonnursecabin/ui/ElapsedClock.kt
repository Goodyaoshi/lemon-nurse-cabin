package io.github.goodyaoshi.lemonnursecabin.ui

/**
 * 跨平台单调时钟（毫秒），用于模考倒计时。
 * Android 原实现为 SystemClock.elapsedRealtime()；System.nanoTime() 在双端都单调递增，
 * 且考试在切后台时会自动暂停并重置截止时间，因此不会受到休眠影响。
 */
internal fun elapsedRealtimeMillis(): Long = System.nanoTime() / 1_000_000L
