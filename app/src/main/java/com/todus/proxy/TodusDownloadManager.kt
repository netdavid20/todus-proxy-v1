package com.todus.proxy
import android.content.Context
import android.os.Environment
import android.util.Base64
import android.widget.Toast
import org.json.JSONObject
import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.ConcurrentHashMap
object TodusDownloadManager {
    private val offsets = ConcurrentHashMap<String, Long>()
    private val files = ConcurrentHashMap<String, File>()
    private val activeUrls = mutableListOf<String>()
    fun startDownload(context: Context, url: String, fileName: String) {
        val cleanName = if(fileName.isEmpty()) "descarga_${System.currentTimeMillis()}.bin" else fileName
        val folder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if(!folder.exists()) folder.mkdirs()
        val file = File(folder, cleanName)
        files[url] = file
        if(!activeUrls.contains(url)) activeUrls.add(url)
        val startByte = if(file.exists()) file.length() else 0L
        offsets[url] = startByte
        Toast.makeText(context, "Descargando $cleanName al teléfono...", Toast.LENGTH_LONG).show()
        TodusXmppManager.log("DOWNLOAD START: $cleanName desde byte $startByte")
        requestNextChunk(url, startByte)
    }
    fun resumeAll(){
        for(url in activeUrls){
            val file = files[url] ?: continue
            val where = if(file.exists()) file.length() else 0L
            offsets[url] = where
            TodusXmppManager.log("RESUMIENDO descarga: ${file.name} desde byte $where")
            requestNextChunk(url, where)
        }
    }
    private fun requestNextChunk(url: String, start: Long) {
        val end = start + 800000
        val id = "dl_${System.currentTimeMillis()}_${start}"
        TodusXmppManager.sendProxy(id, url, "bytes=$start-$end")
        pendingDownloads[id] = url
    }
    companion object {
        val pendingDownloads = ConcurrentHashMap<String, String>()
        fun onChunk(json: JSONObject) {
            val id = json.getString("id")
            val url = pendingDownloads[id] ?: return
            val dataB64 = json.optString("data","")
            if(dataB64.isNotEmpty()){
                val bytes = Base64.decode(dataB64, Base64.DEFAULT)
                val file = files[url] ?: return
                val raf = RandomAccessFile(file, "rw")
                val offset = offsets[url] ?: 0L
                raf.seek(offset)
                raf.write(bytes)
                raf.close()
                offsets[url] = offset + bytes.size
            }
            if(json.optBoolean("final", false)){
                pendingDownloads.remove(id)
                TodusXmppManager.log("DOWNLOAD FIN: ${files[url]?.name} guardado en Descargas")
            } else {
                val nextStart = offsets[url] ?: 0L
                val end = nextStart + 800000
                val nid = "dl_${System.currentTimeMillis()}_${nextStart}"
                TodusXmppManager.sendProxy(nid, url, "bytes=$nextStart-$end")
                pendingDownloads[nid] = url
            }
        }
    }
}
