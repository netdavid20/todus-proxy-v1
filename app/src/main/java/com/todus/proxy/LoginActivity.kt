package com.todus.proxy
import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("todus", MODE_PRIVATE)
        val savedNum = prefs.getString("numero","") ?: ""
        val savedToken = prefs.getString("token","") ?: ""
        if(savedNum.isNotEmpty() && savedToken.isNotEmpty()){
            TodusXmppManager.connect(savedNum, savedToken, { runOnUiThread{ startActivity(Intent(this, MainActivity::class.java)); finish() } }, {})
            val tv = TextView(this).apply{ text="Entrando con tu cuenta guardada..."; setPadding(40,100,40,40); textSize=18f }
            setContentView(tv); return
        }
        val layout = LinearLayout(this).apply{ orientation=LinearLayout.VERTICAL }
        val info = TextView(this).apply{ text="PASO 1: Loguéate aquí en web.todus.cu\nPASO 2: Abajo pega tu número y tu token"; setPadding(20,20,20,10) }
        val webLogin = WebView(this).apply{ layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f) }
        webLogin.settings.javaScriptEnabled=true; webLogin.settings.domStorageEnabled=true
        webLogin.webViewClient = WebViewClient()
        webLogin.loadUrl("https://web.todus.cu/")
        val num = EditText(this).apply{ hint="Tu número 5353XXXXXX" }
        val token = EditText(this).apply{ hint="Token / Código que te dio el SDK" }
        val btn = Button(this).apply{ text="ENTRAR Y GUARDAR SESIÓN" }
        val status = TextView(this).apply{ text=""; setPadding(20,10,20,20) }
        btn.setOnClickListener{
            val n = num.text.toString().trim(); val t = token.text.toString().trim()
            if(n.isEmpty() || t.isEmpty()){ Toast.makeText(this,"Falta número o token",Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            status.text="Conectando a im.todus.cu..."
            TodusXmppManager.connect(n, t, {
                prefs.edit().putString("numero", n).putString("token", t).apply()
                runOnUiThread{ startActivity(Intent(this, MainActivity::class.java)); finish() }
            }, { e -> runOnUiThread{ status.text="Error: $e" } })
        }
        layout.addView(info); layout.addView(webLogin); layout.addView(num); layout.addView(token); layout.addView(btn); layout.addView(status)
        setContentView(layout)
    }
}
