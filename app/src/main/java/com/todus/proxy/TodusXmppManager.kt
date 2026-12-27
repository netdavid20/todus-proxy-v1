package com.todus.proxy
import org.jivesoftware.smack.AbstractXMPPConnection
import org.jivesoftware.smack.ConnectionConfiguration
import org.jivesoftware.smack.chat2.ChatManager
import org.jivesoftware.smack.tcp.XMPPTCPConnection
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration
import org.jxmpp.jid.impl.JidCreate
import org.json.JSONObject
object TodusXmppManager {
    var connection: AbstractXMPPConnection? = null
    var onAccept: (() -> Unit)? = null
    var onProxyResp: ((JSONObject) -> Unit)? = null
    var onLog: ((String) -> Unit)? = null
    const val SERVER_JID = "5353014198@im.todus.cu"
    val logs = mutableListOf<String>()
    var lastNumero = ""
    var lastToken = ""
    var isConnected = false
    fun log(s: String){ logs.add(s); onLog?.invoke(s) }
    fun connect(numero: String, token: String, onConnected: () -> Unit, onError: (String)->Unit){
        lastNumero = numero; lastToken = token
        Thread {
            try {
                val config = XMPPTCPConnectionConfiguration.builder()
                    .setHost("im.todus.cu").setPort(5222).setXmppDomain("im.todus.cu")
                    .setUsernameAndPassword(numero, token)
                    .setSecurityMode(ConnectionConfiguration.SecurityMode.required).build()
                val conn = XMPPTCPConnection(config)
                connection = conn
                conn.connect()
                conn.login()
                isConnected = true
                ChatManager.getInstanceFor(conn).addIncomingListener { _, message, _ ->
                    val body = message.body ?: return@addIncomingListener
                    log("RX: $body")
                    when {
                        body.startsWith("ACCEPT:") -> onAccept?.invoke()
                        body.startsWith("PROXY_RESP:") -> {
                            try { onProxyResp?.invoke(JSONObject(body.removePrefix("PROXY_RESP:").trim())) } catch(e: Exception){ log("ERR parse: $e") }
                        }
                    }
                }
                onConnected()
            } catch(e: Exception){ isConnected = false; onError(e.toString()) }
        }.start()
    }
    fun reconnect(onReconnected: () -> Unit){
        if(lastNumero.isEmpty() || lastToken.isEmpty()) return
        log("RECONECTANDO después de modo avión...")
        try { connection?.disconnect() } catch(e: Exception){}
        isConnected = false
        connect(lastNumero, lastToken, {
            log("RECONECTADO, mandando CALL de nuevo...")
            sendCall()
            TodusDownloadManager.resumeAll()
            onReconnected()
        }, { e -> log("Error reconectar: $e") })
    }
    fun sendCall(){ sendToServer("CALL:12345") }
    fun sendProxy(id: String, url: String, range: String? = null){
        val obj = JSONObject(); obj.put("id", id); obj.put("url", url); obj.put("method", "GET")
        if(range != null){ val h = JSONObject(); h.put("Range", range); obj.put("headers", h) }
        val msg = "PROXY: $obj"; log("TX: $msg"); sendToServer(msg)
    }
    private fun sendToServer(text: String){
        Thread { try { val c = connection ?: return@Thread; ChatManager.getInstanceFor(c).chatWith(JidCreate.entityBareFrom(SERVER_JID)).send(text) } catch(e: Exception){ log("ERR send: $e") } }.start()
    }
}
