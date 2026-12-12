package info.zhuoyin.calendarwidget

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingKindTest {
    @Test fun refreshScopeDependsOnTheSettingAndWhereSettingsOpened() {
        assertTrue(SettingKind.LANGUAGE.refreshesAllWidgets(singleWidget = true))
        assertTrue(SettingKind.LANGUAGE.refreshesAllWidgets(singleWidget = false))
        assertFalse(SettingKind.WIDGET_OPTION.refreshesAllWidgets(singleWidget = true))
        assertTrue(SettingKind.WIDGET_OPTION.refreshesAllWidgets(singleWidget = false))
    }
}
