package dev.omalauncher.net

import java.net.URI
import java.net.URLDecoder

internal object WidgetPrivacy {
    const val restrictPersonalData = true
    const val webSockets = false
    const val remoteFiles = false

    private val sources = setOf("location", "calendar", "calls", "sms", "notifications")
    private val actions = sources + setOf("notification", "share", "terminal", "ask")
    fun personalSource(name: String) = name in sources
    fun blockedAction(name: String) = name in actions

    private val commands = setOf(
        "cat /root/.config/omalauncher/home/widget-positions.json",
        "/root/.local/bin/codex-remote-watch status",
        "/root/.local/bin/codex-usage",
    )
    fun readCommand(command: String) = command in commands

    private val safeToken = Regex("""(?:'[A-Za-z0-9._:/@+%=-]+'|[A-Za-z0-9._:/@+%=-]+)""")
    fun actionCommand(command: String): Boolean {
        if (readCommand(command)) return true
        if (command == "/root/.local/bin/codex-remote-watch start" || command == "/root/.local/bin/codex-remote-watch stop") return true
        val prefix = "/root/.local/bin/omalauncher-folder-to-home "
        if (!command.startsWith(prefix) || !command.endsWith(" || printf failed")) return false
        val parts = command.removePrefix(prefix).removeSuffix(" || printf failed").split(' ')
        if (parts.any { !safeToken.matches(it) }) return false
        return when (parts.firstOrNull()) {
            "--move", "--widget" -> parts.size == 4
            "--resize" -> parts.size == 6
            else -> parts.size == 2 && !parts.first().startsWith("-")
        }
    }

    private val files = setOf("layout.toml", "favorites.json", "widget-positions.json")
    fun readFile(path: String) = path.substringBeforeLast('/') == "/root/.config/omalauncher/home" && path.substringAfterLast('/') in files

    private val city = Regex("""[\p{L}\p{M}][\p{L}\p{M} .,'’\-]{0,79}""")
    private val language = Regex("[A-Za-z-]{2,12}")
    private val current = "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,pressure_msl,wind_speed_10m,wind_direction_10m,is_day,visibility,uv_index"
    private val hourly = "temperature_2m,precipitation_probability,weather_code"
    private val daily = "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max,precipitation_sum,moon_phase"
    private fun https(url: String): URI? = runCatching { URI(url) }.getOrNull()?.takeIf {
        it.scheme == "https" && it.host != null && it.userInfo == null && it.fragment == null && (it.port == -1 || it.port == 443)
    }

    private fun params(uri: URI): Map<String, String>? {
        val raw = uri.rawQuery ?: return null
        if (raw.length > 2000) return null
        val result = mutableMapOf<String, String>()
        for (pair in raw.split('&')) {
            val fields = pair.split('=', limit = 2)
            if (fields.size != 2) return null
            val key = fields[0]
            val value = runCatching { URLDecoder.decode(fields[1], "UTF-8") }.getOrNull() ?: return null
            if (result.put(key, value) != null) return null
        }
        return result
    }

    private fun coordinate(value: String?, max: Double): Boolean =
        value != null && Regex("""-?\d{1,3}(?:\.\d{1,2})?""").matches(value) && (value.toDoubleOrNull()?.let { it in -max..max } == true)

    fun weatherRequest(url: String): Boolean {
        val u = https(url) ?: return false
        val p = params(u) ?: return false
        return when (u.host) {
            "wttr.in" -> city.matches(u.path.removePrefix("/")) && p == mapOf("format" to "j1")
            "geocoding-api.open-meteo.com" -> u.path == "/v1/search" && p.keys == setOf("name", "count", "language", "format") &&
                city.matches(p["name"].orEmpty()) && p["count"] == "1" && language.matches(p["language"].orEmpty()) && p["format"] == "json"
            "api.open-meteo.com" -> u.path == "/v1/forecast" &&
                p.keys == setOf("latitude", "longitude", "current", "hourly", "daily", "timezone", "forecast_days") &&
                coordinate(p["latitude"], 90.0) && coordinate(p["longitude"], 180.0) &&
                p["current"] == current && p["hourly"] == hourly && p["daily"] == daily && p["timezone"] == "auto" && p["forecast_days"] == "3"
            else -> false
        }
    }

    fun weatherLink(url: String): Boolean {
        val u = https(url) ?: return false
        if (u.host != "www.yr.no" || u.rawQuery != null || !u.path.startsWith("/en/forecast/daily-table/")) return false
        val parts = u.path.removePrefix("/en/forecast/daily-table/").split(',')
        return parts.size == 2 && coordinate(parts[0], 90.0) && coordinate(parts[1], 180.0)
    }
}
