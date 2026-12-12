package info.zhuoyin.calendarwidget

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.READ_CALENDAR
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.provider.Settings
import android.widget.Button
import android.widget.RemoteViews
import android.widget.Switch
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowAppWidgetManager
import org.robolectric.shadows.ShadowListPopupWindow
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsActivityTest {
    private fun openSettings() = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()

    private fun select(activity: SettingsActivity, button: Int, index: Int) {
        activity.findViewById<Button>(button).performClick()
        assertTrue(ShadowListPopupWindow.getLatestListPopupWindow().performItemClick(index))
    }

    private fun tapLocation(activity: SettingsActivity) {
        activity.findViewById<Button>(R.id.location_button).performClick()
    }

    private fun assertAppInfo(activity: SettingsActivity) {
        val intent = shadowOf(activity).nextStartedActivity
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, intent.action)
        assertEquals("package:${activity.packageName}", intent.dataString)
    }

    @Test fun locationDenialSurvivesReopenAndStillAllowsRetryWithRationale() {
        val first = openSettings()
        tapLocation(first)
        val request = shadowOf(first).lastRequestedPermission
        assertArrayEquals(arrayOf(ACCESS_COARSE_LOCATION), request.requestedPermissions)
        first.onRequestPermissionsResult(request.requestCode, request.requestedPermissions, intArrayOf(PERMISSION_DENIED))

        val retry = openSettings()
        shadowOf(retry.packageManager).setShouldShowRequestPermissionRationale(ACCESS_COARSE_LOCATION, true)
        tapLocation(retry)
        assertArrayEquals(arrayOf(ACCESS_COARSE_LOCATION), shadowOf(retry).lastRequestedPermission.requestedPermissions)

        val denied = openSettings()
        shadowOf(denied.packageManager).setShouldShowRequestPermissionRationale(ACCESS_COARSE_LOCATION, false)
        tapLocation(denied)
        assertAppInfo(denied)
        denied.findViewById<Button>(R.id.allow_calendar).performClick()
        assertArrayEquals(arrayOf(READ_CALENDAR), shadowOf(denied).lastRequestedPermission.requestedPermissions)
    }

    @Test fun locationGrantInAppInfoAllowsManagementAndClearsOldDenial() {
        val first = openSettings()
        tapLocation(first)
        val request = shadowOf(first).lastRequestedPermission
        first.onRequestPermissionsResult(request.requestCode, request.requestedPermissions, intArrayOf(PERMISSION_DENIED))
        shadowOf(first.application).grantPermissions(ACCESS_COARSE_LOCATION)
        val granted = openSettings()
        tapLocation(granted)
        assertAppInfo(granted)
        assertNull(shadowOf(granted).lastRequestedPermission)

        shadowOf(granted.application).denyPermissions(ACCESS_COARSE_LOCATION)
        val revoked = openSettings()
        tapLocation(revoked)
        assertArrayEquals(arrayOf(ACCESS_COARSE_LOCATION), shadowOf(revoked).lastRequestedPermission.requestedPermissions)
    }

    @Test fun sunSwitchSavesBothStatesImmediately() {
        val first = openSettings()
        val toggle = first.findViewById<Switch>(R.id.hide_sun)
        assertTrue(toggle.isChecked)
        toggle.performClick()
        assertFalse(first.isFinishing)
        assertTrue(MonthWidget.preferences(first).getBoolean("defaultHideSun", false))

        val second = openSettings()
        val saved = second.findViewById<Switch>(R.id.hide_sun)
        assertFalse(saved.isChecked)
        saved.performClick()
        assertFalse(MonthWidget.preferences(second).getBoolean("defaultHideSun", true))
    }

    @Test fun bindingRecreationAndReselectingTheCurrentValuesDoNotWritePreferences() {
        val controller = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        val activity = controller.get()
        val prefs = MonthWidget.preferences(activity)
        assertTrue(prefs.all.isEmpty())
        select(activity, R.id.language_choice, 0)
        select(activity, R.id.week_choice, 0)
        assertTrue(prefs.all.isEmpty())

        activity.findViewById<Switch>(R.id.hide_lunar).performClick()
        assertEquals(mapOf("defaultHideLunar" to true), prefs.all)
        controller.recreate()
        assertTrue(controller.get().findViewById<Switch>(R.id.hide_lunar).isChecked)
        assertEquals(mapOf("defaultHideLunar" to true), prefs.all)
    }

    @Test fun languageAndWeekSaveWhileSettingsRemainOpen() {
        val activity = openSettings()
        select(activity, R.id.week_choice, 1)
        val prefs = MonthWidget.preferences(activity)
        assertEquals(mapOf("defaultWeek" to "MONDAY"), prefs.all)
        select(activity, R.id.language_choice, 1)
        assertEquals(mapOf("defaultWeek" to "MONDAY", "widgetLanguage" to "zh"), prefs.all)
        assertEquals("星期一", activity.findViewById<Button>(R.id.week_choice).text.toString())
        assertFalse(activity.isFinishing)
        val reopened = openSettings()
        assertEquals("中文", reopened.findViewById<Button>(R.id.language_choice).text.toString())
        assertEquals("星期一", reopened.findViewById<Button>(R.id.week_choice).text.toString())
    }

    @Test fun widgetConfigurationReturnsItsIdEvenWhenTheUserKeepsTheDefaults() {
        val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 17)
        val activity = Robolectric.buildActivity(SettingsActivity::class.java, intent).setup().get()
        assertEquals(Activity.RESULT_OK, shadowOf(activity).resultCode)
        assertEquals(17, shadowOf(activity).resultIntent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0))
        assertTrue(MonthWidget.preferences(activity).all.isEmpty())
    }

    @Implements(AppWidgetManager::class)
    class RecordingWidgetManager : ShadowAppWidgetManager() {
        companion object {
            val updates = LinkedBlockingQueue<Int>()
        }

        @Implementation
        public override fun updateAppWidget(appWidgetId: Int, views: RemoteViews) {
            updates.add(appWidgetId)
        }
    }

    @Test
    @Config(shadows = [RecordingWidgetManager::class])
    fun changingOneOptionRefreshesItsScopeAndPreservesOtherWidgetOverrides() {
        val activity = openSettings()
        val manager = shadowOf(AppWidgetManager.getInstance(activity))
        val provider = ComponentName(activity, MonthWidget::class.java)
        manager.bindAppWidgetId(11, provider)
        manager.bindAppWidgetId(12, provider)
        val prefs = MonthWidget.preferences(activity)
        prefs.edit().putString("week.11", "SATURDAY").putBoolean("hideLunar.12", true).apply()

        select(activity, R.id.week_choice, 1)
        val updates = RecordingWidgetManager.updates
        assertEquals(setOf(11, 12), setOf(updates.poll(5, TimeUnit.SECONDS), updates.poll(5, TimeUnit.SECONDS)))
        assertEquals("MONDAY", WidgetOptions.read(activity, 11).week.name)
        assertEquals("MONDAY", WidgetOptions.read(activity, 12).week.name)
        assertTrue(WidgetOptions.read(activity, 12).hideLunar)

        val intent = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 11)
        val single = Robolectric.buildActivity(SettingsActivity::class.java, intent).setup().get()
        select(single, R.id.week_choice, 1)
        single.findViewById<Switch>(R.id.hide_sun).performClick()
        assertEquals(11, updates.poll(5, TimeUnit.SECONDS))
        assertNull(updates.peek())
        assertTrue(WidgetOptions.read(activity, 11).hideSun)
        assertFalse(WidgetOptions.read(activity, 12).hideSun)
        assertFalse(prefs.contains("defaultHideSun"))

        select(single, R.id.language_choice, 1)
        assertEquals(setOf(11, 12), setOf(updates.poll(5, TimeUnit.SECONDS), updates.poll(5, TimeUnit.SECONDS)))
        assertEquals("zh", prefs.getString("widgetLanguage", null))
        assertTrue(WidgetOptions.read(activity, 12).hideLunar)
    }
}
