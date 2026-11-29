package com.bigoma.s

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

// Kuyobora igihe ecran izimye: serivisi (foreground) ikomeza GPS n'amajwi.
// Itangira iyo urugendo ruhagurutse, igahagarara iyo rurangiye.

internal object LocX {
    @Volatile var loc: Location? = null
    @Volatile var at = 0L
}

class NavService : Service() {

    private var lm: LocationManager? = null
    private var wl: PowerManager.WakeLock? = null

    private val listener = object : LocationListener {
        override fun onLocationChanged(l: Location) {
            LocX.loc = l
            LocX.at = SystemClock.elapsedRealtime()
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        }

        override fun onProviderEnabled(provider: String) {}

        override fun onProviderDisabled(provider: String) {}
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val chanId = "bigoma_nav"
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(chanId, "Bigoma Maps", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n: Notification = NotificationCompat.Builder(this, chanId)
            .setContentTitle("Bigoma Maps")
            .setContentText(tr("nav_notif"))
            .setSmallIcon(android.R.drawable.ic_menu_directions)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(7, n)
        }

        // GPS yacu bwite, ikorana n'ecran izimye
        try {
            val ok = ContextCompat.checkSelfPermission(
                this, android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (ok) {
                val m = getSystemService(Context.LOCATION_SERVICE) as LocationManager
                lm = m
                m.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 1000L, 0f, listener, mainLooper
                )
            }
        } catch (ex: Exception) {
            // GPS ntiboneka
        }

        // Kugumisha porosesori ikora (amasaha 6 ntarengwa)
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            val w = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bigoma:nav")
            w.acquire(6 * 60 * 60 * 1000L)
            wl = w
        } catch (ex: Exception) {
            // nta kintu
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        try {
            lm?.removeUpdates(listener)
        } catch (ex: Exception) {
            // nta kintu
        }
        try {
            if (wl?.isHeld == true) wl?.release()
        } catch (ex: Exception) {
            // nta kintu
        }
        LocX.loc = null
        super.onDestroy()
    }
}

private var svcOn = false

// Ihamagarwa buri 500 ms n'akabari ka More: itangira cangwa ihagarika serivisi
internal fun MainActivity.navServiceSync() {
    if (navActive && !svcOn) {
        try {
            ContextCompat.startForegroundService(this, Intent(this, NavService::class.java))
            svcOn = true
        } catch (ex: Exception) {
            // nta kintu
        }
    } else if (!navActive && svcOn) {
        navServiceStop(this)
    }
}

internal fun navServiceStop(ctx: Context) {
    try {
        ctx.stopService(Intent(ctx, NavService::class.java))
    } catch (ex: Exception) {
        // nta kintu
    }
    svcOn = false
}

// Aho uri: GPS ya serivisi niba ari nshasha, nta ho ari iya ikarita
internal fun MainActivity.bestLocation(): Location? {
    val s = LocX.loc
    if (s != null && SystemClock.elapsedRealtime() - LocX.at < 6000L) return s
    val comp: Location? = try {
        map?.locationComponent?.lastKnownLocation
    } catch (ex: Exception) {
        null
    }
    return comp
}
