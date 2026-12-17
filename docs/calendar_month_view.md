# R2-01: opening Google Calendar from the month grid

The widget can request today’s date. I found no public, stable Android or Google Calendar API that also selects Month view. The widget keeps its existing date and event intents.

## How to verify a change

Record the widget size, tapped cell and expected date or event. Inspect the outgoing intent, then repeat the tap after changing the receiving app’s view. Record the opened date and display mode separately so a remembered view cannot mask a wrong date.

## What happened on the Z Fold 8

The tester tapped the month pane of a 4×2 widget, switched Google Calendar to Day, and returned home. On the next tap, Calendar opened the correct date in Day view. The tester saw this on both screens with commit `98f8a39`. This was the only launch behavior tested on the phone. The alternatives below received a source review.

## Launch options considered

| Request | What the sources support |
|---|---|
| `ACTION_VIEW` with `content://com.android.calendar/time/<millis>` | Android documents a time destination and lists no extras for this URI. The month grid supplies the current time at tap. `setPackage("com.google.android.calendar")` selects the receiving app. [Calendar intents](https://developer.android.com/identity/providers/calendar-provider#intents) · [Intent.setPackage](https://developer.android.com/reference/android/content/Intent#setPackage(java.lang.String)) |
| `content://com.android.calendar/events/<id>` with `EXTRA_EVENT_BEGIN_TIME` and `EXTRA_EVENT_END_TIME` | These identify an event and its occurrence times. The roomy agenda uses them for event details. The public contract lists no extra for the calendar’s display mode. [CalendarContract](https://developer.android.com/reference/android/provider/CalendarContract) |
| `VIEW="MONTH"`, `DETAIL_VIEW=true`, or `ViewType.MONTH` | The Android Open Source Project calendar handles `VIEW="DAY"` and uses a saved detail view for `DETAIL_VIEW`. Its launch code has no branch for `VIEW="MONTH"`. Its numeric Month constant (4) belongs to its own controller. Google Calendar publishes no caller contract for these values. [AOSP launch code](https://android.googlesource.com/platform/packages/apps/Calendar/+/refs/tags/android-13.0.0_r31/src/com/android/calendar/Utils.kt) · [AOSP controller and constants](https://android.googlesource.com/platform/packages/apps/Calendar/+/e8305d6/src/com/android/calendar/CalendarController.java) |
| A web link such as `https://calendar.google.com/calendar/u/0/r/month` | Android can send an HTTPS link to the browser. Google documents how to select Month inside its Android app. I found no guarantee that the app handles this path or honors its view mode for a given date. [Android deep links](https://developer.android.com/training/app-links/create-deeplinks) · [Google Calendar Help for Android](https://support.google.com/calendar/answer/6110849?co=GENIE.Platform%3DAndroid&hl=en) |

## Options on the phone

Keep your preferred Calendar view and use the widget to jump to today. If you usually want the month, choose Menu → Month in Google Calendar and leave it there before returning home. The app can then reuse that view on the next tap. [Google Calendar view selection](https://support.google.com/calendar/answer/6110849?co=GENIE.Platform%3DAndroid&hl=en)
