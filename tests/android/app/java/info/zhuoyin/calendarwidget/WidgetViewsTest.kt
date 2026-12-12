package info.zhuoyin.calendarwidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RemoteViews
import android.widget.TextView
import info.zhuoyin.calendarwidget.core.AgendaItem
import info.zhuoyin.calendarwidget.core.AgendaTime
import info.zhuoyin.calendarwidget.core.CalendarEvent
import info.zhuoyin.calendarwidget.core.ColorRole
import info.zhuoyin.calendarwidget.core.Coordinates
import info.zhuoyin.calendarwidget.core.DayCell
import info.zhuoyin.calendarwidget.core.LunarTable
import info.zhuoyin.calendarwidget.core.MonthGrid
import info.zhuoyin.calendarwidget.core.WidgetLanguage
import info.zhuoyin.calendarwidget.core.WeekStart
import java.text.DateFormat
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WidgetViewsTest {
    private val january = LocalDate.of(2027, 1, 16)

    private fun reported(size: SizeF) = Bundle().apply {
        putParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES, arrayListOf(size))
    }

    private fun assertVisibleLabels(date: LocalDate, options: Bundle, rows: Int, expectedLayout: Int) {
        val context: Context = RuntimeEnvironment.getApplication()
        val remote = WidgetViews(context, 1, date, ZoneId.of("UTC"), WidgetLanguage.EN, WidgetOptions(WeekStart.SUNDAY, false, false), null,
            lazy { DeviceAgenda.PermissionNeeded }).forOptions(options)
        val widget = remote.apply(context, FrameLayout(context))
        val monthLabel = widget.findViewById<TextView>(R.id.month_label)
        val reference = android.view.LayoutInflater.from(context).inflate(expectedLayout, FrameLayout(context), false)
        assertEquals((reference.findViewById<View>(R.id.month_label).parent as View).layoutParams.height,
            (monthLabel.parent as View).layoutParams.height)
        val grid = MonthGrid.create(date, WeekStart.SUNDAY, WidgetLanguage.EN, LunarTable)
        assertEquals(rows, grid.weeks.size)
        val ids = listOf(R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5)
        for ((index, week) in grid.weeks.withIndex()) {
            val row = widget.findViewById<LinearLayout>(ids[index])
            assertEquals(View.VISIBLE, row.visibility)
            assertEquals(7, row.childCount)
            for ((column, day) in week.withIndex()) {
                val label = row.getChildAt(column).findViewById<TextView>(R.id.cell_lunar)
                val ancestors = generateSequence<View>(label) { it.parent as? View }
                assertTrue(ancestors.all { it.visibility == View.VISIBLE })
                assertEquals(day.lunar.label, label.text.toString())
                assertTrue(label.textSize > 0f)
                val color = context.getColor(when (day.role) {
                    ColorRole.TODAY, ColorRole.WEEKDAY -> R.color.cw_text
                    ColorRole.ADJACENT -> R.color.cw_dim
                    ColorRole.WEEKEND -> R.color.cw_weekend
                })
                assertEquals(color, label.currentTextColor)
                assertEquals(color, row.getChildAt(column).findViewById<TextView>(R.id.cell_num).currentTextColor)
            }
        }
    }

    @Test fun compactSixRowMonthKeepsAll42LunarLabels() {
        for (size in listOf(SizeF(110f, 110f), SizeF(96f, 96f), SizeF(100f, 98f),
                SizeF(180f, 110f), SizeF(110f, 180f))) {
            val layout = if (size.height < 100) R.layout.widget_micro else R.layout.widget_tiny
            assertVisibleLabels(january, reported(size), 6, layout)
        }
    }

    @Test fun narrowFiveRowMonthKeepsAll35LunarLabels() {
        assertVisibleLabels(LocalDate.of(2026, 12, 5), reported(SizeF(104f, 112f)), 5, R.layout.widget_tiny)
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-420dpi")
    fun chinesePreferenceLocalizesAgendaAndHeadersOnAnEnglishSystem() {
        val context: Context = RuntimeEnvironment.getApplication()
        MonthWidget.preferences(context).edit().putString("widgetLanguage", "zh").apply()
        val language = context.widgetLanguage()
        fun render(agenda: DeviceAgenda): View {
            val views = WidgetViews(context.localized(language), 1, LocalDate.of(2026, 12, 5), ZoneId.of("UTC"),
                language, WidgetOptions(WeekStart.SUNDAY, false, false), null, lazy { agenda })
            return views.forOptions(reported(SizeF(250f, 110f))).apply(context, FrameLayout(context))
        }
        fun View.label(id: Int) = findViewById<TextView>(id).text.toString()

        val denied = render(DeviceAgenda.PermissionNeeded)
        assertEquals("查看今日日程", denied.label(R.id.agenda_primary))
        assertEquals("未开启日历权限", denied.label(R.id.agenda_secondary))
        assertEquals("允许访问", denied.label(R.id.agenda_chip))
        assertEquals("十二月", denied.label(R.id.month_label))
        val headerIds = listOf(R.id.wd0, R.id.wd1, R.id.wd2, R.id.wd3, R.id.wd4, R.id.wd5, R.id.wd6)
        assertEquals("日一二三四五六".map { it.toString() }, headerIds.map { denied.label(it) })

        val items = List(8) {
            AgendaItem(CalendarEvent(it.toLong(), "", 0, 1, true, null), AgendaTime.ALL_DAY)
        }
        val events = render(DeviceAgenda.Events(items))
        assertEquals("全天", events.label(R.id.event_time))
        assertEquals("（无标题）", events.label(R.id.event_title))
        assertEquals("还有 2 项", events.label(R.id.agenda_more))
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-420dpi")
    fun splitKeepsTheCompactCalendarAndOnlyAddsCompleteRows() {
        val context: Context = RuntimeEnvironment.getApplication()
        val date = LocalDate.of(2026, 12, 5)
        val items = List(8) {
            AgendaItem(CalendarEvent(it.toLong(), "Event $it", 0, 1, true, null), AgendaTime.ALL_DAY)
        }
        val views = WidgetViews(context, 1, date, ZoneId.of("UTC"), WidgetLanguage.EN, WidgetOptions(WeekStart.SUNDAY, false, false), null,
            lazy { DeviceAgenda.Events(items) })
        val bounds = reported(SizeF(250f, 110f))
        assertVisibleLabels(date, bounds, 5, R.layout.widget_tiny)
        val split = views.forOptions(bounds).apply(context, FrameLayout(context))
        val square = views.forOptions(reported(SizeF(110f, 110f))).apply(context, FrameLayout(context))
        for (id in listOf(R.id.month_label, R.id.cell_num, R.id.cell_lunar)) {
            assertEquals(square.findViewById<TextView>(id).textSize, split.findViewById<TextView>(id).textSize, 0f)
        }
        for (id in listOf(R.id.agenda_header, R.id.agenda_date, R.id.agenda_lunar)) {
            assertEquals(View.GONE, split.findViewById<View>(id).visibility)
        }
        assertEquals(6, split.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
        assertEquals("+2 more", split.findViewById<TextView>(R.id.agenda_more).text.toString())
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "mdpi")
    fun hidingTheAgendaHeaderFitsTwoMoreEventsOrRemovesOverflow() {
        val context = RuntimeEnvironment.getApplication().localized(WidgetLanguage.ZH)
        val day = LocalDate.of(2026, 12, 5)
        val header = DayCell(day, LunarTable.convert(day), ColorRole.TODAY)
        val binder = AgendaViews(context, DateFormat.getTimeInstance())
        val items = List(8) {
            AgendaItem(CalendarEvent(it.toLong(), "Event $it", 0, 1, true, null), AgendaTime.ALL_DAY)
        }
        fun render(headerDay: DayCell?, count: Int): View {
            val view = RemoteViews(context.packageName, R.layout.widget_agenda)
            binder.bind(view, SplitLayout.TINY, headerDay, 131f, 110f, CellMetrics(LayoutSize.TINY, 110f, 110f, 5, hideLunar = false, useXmlOverlap = false),
                DeviceAgenda.Events(items.take(count)), WidgetLanguage.ZH, hideLunar = false)
            return view.apply(context, FrameLayout(context))
        }
        val withHeader = render(header, 8)
        for (id in listOf(R.id.agenda_header, R.id.agenda_date, R.id.agenda_lunar)) {
            assertEquals(View.VISIBLE, withHeader.findViewById<View>(id).visibility)
        }
        assertEquals("周六 5日", withHeader.findViewById<TextView>(R.id.agenda_date).text.toString())
        assertEquals("十月廿七", withHeader.findViewById<TextView>(R.id.agenda_lunar).text.toString())
        assertEquals(4, withHeader.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
        assertEquals("还有 4 项", withHeader.findViewById<TextView>(R.id.agenda_more).text.toString())

        val withoutHeader = render(null, 8)
        assertEquals(6, withoutHeader.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
        assertEquals("还有 2 项", withoutHeader.findViewById<TextView>(R.id.agenda_more).text.toString())
        val exactFit = render(null, 6)
        assertEquals(6, exactFit.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
        assertEquals(View.GONE, exactFit.findViewById<View>(R.id.agenda_more).visibility)
    }

    @Test fun splitCentersEmptyStatesAndOnlyOffersAccessWhenPermissionIsMissing() {
        val context: Context = RuntimeEnvironment.getApplication()
        val states = listOf(DeviceAgenda.Events(emptyList()) to R.string.agenda_empty,
            DeviceAgenda.NoCalendars to R.string.agenda_no_calendars,
            DeviceAgenda.PermissionNeeded to R.string.agenda_permission)
        for ((state, label) in states) {
            val views = WidgetViews(context, 1, january, ZoneId.of("UTC"), WidgetLanguage.EN,
                WidgetOptions(WeekStart.SUNDAY, false, false), null, lazy { state })
            val widget = views.forOptions(reported(SizeF(250f, 110f))).apply(context, FrameLayout(context))
            val empty = widget.findViewById<LinearLayout>(R.id.agenda_empty)
            assertEquals(View.VISIBLE, empty.visibility)
            assertEquals(android.view.Gravity.CENTER, empty.gravity)
            assertEquals(0, empty.paddingTop)
            assertEquals(0, empty.paddingBottom)
            assertEquals(context.getString(label), empty.findViewById<TextView>(R.id.agenda_primary).text.toString())
            assertEquals(if (state == DeviceAgenda.PermissionNeeded) View.VISIBLE else View.GONE,
                empty.findViewById<View>(R.id.agenda_chip).visibility)
            assertEquals(0, widget.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
            assertEquals(View.GONE, widget.findViewById<View>(R.id.agenda_more).visibility)
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-360dpi")
    fun innerPortraitSplitMatchesDayTypeAndReservesRoomForOverflow() {
        val context: Context = RuntimeEnvironment.getApplication()
        val bounds = reported(SizeF(515.56f, 265.78f))
        assertVisibleLabels(january, bounds, 6, R.layout.widget_small)
        val items = List(8) {
            AgendaItem(CalendarEvent(it.toLong(), "Event $it", 0, 1, true, null), AgendaTime.ALL_DAY)
        }
        val widget = WidgetViews(context, 1, january, ZoneId.of("UTC"), WidgetLanguage.EN, WidgetOptions(WeekStart.SUNDAY, false, false), null,
            lazy { DeviceAgenda.Events(items) }).forOptions(bounds).apply(context, FrameLayout(context))
        val density = context.resources.displayMetrics.density
        val month = widget.findViewById<LinearLayout>(R.id.month_pane)
        assertEquals(265.78f - 2 * 7f, month.layoutParams.width / density, 1f / density)
        assertEquals(widget.findViewById<TextView>(R.id.cell_num).textSize,
            widget.findViewById<TextView>(R.id.event_title).textSize, 0f)
        assertEquals(6, widget.findViewById<LinearLayout>(R.id.agenda_rows).childCount)
        assertEquals("+2 more", widget.findViewById<TextView>(R.id.agenda_more).text.toString())
    }

    private fun measuredWidget(width: Int, height: Int, date: LocalDate, agenda: DeviceAgenda, hideLunar: Boolean): View {
        val context = RuntimeEnvironment.getApplication().localized(WidgetLanguage.EN)
        val remote = WidgetViews(context, 1, date, ZoneId.of("UTC"), WidgetLanguage.EN,
            WidgetOptions(WeekStart.SUNDAY, false, hideLunar), null, lazy { agenda })
        val widget = remote.forOptions(reported(SizeF(width.toFloat(), height.toFloat()))).apply(context, FrameLayout(context))
        val density = context.resources.displayMetrics.density
        fun exact(dp: Int) = View.MeasureSpec.makeMeasureSpec((dp * density).roundToInt(), View.MeasureSpec.EXACTLY)
        widget.measure(exact(width), exact(height))
        widget.layout(0, 0, widget.measuredWidth, widget.measuredHeight)
        return widget
    }

    private fun assertComplete(label: TextView) {
        val layout = label.layout
        val last = layout.lineCount - 1
        assertEquals(label.text.toString(), label.text.length, layout.getLineVisibleEnd(last))
        assertEquals(0, layout.getEllipsisCount(last))
        for (line in 0..last) {
            assertTrue("${label.text} exceeds ${label.width}px", layout.getLineWidth(line) <= label.width)
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-420dpi")
    fun leapMonthAndFullNumbersFitNarrowCells() {
        for ((width, height) in listOf(96 to 96, 104 to 112, 180 to 215, 250 to 250)) {
            val month = measuredWidget(width, height, LocalDate.of(2028, 6, 24), DeviceAgenda.NoCalendars, false)
            for (id in listOf(R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5)) {
                val week = month.findViewById<LinearLayout>(id)
                for (i in 0 until week.childCount) {
                    val cell = week.getChildAt(i)
                    assertComplete(cell.findViewById(R.id.cell_num))
                    assertComplete(cell.findViewById(R.id.cell_lunar))
                }
            }
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-420dpi")
    fun wrappedTitlesAndFooterFitTogetherInANarrowAgenda() {
        val items = List(12) {
            AgendaItem(CalendarEvent(it.toLong(), "Meet Alex at the north entrance of the museum", 0, 1, false, null),
                AgendaTime.ENDS_TODAY)
        }
        val widget = measuredWidget(250, 110, LocalDate.of(2026, 12, 5), DeviceAgenda.Events(items), false)
        val rows = widget.findViewById<LinearLayout>(R.id.agenda_rows)
        assertTrue(rows.childCount in 1..5)
        for (i in 0 until rows.childCount) {
            val row = rows.getChildAt(i)
            val title = row.findViewById<TextView>(R.id.event_title)
            assertTrue(title.lineCount > 1)
            assertComplete(title)
            assertComplete(row.findViewById(R.id.event_time))
        }
        val footer = widget.findViewById<TextView>(R.id.agenda_more)
        assertEquals("+${items.size - rows.childCount} more", footer.text.toString())
        assertComplete(footer)
        assertTrue(footer.bottom <= widget.findViewById<View>(R.id.agenda_pane).height)
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-420dpi")
    fun permissionTextFitsBesideTheLargestHiddenLunarNumbers() {
        val widget = measuredWidget(474, 320, january, DeviceAgenda.PermissionNeeded, true)
        assertEquals(View.VISIBLE, widget.findViewById<View>(R.id.agenda_chip_below).visibility)
        for (id in listOf(R.id.agenda_primary, R.id.agenda_secondary, R.id.agenda_chip_below)) {
            val label = widget.findViewById<TextView>(id)
            assertComplete(label)
            assertTrue(label.layout.height <= label.height)
        }
    }

    @Test @Config(sdk = [30])
    fun legacyWideBoundsUseTheWeightedMonthPane() {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110)
        }
        RuntimeEnvironment.setQualifiers("+port")
        val context: Context = RuntimeEnvironment.getApplication()
        val widget = WidgetViews(context, 1, january, ZoneId.of("UTC"), WidgetLanguage.EN, WidgetOptions(WeekStart.SUNDAY, false, false), null,
            lazy { DeviceAgenda.PermissionNeeded }).forOptions(options).apply(context, FrameLayout(context))
        val pane = widget.findViewById<LinearLayout>(R.id.month_pane)
        assertEquals(44f, (pane.layoutParams as LinearLayout.LayoutParams).weight, 0f)
        assertEquals(View.VISIBLE, widget.findViewById<TextView>(R.id.agenda_chip).visibility)
    }

    @Test @Config(qualifiers = "en-rUS")
    fun chineseWidgetPreservesThePhonesTwelveAndTwentyFourHourClock() {
        val phone: Context = RuntimeEnvironment.getApplication()
        val localized = phone.localized(WidgetLanguage.ZH)
        fun sunrise(): String {
            val views = WidgetViews(localized, 1, LocalDate.of(2026, 12, 5), ZoneId.of("America/New_York"),
                WidgetLanguage.ZH, WidgetOptions(WeekStart.SUNDAY, false, false),
                Coordinates(40.7128, -74.006), lazy { DeviceAgenda.PermissionNeeded })
            val widget = views.forOptions(reported(SizeF(110f, 110f))).apply(phone, FrameLayout(phone))
            val row = widget.findViewById<View>(R.id.sun_row).visibility == View.VISIBLE
            return widget.findViewById<TextView>(if (row) R.id.sunrise_time else R.id.stack_sunrise_time).text.toString()
        }
        val setting = android.provider.Settings.System.TIME_12_24
        android.provider.Settings.System.putString(phone.contentResolver, setting, null)
        assertTrue(sunrise().contains("上午"))
        android.provider.Settings.System.putString(phone.contentResolver, setting, "24")
        assertEquals("07:04", sunrise())
    }

    private fun assertSunHeader(width: Int, height: Int, language: WidgetLanguage, clock: String,
                                expectRow: Boolean, date: LocalDate = LocalDate.of(2026, 12, 5)): View {
        val context: Context = RuntimeEnvironment.getApplication()
        android.provider.Settings.System.putString(context.contentResolver, android.provider.Settings.System.TIME_12_24, clock)
        val render = WidgetViews(context.localized(language), 1, date, ZoneId.of("America/New_York"), language,
            WidgetOptions(WeekStart.SUNDAY, false, false), Coordinates(40.7128, -74.006),
            lazy { DeviceAgenda.PermissionNeeded })
        val bounds = reported(SizeF(width.toFloat(), height.toFloat())).apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, width)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, height)
        }
        val widget = render.forOptions(bounds).apply(context, FrameLayout(context))
        val density = context.resources.displayMetrics.density
        val w = (width * density).roundToInt()
        val h = (height * density).roundToInt()
        widget.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        widget.layout(0, 0, w, h)

        assertEquals("$width × $height $language $clock", if (expectRow) View.VISIBLE else View.GONE,
            widget.findViewById<View>(R.id.sun_row).visibility)
        assertEquals(if (expectRow) View.GONE else View.VISIBLE, widget.findViewById<View>(R.id.sun_stack).visibility)
        val month = widget.findViewById<TextView>(R.id.month_label)
        assertEquals(language.month(date.month), month.text.toString())
        assertTrue(month.right < widget.findViewById<View>(R.id.sun_box).left)
        val rise = widget.findViewById<TextView>(if (expectRow) R.id.sunrise_time else R.id.stack_sunrise_time)
        val set = widget.findViewById<TextView>(if (expectRow) R.id.sunset_time else R.id.stack_sunset_time)
        for (label in listOf(month, rise, set)) {
            assertTrue(label.text.isNotEmpty())
            assertEquals(label.text.length, label.layout.getLineVisibleEnd(0))
            assertTrue("${label.text} exceeds ${label.width}px", label.layout.getLineWidth(0) <= label.width)
        }
        if (expectRow) {
            assertEquals(rise.top, set.top)
            assertTrue(rise.right < widget.findViewById<View>(R.id.sunset_icon).left)
        }
        return widget
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-420dpi")
    fun fullEnglishMonthAndTwelveHourTimesChooseRowOrStackByPaneWidth() {
        assertSunHeader(344, 352, WidgetLanguage.EN, "12", false)
        assertSunHeader(560, 490, WidgetLanguage.EN, "12", true)
        assertSunHeader(250, 250, WidgetLanguage.EN, "12", false)
        assertSunHeader(104, 112, WidgetLanguage.EN, "12", false)
        assertSunHeader(250, 250, WidgetLanguage.EN, "12", false, LocalDate.of(2026, 5, 5))
        assertSunHeader(320, 150, WidgetLanguage.EN, "12", false)
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(qualifiers = "en-rUS-420dpi")
    fun compactChineseRowGrowsWhenSpaceAllows() {
        assertSunHeader(110, 110, WidgetLanguage.ZH, "12", false)
        assertSunHeader(102, 112, WidgetLanguage.ZH, "24", false)
        val compact = assertSunHeader(110, 110, WidgetLanguage.ZH, "24", true)
        val roomy = assertSunHeader(150, 140, WidgetLanguage.ZH, "24", true)
        val density = compact.resources.displayMetrics.density
        assertEquals(7.5f * density, compact.findViewById<TextView>(R.id.sunrise_time).textSize, .01f)
        assertEquals(11f * density, roomy.findViewById<TextView>(R.id.sunrise_time).textSize, .01f)
        assertTrue(roomy.findViewById<View>(R.id.sunrise_icon).width > compact.findViewById<View>(R.id.sunrise_icon).width)
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE) @Config(sdk = [30], qualifiers = "en-rUS-420dpi")
    fun legacyRowUsesTheXmlIconAndStandardSpacingAtMinimumType() {
        assertSunHeader(104, 112, WidgetLanguage.EN, "12", false)
        val widget = assertSunHeader(560, 490, WidgetLanguage.EN, "24", true)
        val density = widget.resources.displayMetrics.density
        assertEquals(16f * density, widget.findViewById<TextView>(R.id.sunrise_time).textSize, .01f)
        val icon = widget.findViewById<View>(R.id.sunset_icon)
        assertEquals((20.5f * density).roundToInt(), icon.width)
        assertEquals((14 * density).roundToInt(), (icon.layoutParams as LinearLayout.LayoutParams).marginStart)
    }

    private fun square(date: LocalDate, hideSun: Boolean, hideLunar: Boolean): View {
        val context: Context = RuntimeEnvironment.getApplication()
        val render = WidgetViews(context, 1, date, ZoneId.of("UTC"), WidgetLanguage.EN,
            WidgetOptions(WeekStart.SUNDAY, hideSun, hideLunar), null, lazy { DeviceAgenda.PermissionNeeded })
        val view = render.forOptions(reported(SizeF(110f, 110f))).apply(context, FrameLayout(context))
        val pixels = (110 * context.resources.displayMetrics.density).toInt()
        val exact = View.MeasureSpec.makeMeasureSpec(pixels, View.MeasureSpec.EXACTLY)
        view.measure(exact, exact)
        view.layout(0, 0, pixels, pixels)
        return view
    }

    @Test fun hiddenSunGivesTheEntireHeaderToTheMonth() {
        val date = LocalDate.of(2029, 9, 1)
        val visible = square(date, false, false).findViewById<TextView>(R.id.month_label)
        val hidden = square(date, true, false)
        val month = hidden.findViewById<TextView>(R.id.month_label)
        val header = month.parent as View
        assertEquals("SEPTEMBER", month.text.toString())
        assertEquals(View.GONE, hidden.findViewById<View>(R.id.sun_box).visibility)
        assertEquals(View.GONE, hidden.findViewById<View>(R.id.location_hint).visibility)
        assertEquals(View.GONE, hidden.findViewById<View>(R.id.sun_row).visibility)
        assertEquals(View.GONE, hidden.findViewById<View>(R.id.sun_stack).visibility)
        assertEquals(View.VISIBLE, month.visibility)
        assertEquals(header.width - header.paddingLeft - header.paddingRight, month.width)
        assertTrue(month.width > visible.width)
        assertEquals((visible.parent as View).height, header.height)
    }

    @Test fun hiddenLunarEnlargesEveryNumberAt110dpInFiveAndSixRowMonths() {
        for ((date, count) in listOf(LocalDate.of(2026, 12, 5) to 5, january to 6)) {
            val visible = square(date, false, false)
            val hidden = square(date, false, true)
            val rows = listOf(R.id.row0, R.id.row1, R.id.row2, R.id.row3, R.id.row4, R.id.row5)
            for (rowId in rows.take(count)) {
                val before = visible.findViewById<LinearLayout>(rowId)
                val after = hidden.findViewById<LinearLayout>(rowId)
                for (column in 0..6) {
                    val cell = after.getChildAt(column)
                    val number = cell.findViewById<TextView>(R.id.cell_num)
                    assertEquals(View.GONE, cell.findViewById<View>(R.id.cell_lunar).visibility)
                    assertTrue(number.textSize > before.getChildAt(column).findViewById<TextView>(R.id.cell_num).textSize)
                    assertTrue(number.height <= cell.height)
                }
            }
        }
    }

    @Test fun missingSizesSupplyAMicroFallback() {
        assertVisibleLabels(january, Bundle(), 6, R.layout.widget_micro)
    }

    @Test @Config(sdk = [30])
    fun legacyBoundsSelectTheCompactLayoutInBothOrientations() {
        val options = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 96)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 180)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 96)
        }
        RuntimeEnvironment.setQualifiers("+port")
        assertVisibleLabels(january, options, 6, R.layout.widget_tiny)
        RuntimeEnvironment.setQualifiers("+land")
        assertVisibleLabels(january, options, 6, R.layout.widget_micro)
    }
}
