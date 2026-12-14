package app.atlas.settings

const val readCommand =
    """for n in system secure global; do echo "@@atlas/${'$'}n"; settings list "${'$'}n"; done; echo @@atlas/device_config; device_config list; echo @@atlas/getprop; getprop; echo @@atlas/end"""
const val importCommand =
    "adb shell '($readCommand) | content write --uri content://app.atlas.settings.snapshot/load'"
const val grantCommand =
    "adb shell pm grant app.atlas.settings android.permission.WRITE_SECURE_SETTINGS"

private val number = Regex("-?[0-9]{1,7}(\\.[0-9]{1,8})?|true|false")
private val sensitive =
    Regex(
        "password|token|secret|credential|pin_|_pin|account|serial|android_id|device_id|ssid|address|phone_number|timestamp|history|email|auth_|location_data|clipboard|identifi|imei|imsi|cookie",
        RegexOption.IGNORE_CASE,
    )
private val identifier = Regex("[a-fA-F0-9]{14,}|[0-9]{9,}|@.*\\.")
private val validKey = Regex("[a-zA-Z0-9_.:@,/-]{1,320}")

fun safeValue(k: String, v: String): String =
    when {
        sensitive.containsMatchIn(k) -> "•••"
        v.isEmpty() -> "∅"
        number.matches(v) ||
            v in listOf("JPG", "PNG", "null", "sleep", "stay_awake", "selective_stay_awake") -> v
        else -> "•••"
    }

fun parse(lines: Sequence<String>): Map<String, String> {
    val result = linkedMapOf<String, String>()
    var section = ""
    var hidden = 0
    for (line in lines) {
        if (line.startsWith("@@atlas/")) {
            section = line.substringAfter("/")
            continue
        }
        if (section !in sources) continue
        val prop = section == "getprop"
        val sep = if (prop) "]: [" else "="
        if (sep !in line || prop && !line.startsWith("[")) continue
        var key = line.substringBefore(sep).removePrefix("[")
        if (!validKey.matches(key) || identifier.containsMatchIn(key)) key = "hidden#" + (++hidden)
        val value = line.substringAfter(sep).let { if (prop) it.removeSuffix("]") else it }
        result["$section/$key"] = safeValue(key, value)
    }
    require(
        section == "end" && tables.all { table -> result.keys.any { it.startsWith("$table/") } }
    )
    return result
}
