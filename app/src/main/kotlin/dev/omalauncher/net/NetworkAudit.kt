package dev.omalauncher.net

import android.util.Log
import java.io.File
import java.net.URI
import java.time.Instant

internal object NetworkAudit {
    private var file: File? = null
    private const val MAX_BYTES = 524288L

    @Synchronized
    fun initialize(dir: File) {
        file = File(dir, "network-audit.log")
    }

    @Synchronized
    fun record(channel: String, url: String, decision: String) {
        val endpoint = runCatching {
            val u = URI(url)
            if (u.host == null) "invalid" else u.scheme + "://" + u.host + if (u.port == -1) "" else ":" + u.port
        }.getOrDefault("invalid")
        val line = Instant.now().toString() + " " + channel + " " + endpoint + " " + decision
        runCatching { Log.i("OmaNetworkAudit", line) }
        runCatching {
            file?.let {
                if (it.length() >= MAX_BYTES) {
                    val previous = File(it.parentFile, "network-audit.previous.log")
                    previous.delete()
                    if (!it.renameTo(previous)) it.writeText("")
                }
                it.appendText(line + "\n")
            }
        }
    }

    @Synchronized
    fun lines(): List<String> = runCatching {
        file?.takeIf { it.isFile }?.readLines()?.takeLast(500).orEmpty()
    }.getOrDefault(emptyList())
}
