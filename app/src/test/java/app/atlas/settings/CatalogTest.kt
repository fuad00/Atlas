package app.atlas.settings

import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private val words = Words { id, args ->
        when (id) {
            R.string.on_label -> "On"
            R.string.minutes -> args[0].toString() + " min"
            else -> ""
        }
    }
    private val lines =
        listOf(
            "@@atlas/system",
            "screen_off_timeout=300000",
            "other=email@example.com",
            "@@atlas/secure",
            "android_id=12345",
            "@@atlas/global",
            "navigationbar_switch_apps_when_hint_hidden=1",
            "@@atlas/device_config",
            "abc/xyz=true",
            "@@atlas/getprop",
            "[ro.debuggable]: [0]",
            "@@atlas/end",
        )

    @Test
    fun importAllSources() {
        val result = parse(lines.asSequence())
        assertEquals(6, result.size)
        assertEquals("0", result["getprop/ro.debuggable"])
        assertEquals("true", result["device_config/abc/xyz"])
        assertEquals("•••", result["secure/android_id"])
        assertEquals("•••", result["system/other"])
    }

    @Test(expected = IllegalArgumentException::class)
    fun refuseTruncatedImport() {
        parse(lines.dropLast(1).asSequence())
    }

    @Test
    fun optionsRequireNamespaceAndKnownCurrentValue() {
        val key = "navigationbar_switch_apps_when_hint_hidden"
        assertEquals("On", Item(words, "global", key, "1").format())
        assertEquals(2, Item(words, "global", key, "1").choices.size)
        assertTrue(Item(words, "system", key, "1").choices.isEmpty())
        assertTrue(Item(words, "global", key, "-1").choices.isEmpty())
        assertTrue(Item(words, "getprop", key, "1").choices.isEmpty())
        assertTrue(Item(words, "secure", "adb_enabled", "1").choices.isEmpty())
        assertEquals("5 min", Item(words, "system", "screen_off_timeout", "300000").format())
    }

    @Test
    fun onlyDocumentedSettingsHaveEditors() {
        options.forEach { (key, values) ->
            assertTrue(key, key.substringAfter("/") in labels)
            assertTrue(key, key.substringBefore("/") in tables)
            assertTrue(values.all { it.toDoubleOrNull() != null })
        }
        assertTrue(same("1.0", "1"))
        assertFalse(same("0.5", "1"))
    }
}
