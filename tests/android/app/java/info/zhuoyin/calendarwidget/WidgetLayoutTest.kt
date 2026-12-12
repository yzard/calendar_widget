package info.zhuoyin.calendarwidget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetLayoutTest {
    @Test fun bothDimensionsAndRowCountSelectTheLayout() {
        fun at(w: Int, h: Int, rows: Int = 6) = LayoutSize.forBounds(w.toFloat(), h.toFloat(), rows)
        assertEquals(LayoutSize.MICRO, at(100, 98))
        assertEquals(LayoutSize.TINY, at(100, 98, 5))
        assertEquals(LayoutSize.MICRO, at(110, 106))
        assertEquals(LayoutSize.TINY, at(110, 107))
        assertEquals(LayoutSize.TINY, at(169, 320))
        assertEquals(LayoutSize.TINY, at(320, 169))
        assertEquals(LayoutSize.SMALL, at(170, 170))
        assertEquals(LayoutSize.SMALL, at(239, 320))
        assertEquals(LayoutSize.SMALL, at(320, 249))
        assertEquals(LayoutSize.MEDIUM, at(240, 250))
        assertEquals(LayoutSize.MEDIUM, at(309, 320))
        assertEquals(LayoutSize.MEDIUM, at(320, 319))
        assertEquals(LayoutSize.LARGE, at(310, 320))
    }

    @Test fun fiveAndSixWeekStacksFitTheDesignBounds() {
        val bounds = listOf(96 to 96, 100 to 98, 104 to 112, 110 to 110, 150 to 140,
            180 to 215, 272 to 234, 112 to 112, 234 to 234, 250 to 250, 303 to 292,
            344 to 352, 560 to 490, 180 to 110, 110 to 180)
        for ((width, height) in bounds) for (rows in 5..6) {
            val w = width.toFloat()
            val h = height.toFloat()
            val size = LayoutSize.forBounds(w, h, rows)
            val metrics = CellMetrics(size, w, h, rows, hideLunar = false, useXmlOverlap = false)
            val lunar = metrics.lunarSize("十五")
            assertTrue(lunar >= 4.5f)
            assertTrue(2.94f * metrics.lunarSize("闰十月") <= metrics.innerWidth + .001f)
            assertTrue("$width × $height, $rows weeks",
                1.17f * (metrics.number + lunar) - metrics.overlap <= metrics.innerHeight - .249f)
            val legacy = CellMetrics(size, w, h, rows, hideLunar = false, useXmlOverlap = true)
            assertTrue(1.17f * (legacy.number + legacy.lunarSize("十五")) - legacy.overlap <= legacy.innerHeight - .249f)
            val hidden = CellMetrics(size, w, h, rows, hideLunar = true, useXmlOverlap = false)
            assertTrue(hidden.number >= metrics.number)
            assertEquals(0f, hidden.overlap, 0f)
        }
        assertEquals(listOf(27, 32, 47, 74, 98), LayoutSize.entries.map { it.reservedHeight })
        val outer = CellMetrics(LayoutSize.SMALL, 272f, 234f, 5, hideLunar = false, useXmlOverlap = false)
        assertEquals(21.20f, outer.number, .01f)
        assertEquals(12.72f, outer.lunarSize("十五"), .01f)
    }

    @Test fun agendaNeedsEnoughSpaceAfterTheSquareMonthAndGutter() {
        for (rows in 5..6) {
            for ((width, height) in listOf(250 to 110, 236 to 112, 230 to 100, 330 to 140, 390 to 180)) {
                assertTrue("$width x $height", SplitLayout.forBounds(width.toFloat(), height.toFloat(), rows) != null)
            }
            for ((width, height) in listOf(110 to 110, 180 to 110, 240 to 140, 250 to 180, 320 to 180,
                    250 to 250, 110 to 250)) {
                assertTrue("$width x $height", SplitLayout.forBounds(width.toFloat(), height.toFloat(), rows) == null)
            }
        }
    }

    @Test fun tallLauncherCellsUseTheRoomySplitWhenTheAgendaFits() {
        for (rows in 5..6) {
            assertEquals(SplitLayout.SMALL, SplitLayout.forBounds(515.56f, 265.78f, rows))
            assertEquals(SplitLayout.SMALL, SplitLayout.forBounds(474f, 320f, rows))
            assertNull(SplitLayout.forBounds(473.99f, 320f, rows))
            assertNull(SplitLayout.forBounds(303.24f, 291.81f, rows))
            assertNull(SplitLayout.forBounds(303f, 596f, rows))
            assertNull(SplitLayout.forBounds(516f, 588f, rows))
        }
    }
}
