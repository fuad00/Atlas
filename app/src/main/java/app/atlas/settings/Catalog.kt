package app.atlas.settings

val tables = listOf("system", "secure", "global")
val sources = tables + listOf("device_config", "getprop")

private val accents = Regex("\\p{Mn}+")

internal fun String.forSearch(): String =
    java.text.Normalizer.normalize(lowercase(), java.text.Normalizer.Form.NFD).replace(accents, "")

fun interface Words {
    fun text(id: Int, vararg args: Any): String
}

data class Item(
    val words: Words,
    val ns: String,
    val key: String,
    val value: String,
    val snapshot: Boolean = false,
) {
    val id = "$ns/$key"
    val label = if (ns in tables) labels[key]?.let { words.text(it) }.orEmpty() else ""
    val detail = if (ns in tables) details[key]?.let { words.text(it) }.orEmpty() else ""
    val displayKey =
        if (key.startsWith("hidden#") || key.startsWith("Скрытый ключ №"))
            words.text(R.string.hidden_key, key.takeLastWhile { it.isDigit() })
        else key
    val title = label.ifEmpty { displayKey }
    val group =
        groups.entries.firstOrNull { it.value.containsMatchIn(key.lowercase()) }?.key
            ?: R.string.other
    val choices =
        options[id].orEmpty().takeIf { allowed -> allowed.any { same(it, value) } }.orEmpty()
    val search = "$id $label $detail ${words.text(group)}".forSearch()

    fun format(v: String = value) =
        when {
            choices == listOf("0", "1") ->
                words.text(if (same(v, "1")) R.string.on_label else R.string.off_label)
            key == "screen_off_timeout" && v.toIntOrNull() != null ->
                if (v.toInt() >= 60000 && v.toInt() % 60000 == 0)
                    words.text(R.string.minutes, v.toInt() / 60000)
                else words.text(R.string.seconds, v.toInt() / 1000)
            key == "long_press_timeout" -> words.text(R.string.milliseconds, v)
            key.endsWith("_scale") && v.toFloatOrNull() != null -> "$v×"
            else -> v
        }
}
