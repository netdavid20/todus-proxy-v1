package com.todus.proxy
import android.app.*
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
class ProxyService : Service() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val ch = NotificationChannel("proxy","Túnel ToDus",NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        val n = NotificationCompat.Builder(this,"proxy").setContentTitle("ToDus Proxy activo").setContentText("Túnel a 5353014198 conectado").setSmallIcon(android.R.drawable.stat_sys_data_bluetooth).setOngoing(true).build()
        startForeground(1,n); return START_STICKY
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
