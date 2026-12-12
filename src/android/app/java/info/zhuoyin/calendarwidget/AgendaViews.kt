package info.zhuoyin.calendarwidget

import android.app.PendingIntent
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.style.AlignmentSpan
import android.text.style.ForegroundColorSpan
import android.util.TypedValue.COMPLEX_UNIT_DIP
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import info.zhuoyin.calendarwidget.core.AgendaItem
import info.zhuoyin.calendarwidget.core.AgendaPage
import info.zhuoyin.calendarwidget.core.AgendaTime
import info.zhuoyin.calendarwidget.core.DayCell
import info.zhuoyin.calendarwidget.core.WidgetLanguage
import java.text.DateFormat
import java.util.Date
import kotlin.math.ceil
import kotlin.math.roundToInt

internal class AgendaViews(private val context: Context, private val clock: DateFormat) {
    private fun px(dp: Float) = (dp * context.resources.displayMetrics.density).roundToInt()
    private fun RemoteViews.textSize(id: Int, size: Float) = setTextViewTextSize(id, COMPLEX_UNIT_DIP, size)
    private fun RemoteViews.show(id: Int, visible: Boolean) =
        setViewVisibility(id, if (visible) View.VISIBLE else View.GONE)

    fun bind(view: RemoteViews, split: SplitLayout, headerDay: DayCell?, agendaWidth: Float,
        height: Float, metrics: CellMetrics, agenda: DeviceAgenda, language: WidgetLanguage, hideLunar: Boolean) = with(view) {
        show(R.id.agenda_header, headerDay != null)
        show(R.id.agenda_date, headerDay != null)
        show(R.id.agenda_lunar, headerDay != null && !hideLunar && agendaWidth >= 110)
        val headerSpace = if (headerDay == null) 0 else {
            bindHeader(view, split, headerDay, language)
            px(split.header.toFloat()) + px(split.gap)
        }
        val tap = when (agenda) {
            DeviceAgenda.PermissionNeeded -> Intent(context, SettingsActivity::class.java)
                .setAction(SettingsActivity.REQUEST_CALENDAR).putExtra(SettingsActivity.REQUEST_CALENDAR, true)
            DeviceAgenda.NoCalendars -> Intent(context, OpenCalendarActivity::class.java)
                .setAction(OpenCalendarActivity.ADD_CALENDAR)
            else -> Intent(context, OpenCalendarActivity::class.java).setAction(OpenCalendarActivity.TODAY)
        }
        setOnClickPendingIntent(R.id.agenda_pane, pending(tap))
        removeAllViews(R.id.agenda_rows)
        val items = (agenda as? DeviceAgenda.Events)?.items.orEmpty()
        show(R.id.agenda_empty, items.isEmpty())
        val primary = metrics.number.coerceAtLeast(7f)
        val secondary = (.82f * primary).coerceAtLeast(6.5f)
        val moreHeight = px(1.65f * secondary)
        val listHeight = px(height) - px(metrics.size.sidePadding.toFloat()) - px(split.padBottom.toFloat()) - headerSpace
        val candidates = items.take(AgendaPage.MAX_ROWS)
        val times = candidates.map(::timeLabel)
        val timePaint = TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            typeface = mediumFace
            textSize = secondary * context.resources.displayMetrics.density
            textLocales = context.resources.configuration.locales
        }
        val timeWidth = ceil(times.maxOfOrNull { Layout.getDesiredWidth(it, timePaint) } ?: 0f).toInt() + 1
        val rows = candidates.mapIndexed { i, item -> row(item, split, times[i], timeWidth, primary, secondary) }

