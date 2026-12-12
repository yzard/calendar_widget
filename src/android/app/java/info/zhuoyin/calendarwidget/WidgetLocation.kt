package info.zhuoyin.calendarwidget

import android.Manifest.permission.*
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.provider.Settings
import info.zhuoyin.calendarwidget.core.Coordinates

internal object WidgetLocation {
    fun allowed(context: Context) = context.checkSelfPermission(ACCESS_COARSE_LOCATION) == PERMISSION_GRANTED ||
        context.checkSelfPermission(ACCESS_FINE_LOCATION) == PERMISSION_GRANTED

    fun backgroundAllowed(context: Context) = allowed(context) && (Build.VERSION.SDK_INT < 29 ||
        context.checkSelfPermission(ACCESS_BACKGROUND_LOCATION) == PERMISSION_GRANTED)

    fun store(context: Context, fix: Location): Boolean {
        val prefs = MonthWidget.preferences(context)
        // Elapsed time orders fixes across manual clock changes. It resets on reboot.
        val boot = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
        val sameBoot = prefs.getInt("fixBoot", -2) == boot
        val previousElapsed = prefs.getLong("fixElapsed", 0)
        if (sameBoot && fix.elapsedRealtimeNanos < previousElapsed) {
            return false
        }
        val latitude = fix.latitude.toBits()
        val longitude = fix.longitude.toBits()
        val changed = !prefs.contains("latitude") || prefs.getLong("latitude", 0) != latitude ||
            prefs.getLong("longitude", 0) != longitude
        if (!changed && sameBoot && previousElapsed == fix.elapsedRealtimeNanos) {
            return false
        }
        prefs.edit().putLong("latitude", latitude).putLong("longitude", longitude)
            .putInt("fixBoot", boot).putLong("fixElapsed", fix.elapsedRealtimeNanos).apply()
        return changed
    }

    @SuppressLint("MissingPermission")
    fun refreshLastKnown(context: Context): Boolean {
        if (!allowed(context)) return false
        val manager = context.getSystemService(LocationManager::class.java)
        val newest = manager.allProviders.mapNotNull {
            try {
                manager.getLastKnownLocation(it)
            } catch (_: SecurityException) {
                null // Some providers require precise location.
            } catch (_: IllegalArgumentException) {
                null // Provider disappeared.
            }
        }.maxByOrNull { it.elapsedRealtimeNanos }
        return newest != null && store(context, newest)
    }

    fun hasCached(context: Context) = MonthWidget.preferences(context).contains("latitude")

    fun latest(context: Context): Coordinates? {
        refreshLastKnown(context)
        val prefs = MonthWidget.preferences(context)
        if (!prefs.contains("latitude")) return null
        return Coordinates(Double.fromBits(prefs.getLong("latitude", 0)), Double.fromBits(prefs.getLong("longitude", 0)))
    }

    @SuppressLint("MissingPermission")
    fun listen(context: Context, listener: LocationListener) {
        if (!allowed(context)) return
        val manager = context.getSystemService(LocationManager::class.java)
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        for (provider in providers) {
            try {
                if (manager.isProviderEnabled(provider)) {
                    manager.requestLocationUpdates(provider, 60_000L, 1_000f, listener, Looper.getMainLooper())
                }
            } catch (_: SecurityException) {
                // Approximate permission can exclude GPS.
            } catch (_: IllegalArgumentException) {
                // Location hardware is optional.
            }
        }
    }

    private fun pending(context: Context): PendingIntent {
        // LocationManager adds the fix to the explicit broadcast when it sends it.
        val flags = if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0
        return PendingIntent.getBroadcast(context, 0,
            Intent(context, MonthWidget::class.java).setAction(MonthWidget.LOCATION), flags)
    }

    @SuppressLint("MissingPermission")
    fun subscribe(context: Context) {
        if (MonthWidget.ids(context).none { !WidgetOptions.read(context, it).hideSun }) {
            unsubscribe(context)
            return
        }
        if (!backgroundAllowed(context)) return
        val manager = context.getSystemService(LocationManager::class.java)
        try {
            manager.requestLocationUpdates(LocationManager.PASSIVE_PROVIDER, 60_000L, 1_000f, pending(context))
        } catch (_: SecurityException) {
            // Android can revoke permission while the process is active.
        } catch (_: IllegalArgumentException) {
            // The passive provider is optional.
        }
    }

    fun unsubscribe(context: Context) {
        context.getSystemService(LocationManager::class.java).removeUpdates(pending(context))
    }
}
