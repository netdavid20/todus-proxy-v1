package com.todus.proxy
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
class LogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply{ text = TodusXmppManager.logs.joinToString("\n\n"); textSize=11f; setPadding(20,20,20,20) }
        TodusXmppManager.onLog = { runOnUiThread{ tv.text = TodusXmppManager.logs.joinToString("\n\n") } }
        setContentView(tv)
    }
}
