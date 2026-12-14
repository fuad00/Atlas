package app.atlas.settings

import android.content.Context
import android.provider.Settings

fun Context.read(ns: String, key: String): String? =
    runCatching {
            when (ns) {
                "system" -> Settings.System.getString(contentResolver, key)
                "secure" -> Settings.Secure.getString(contentResolver, key)
                "global" -> Settings.Global.getString(contentResolver, key)
                else -> null
            }
        }
        .getOrNull()

fun Context.load(): List<Item> {
    val words = Words { id, args -> if (args.isEmpty()) getString(id) else getString(id, *args) }
    val map = linkedMapOf<String, Item>()
    val cache =
        synchronized(revision) {
            runCatching { snapshotFile().readFully().decodeToString() }.getOrDefault("")
        }
    for (line in cache.lineSequence().filter { '\t' in it }) {
        val id = line.substringBefore('\t')
        map[id] =
            Item(
                words,
                id.substringBefore('/'),
                id.substringAfter('/'),
                line.substringAfter('\t'),
                true,
            )
    }
    fun add(ns: String, k: String, v: String) {
        val id = "$ns/$k"
        if (map[id]?.value != safeValue(k, v) || map[id]?.snapshot != false)
            map[id] = Item(words, ns, k, safeValue(k, v))
    }
    for (ns in tables) {
        val uri =
            when (ns) {
                "system" -> Settings.System.CONTENT_URI
                "secure" -> Settings.Secure.CONTENT_URI
                else -> Settings.Global.CONTENT_URI
            }
        runCatching {
            contentResolver.query(uri, arrayOf("name", "value"), null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    val k = c.getString(0) ?: continue
                    val v = c.getString(1) ?: continue
                    add(ns, k, v)
                }
            }
        }
        for (k in labels.keys) read(ns, k)?.let { value ->
            // Some framework aliases are forwarded to a different table.
            if (cache.isEmpty() || "$ns/$k" in map) add(ns, k, value)
        }
    }
    return map.values.sortedWith(
        compareBy<Item>({ it.choices.isEmpty() }, { it.label.isEmpty() }, { it.title })
    )
}
