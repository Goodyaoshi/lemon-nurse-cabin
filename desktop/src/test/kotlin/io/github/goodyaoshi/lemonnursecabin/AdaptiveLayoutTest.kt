package io.github.goodyaoshi.lemonnursecabin

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.WindowLayout
import io.github.goodyaoshi.lemonnursecabin.ui.adaptive.windowLayoutForWidth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class AdaptiveLayoutTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun windowLayout_followsWidthBreakpoints() {
        // 手机竖屏
        assertEquals(WindowLayout.Compact, windowLayoutForWidth(360.dp))
        assertEquals(WindowLayout.Compact, windowLayoutForWidth(599.dp))
        // 小平板 / 半宽窗口
        assertEquals(WindowLayout.Medium, windowLayoutForWidth(600.dp))
        assertEquals(WindowLayout.Medium, windowLayoutForWidth(899.dp))
        // 桌面宽屏
        assertEquals(WindowLayout.Expanded, windowLayoutForWidth(900.dp))
        assertEquals(WindowLayout.Expanded, windowLayoutForWidth(1600.dp))
    }

    @Test
    fun windowPrefs_roundTripsSizeAndRejectsTooSmallValues() {
        val dir = temp.root
        assertNull(DesktopWindowPrefs.load(dir))

        DesktopWindowPrefs.save(dir, DpSize(1280.dp, 860.dp))
        assertEquals(DpSize(1280.dp, 860.dp), DesktopWindowPrefs.load(dir))

        // 小于最小尺寸的记录视为无效，回退到默认宽屏窗口。
        java.io.File(dir, "window.properties").writeText("width=300\nheight=200\n")
        assertNull(DesktopWindowPrefs.load(dir))
    }
}
