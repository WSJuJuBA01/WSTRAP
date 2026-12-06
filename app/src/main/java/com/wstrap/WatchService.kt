package com.wstrap

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.wstrap.core.Prefs
import com.wstrap.core.Tweaks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WatchService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startAsForeground()
        job?.cancel()
        job = scope.launch {
            watchRoblox()
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startAsForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "WSTRAP", NotificationManager.IMPORTANCE_LOW)
        )
        val n: Notification = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .setContentTitle("WSTRAP")
            .setContentText("Слежу за Roblox, после игры верну настройки экрана")
            .setOngoing(true)
            .build()
        ServiceCompat.startForeground(
            this,
            NOTIF_ID,
            n,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
    }

    private suspend fun watchRoblox() {
        val prefs = Prefs.get(applicationContext)

        // ждём запуск игры до ~80 секунд
        var seen = false
        var i = 0
        while (i < 40) {
            if (Tweaks.isRobloxRunning()) {
                seen = true
                break
            }
            delay(2000)
            i++
        }

        // ждём, пока игра закроется
        if (seen) {
            while (Tweaks.isRobloxRunning()) delay(3000)
        }

        Tweaks.restoreAll(prefs) { Log.d("WSTRAP", it) }
    }

    companion object {
        private const val CHANNEL = "wstrap_watch"
        private const val NOTIF_ID = 77

        fun start(ctx: Context) {
            ContextCompat.startForegroundService(ctx, Intent(ctx, WatchService::class.java))
        }
    }
}