        // Measure the same wrapping TextViews that the launcher receives. Allow for pane rounding.
        val widthSpec = View.MeasureSpec.makeMeasureSpec((px(agendaWidth) - 2).coerceAtLeast(1), View.MeasureSpec.EXACTLY)
        val probe = rows.firstOrNull()?.apply(context, FrameLayout(context))
        val heights = if (probe == null) emptyList() else rows.map { row ->
            row.reapply(context, probe)
            probe.measure(widthSpec, View.MeasureSpec.UNSPECIFIED)
            probe.measuredHeight
        }
        val page = AgendaPage.fit(items.size, heights, listHeight, moreHeight)
        rows.take(page.shown).forEach { addView(R.id.agenda_rows, it) }
        show(R.id.agenda_more, page.more > 0)
        if (page.more > 0) {
            setTextViewText(R.id.agenda_more, context.resources.getQuantityString(R.plurals.agenda_more, page.more, page.more))
            textSize(R.id.agenda_more, secondary)
            setInt(R.id.agenda_more, "setHeight", moreHeight)
            setViewPadding(R.id.agenda_more, px(split.timeInset), 0, 0, 0)
        }
        if (items.isEmpty()) {
            setViewPadding(R.id.agenda_empty, 0, 0, 0, if (headerDay == null) 0 else px(split.header / 2f))
            bindEmpty(view, split, agenda, agendaWidth, primary, secondary)
        }
    }

    private fun bindHeader(view: RemoteViews, split: SplitLayout, day: DayCell, language: WidgetLanguage) = with(view) {
        val dayLabel = language.weekday(day.date.dayOfWeek)
        val weekday = if (language == WidgetLanguage.ZH) "周$dayLabel" else dayLabel
        val date = SpannableString(context.getString(R.string.agenda_date_format, weekday, day.date.dayOfMonth)).apply {
            setSpan(ForegroundColorSpan(context.getColor(R.color.cw_today_bg)), 0, weekday.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        setTextViewText(R.id.agenda_date, date)
        textSize(R.id.agenda_date, split.dateText)
        setInt(R.id.agenda_date, "setHeight", px(split.header.toFloat()))
        setViewPadding(R.id.agenda_header, 0, 0, 0, px(split.gap))
        setTextViewText(R.id.agenda_lunar, day.lunar.fullLabel)
        textSize(R.id.agenda_lunar, split.lunarText)
    }

    private fun bindEmpty(view: RemoteViews, split: SplitLayout, agenda: DeviceAgenda, width: Float,
        primarySize: Float, secondarySize: Float) = with(view) {
        val primary = when (agenda) {
            DeviceAgenda.PermissionNeeded -> R.string.agenda_permission
            DeviceAgenda.NoCalendars -> R.string.agenda_no_calendars
            DeviceAgenda.Unavailable -> R.string.agenda_unavailable
            is DeviceAgenda.Events -> R.string.agenda_empty
        }
        val hint = when (agenda) {
            DeviceAgenda.PermissionNeeded -> R.string.agenda_off
            DeviceAgenda.NoCalendars -> R.string.agenda_sync
            else -> null
        }
        val permission = agenda == DeviceAgenda.PermissionNeeded
        fun label(id: Int) = SpannableString(context.getString(id)).apply {
            if (!permission) setSpan(AlignmentSpan.Standard(Layout.Alignment.ALIGN_CENTER), 0, length,
                Spanned.SPAN_PARAGRAPH)
        }
        setTextViewText(R.id.agenda_primary, label(primary))
        setTextColor(R.id.agenda_primary, context.getColor(if (agenda is DeviceAgenda.Events) R.color.cw_lunar else R.color.cw_text))
        textSize(R.id.agenda_primary, primarySize)
        show(R.id.agenda_secondary, hint != null)
        if (hint != null) {
            setTextViewText(R.id.agenda_secondary, label(hint))
            textSize(R.id.agenda_secondary, secondarySize)
        }
        if (!permission) {
            show(R.id.agenda_chip, false)
            show(R.id.agenda_chip_below, false)
            setViewPadding(R.id.agenda_primary, 0, 0, 0, 0)
            return@with
        }
        val gap = when (split) {
            SplitLayout.MICRO -> 3.5f
            SplitLayout.TINY -> 4f
            SplitLayout.SMALL -> 6f
        }
        val full = context.getString(R.string.agenda_allow)
        val short = context.getString(R.string.agenda_allow_short)
        val chipHeight = secondarySize * 1.75f
        val firstLine = context.getString(R.string.agenda_permission_first_line)
        val available = width - gap - chipHeight - textWidth(firstLine, primarySize, mediumFace)
        val below = textWidth(short, secondarySize, mediumFace) > available
        val chipWidth = if (below) width - chipHeight else available
        val chip = if (textWidth(full, secondarySize, mediumFace) <= chipWidth) full else short
        val id = if (below) R.id.agenda_chip_below else R.id.agenda_chip
        show(R.id.agenda_chip, !below)
        show(R.id.agenda_chip_below, below)
        setViewPadding(R.id.agenda_primary, 0, 0, if (below) 0 else px(gap), 0)
        setTextViewText(id, chip)
        textSize(id, secondarySize)
        setInt(id, "setHeight", px(chipHeight))
        val inset = px(chipHeight / 2f)
        setViewPadding(id, inset, 0, inset, 0)
    }

    private fun timeLabel(item: AgendaItem) = when (item.time) {
        AgendaTime.ALL_DAY -> context.getString(R.string.agenda_all_day)
        AgendaTime.ENDS_TODAY -> "–" + clock.format(Date(item.event.end))
        AgendaTime.STARTS_TODAY -> clock.format(Date(item.event.begin))
    }

    private fun row(item: AgendaItem, split: SplitLayout, time: String, timeWidth: Int,
        primary: Float, secondary: Float) = RemoteViews(context.packageName, split.row).apply {
        val event = item.event
        textSize(R.id.event_time, secondary)
        textSize(R.id.event_title, primary)
        setInt(R.id.event_time, "setWidth", timeWidth)
        setInt(R.id.event_title, "setMinHeight", px(1.8f * primary))
        val pad = px(.15f * primary)
        setViewPadding(R.id.event_title, 0, pad, 0, pad)
        val grey = context.getColor(R.color.cw_lunar)
        val white = context.getColor(R.color.cw_text)
        setInt(R.id.event_pip, "setColorFilter", (event.color ?: grey) or android.graphics.Color.BLACK)
        setTextViewText(R.id.event_time, time)
        setTextColor(R.id.event_time, if (item.time == AgendaTime.ALL_DAY) grey else white)
        setTextViewText(R.id.event_title, event.title.ifBlank { context.getString(R.string.agenda_no_title) })
        setTextColor(R.id.event_title, if (event.title.isBlank()) grey else white)
        if (split == SplitLayout.SMALL) {
            val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.id)
            val intent = Intent(context, OpenCalendarActivity::class.java)
                .setData(uri.buildUpon().appendQueryParameter("instance", event.begin.toString()).build())
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.begin)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.end)
            setOnClickPendingIntent(R.id.event_row, pending(intent))
        }
    }

    private fun pending(intent: Intent) = PendingIntent.getActivity(context, 0, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
