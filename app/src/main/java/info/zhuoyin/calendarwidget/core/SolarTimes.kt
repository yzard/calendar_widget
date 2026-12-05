package info.zhuoyin.calendarwidget.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

data class Coordinates(val latitude: Double, val longitude: Double) {
    init {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
    }
}

data class SolarTimes(val sunrise: Instant?, val sunset: Instant?) {
    companion object {
        // NOAA General Solar Position Calculations, apparent horizon at a zenith of 90.833 degrees.
        fun calculate(date: LocalDate, zone: ZoneId, point: Coordinates): SolarTimes {
            var rise: Instant? = null
            var set: Instant? = null
            // Solar dates and civil dates can differ across the international date line.
            for (offset in -1L..1L) {
                val solarDate = date.plusDays(offset)
                val angle = 2 * PI * (solarDate.dayOfYear - 1) / solarDate.lengthOfYear()
                val equation = 229.18 * (0.000075 + 0.001868 * cos(angle) - 0.032077 * sin(angle)
                    - 0.014615 * cos(2 * angle) - 0.040849 * sin(2 * angle))
                val declination = 0.006918 - 0.399912 * cos(angle) + 0.070257 * sin(angle) -
                    0.006758 * cos(2 * angle) + 0.000907 * sin(2 * angle) -
                    0.002697 * cos(3 * angle) + 0.00148 * sin(3 * angle)
                val latitude = Math.toRadians(point.latitude)
                val cosine = cos(Math.toRadians(90.833)) / (cos(latitude) * cos(declination)) -
                    tan(latitude) * tan(declination)
                if (cosine !in -1.0..1.0) continue
                val halfDay = 4 * Math.toDegrees(acos(cosine))
                val noon = 720 - 4 * point.longitude - equation
                val start = solarDate.atStartOfDay(ZoneOffset.UTC).toInstant()
                fun event(minutes: Double) = start.plusSeconds((minutes * 60).roundToLong())
                val morning = event(noon - halfDay)
                val evening = event(noon + halfDay)
                if (morning.atZone(zone).toLocalDate() == date) rise = morning
                if (evening.atZone(zone).toLocalDate() == date) set = evening
            }
            return SolarTimes(rise, set)
        }
    }
}
