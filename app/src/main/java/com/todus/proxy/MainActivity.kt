package com.todus.proxy
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.webkit.URLUtil
import android.webkit.WebView
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
class MainActivity : AppCompatActivity() {
    private var web: WebView? = null
    private var lastUrl = "https://www.google.com/"
    private val airplaneReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if(intent?.action == Intent.ACTION_AIRPLANE_MODE_CHANGED){
                val isAirplane = intent.getBooleanExtra("state", false)
                if(!isAirplane){
                    Toast.makeText(this@MainActivity, "Modo avión quitado, reconectando...", Toast.LENGTH_SHORT).show()
                    android.os.Handler(mainLooper).postDelayed({
                        TodusXmppManager.reconnect {
                            runOnUiThread{
                                Toast.makeText(this@MainActivity, "Reconectado, sigue donde quedó", Toast.LENGTH_SHORT).show()
                                web?.loadUrl(lastUrl)
                            }
                        }
                    }, 2000)
                } else {
                    Toast.makeText(this@MainActivity, "Modo avión activado, pausa...", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL }
        val bar = LinearLayout(this).apply{ orientation=LinearLayout.HORIZONTAL }
        val urlBar = EditText(this).apply{ hint="Escribe youtube.com"; layoutParams=LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f) }
        val go = Button(this).apply{ text="IR" }
        val logBtn = Button(this).apply{ text="LOG" }
        bar.addView(urlBar); bar.addView(go); bar.addView(logBtn)
        val w = WebView(this).apply{ layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f) }
        web = w
        w.settings.javaScriptEnabled=true; w.settings.domStorageEnabled=true
        w.webViewClient = ProxyWebViewClient()
        w.setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
            val fileName = URLUtil.guessFileName(url, contentDisposition, mimetype)
            TodusDownloadManager.startDownload(this, url, fileName)
            Toast.makeText(this, "Descargando $fileName por Range...", Toast.LENGTH_SHORT).show()
        }
        layout.addView(bar); layout.addView(w); setContentView(layout)
        TodusXmppManager.onAccept = { runOnUiThread{ Toast.makeText(this,"ACCEPT recibido, túnel listo",Toast.LENGTH_SHORT).show() } }
        TodusXmppManager.sendCall()
        fun load(u: String){ var v=u.trim(); if(!v.startsWith("http")) v="https://$v"; lastUrl = v; w.loadUrl(v) }
        go.setOnClickListener{ load(urlBar.text.toString()) }
        urlBar.setOnEditorActionListener{ _,_,_ -> load(urlBar.text.toString()); true }
        logBtn.setOnClickListener{ startActivity(Intent(this, LogActivity::class.java)) }
        startService(Intent(this, ProxyService::class.java))
        registerReceiver(airplaneReceiver, IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED))
        w.loadUrl("https://www.google.com/")
    }
    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(airplaneReceiver) } catch(e: Exception){}
    }
}
