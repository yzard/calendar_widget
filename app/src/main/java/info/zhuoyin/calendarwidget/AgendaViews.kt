package info.zhuoyin.calendarwidget

import android.app.PendingIntent
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AlignmentSpan
import android.text.style.ForegroundColorSpan
import android.util.TypedValue.COMPLEX_UNIT_DIP
import android.view.View
import android.widget.RemoteViews
import info.zhuoyin.calendarwidget.core.AgendaItem
import info.zhuoyin.calendarwidget.core.AgendaPage
import info.zhuoyin.calendarwidget.core.AgendaTime
import info.zhuoyin.calendarwidget.core.DayCell
import info.zhuoyin.calendarwidget.core.WidgetLanguage
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

internal class AgendaViews(private val context: Context, private val clock: DateFormat) {
    private fun px(dp: Float) = (dp * context.resources.displayMetrics.density).roundToInt()
    private fun RemoteViews.textSize(id: Int, size: Float) = setTextViewTextSize(id, COMPLEX_UNIT_DIP, size)
    private fun RemoteViews.show(id: Int, visible: Boolean) =
        setViewVisibility(id, if (visible) View.VISIBLE else View.GONE)

    fun bind(view: RemoteViews, split: SplitLayout, headerDay: DayCell?, agendaWidth: Float,
        height: Float, padTop: Int, agenda: DeviceAgenda, language: WidgetLanguage, hideLunar: Boolean) = with(view) {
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
        val listHeight = px(height) - px(padTop.toFloat()) - px(split.padBottom.toFloat()) - headerSpace
        val page = AgendaPage.fit(items.size, listHeight, px(split.rowHeight.toFloat()), px(split.moreHeight.toFloat()))
        items.take(page.shown).forEach { addView(R.id.agenda_rows, row(it, split)) }
        show(R.id.agenda_more, page.more > 0)
        if (page.more > 0) {
            setTextViewText(R.id.agenda_more, context.resources.getQuantityString(R.plurals.agenda_more, page.more, page.more))
            textSize(R.id.agenda_more, split.moreText)
            setInt(R.id.agenda_more, "setHeight", px(split.moreHeight.toFloat()))
            setViewPadding(R.id.agenda_more, px(split.timeInset), 0, 0, 0)
        }
        if (items.isEmpty()) {
            setViewPadding(R.id.agenda_empty, 0, 0, 0, if (headerDay == null) 0 else px(split.header / 2f))
            bindEmpty(view, split, agenda, agendaWidth)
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

    private fun bindEmpty(view: RemoteViews, split: SplitLayout, agenda: DeviceAgenda, width: Float) = with(view) {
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
        textSize(R.id.agenda_primary, split.primaryText)
        show(R.id.agenda_secondary, hint != null)
        if (hint != null) {
            setTextViewText(R.id.agenda_secondary, label(hint))
            textSize(R.id.agenda_secondary, split.secondaryText)
        }
        show(R.id.agenda_chip, agenda == DeviceAgenda.PermissionNeeded)
        val gap = when (split) {
            SplitLayout.MICRO -> 3.5f
            SplitLayout.TINY -> 4f
            SplitLayout.SMALL -> 6f
        }
        setViewPadding(R.id.agenda_primary, 0, 0, if (permission) px(gap) else 0, 0)
        val full = context.getString(R.string.agenda_allow)
        val column = width - gap - split.chipHeight - textWidth(full, split.chipText, mediumFace)
        val firstLine = context.getString(R.string.agenda_permission_first_line)
        val chip = if (textWidth(firstLine, split.primaryText, mediumFace) <= column) full
            else context.getString(R.string.agenda_allow_short)
        setTextViewText(R.id.agenda_chip, chip)
        textSize(R.id.agenda_chip, split.chipText)
        setInt(R.id.agenda_chip, "setHeight", px(split.chipHeight.toFloat()))
        val inset = px(split.chipHeight / 2f)
        setViewPadding(R.id.agenda_chip, inset, 0, inset, 0)
    }

    private fun row(item: AgendaItem, split: SplitLayout) = RemoteViews(context.packageName, split.row).apply {
        val event = item.event
        val time = when (item.time) {
            AgendaTime.ALL_DAY -> context.getString(R.string.agenda_all_day)
            AgendaTime.ENDS_TODAY -> "–" + clock.format(Date(event.end))
            AgendaTime.STARTS_TODAY -> clock.format(Date(event.begin))
        }
        val grey = context.getColor(R.color.cw_lunar)
        val white = context.getColor(R.color.cw_text)
        setInt(R.id.event_pip, "setColorFilter", (event.color ?: grey) or android.graphics.Color.BLACK)
        setTextViewText(R.id.event_time, time)
        setTextColor(R.id.event_time, if (item.time == AgendaTime.ALL_DAY) grey else white)
        setTextViewText(R.id.event_title, event.title.take(256).ifBlank { context.getString(R.string.agenda_no_title) })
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
