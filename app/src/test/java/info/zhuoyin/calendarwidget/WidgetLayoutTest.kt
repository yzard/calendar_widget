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
        assertEquals(LayoutSize.MICRO, at(110, 103))
        assertEquals(LayoutSize.TINY, at(110, 104))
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

    @Test fun sixRowTypographyFitsShortRowsAndThreeCharacterMonths() {
        for ((width, height) in listOf(110 to 110, 100 to 98, 96 to 96, 180 to 110, 110 to 180)) {
            val w = width.toFloat()
            val h = height.toFloat()
            val metrics = CellMetrics(LayoutSize.forBounds(w, h, 6), w, h, 6, hideLunar = false)
            val lunar = metrics.lunarSize("十五")
            assertTrue(lunar >= 4.5f)
            assertTrue(3 * metrics.lunarSize("闰十月") <= metrics.innerWidth)
            // Rounding to physical pixels can move either edge by a fraction of a dp.
            assertTrue(1.17f * (metrics.number + lunar) - .75f <= metrics.innerHeight + .1f)
        }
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
