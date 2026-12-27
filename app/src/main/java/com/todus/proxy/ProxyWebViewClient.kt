package com.todus.proxy
import android.util.Base64
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.zip.GZIPInputStream
class ProxyWebViewClient : WebViewClient() {
    private val buffers = ConcurrentHashMap<String, ByteArrayOutputStream>()
    private val metas = ConcurrentHashMap<String, org.json.JSONObject>()
    private val counter = AtomicInteger(1)
    companion object {
        val pending = ConcurrentHashMap<String, CountDownLatch>()
        val pendingData = ConcurrentHashMap<String, ByteArray>()
        val pendingMime = ConcurrentHashMap<String, String>()
    }
    init {
        TodusXmppManager.onProxyResp = { json ->
            val id = json.getString("id")
            if(id.startsWith("dl_")){
                TodusDownloadManager.onChunk(json)
            } else {
                val dataB64 = json.optString("data","")
                if(dataB64.isNotEmpty()){
                    val bytes = Base64.decode(dataB64, Base64.DEFAULT)
                    buffers.getOrPut(id){ ByteArrayOutputStream() }.write(bytes)
                }
                if(json.optInt("chunk",0)==0){ metas[id]=json }
                if(json.optBoolean("final", false)){
                    var data = buffers.remove(id)?.toByteArray() ?: byteArrayOf()
                    val meta = metas.remove(id)
                    if(meta?.optBoolean("gzip", false)==true){
                        try{ data = GZIPInputStream(ByteArrayInputStream(data)).readBytes() }catch(e:Exception){}
                    }
                    val mime = if(json.optBoolean("stream",false)) "video/mp4" else meta?.optJSONObject("headers")?.optString("Content-Type","text/html")?.split(";")?.get(0) ?: "text/html"
                    pendingData[id]=data; pendingMime[id]=mime
                    pending[id]?.countDown()
                }
            }
        }
    }
    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        val url = request.url.toString()
        if(url.startsWith("data:") || url.startsWith("blob:") || url.startsWith("about:")) return null
        val id = counter.getAndIncrement().toString()
        val isVideo = url.contains(".mp4") || url.contains("videoplayback") || url.contains("googlevideo")
        val latch = CountDownLatch(1); pending[id]=latch
        if(isVideo) TodusXmppManager.sendProxy(id, url, "bytes=0-800000") else TodusXmppManager.sendProxy(id, url, null)
        latch.await(30, TimeUnit.SECONDS)
        val data = pendingData.remove(id) ?: return null
        val mime = pendingMime.remove(id) ?: "text/html"
        return WebResourceResponse(mime, "UTF-8", ByteArrayInputStream(data))
    }
}
