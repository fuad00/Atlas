package app.atlas.settings

import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test

class TranslationTest {
    private val resources = File("src/main/res")
    private val files = listOf("strings.xml", "catalog.xml", "access.xml")

    private fun elements(file: File, name: String): List<org.w3c.dom.Node> {
        val factory = DocumentBuilderFactory.newInstance()
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        val nodes = factory.newDocumentBuilder().parse(file).getElementsByTagName(name)
        return List(nodes.length) { nodes.item(it) }
    }

    private fun strings(folder: String, filesToRead: List<String> = files): Map<String, String> {
        val entries =
            filesToRead.flatMap { file -> elements(File(resources, "$folder/$file"), "string") }
        val result =
            entries.associate { it.attributes.getNamedItem("name").nodeValue to it.textContent }
        assertEquals("Duplicate string in $folder", entries.size, result.size)
        return result
    }

    private fun tagFor(folder: String): String {
        if (folder == "values") return "en"
        val suffix = folder.removePrefix("values-")
        return if (suffix.startsWith("b+")) suffix.drop(2).replace('+', '-')
        else suffix.replace("-r", "-")
    }

    private val folders
        get() =
            resources
                .listFiles()
                .orEmpty()
                .filter {
                    it.isDirectory &&
                        it.name.startsWith("values") &&
                        files.any { f -> File(it, f).exists() }
                }
                .map { it.name }

    @Test
    fun everyTranslationIsRegisteredExactlyOnce() {
        val registered =
            elements(File(resources, "xml/locales_config.xml"), "locale").map {
                it.attributes.getNamedItem("android:name").nodeValue
            }
        assertEquals(folders.map(::tagFor).sorted(), registered.sorted())
        assertEquals(registered.size, registered.distinct().size)
        folders.forEach { folder ->
            val tag = tagFor(folder)
            assertEquals(tag, Locale.Builder().setLanguageTag(tag).build().toLanguageTag())
            assertEquals(folder, tag, strings(folder)["language_tag"])
        }
    }

    @Test
    fun translationsMatchKeysAndPlaceholders() {
        val placeholders = Regex("%[0-9]+[$][a-zA-Z]")
        fun tokens(s: String) = placeholders.findAll(s).map { it.value }.sorted().toList()
        files.forEach { file ->
            val en = strings("values", listOf(file))
            folders.forEach { folder ->
                val locale = strings(folder, listOf(file))
                assertEquals("$folder/$file", en.keys, locale.keys)
                en.forEach { (key, value) ->
                    val translated = locale.getValue(key)
                    assertTrue("$folder/$key", translated.isNotBlank())
                    assertEquals("$folder/$key", tokens(value), tokens(translated))
                    if (tokens(value).isNotEmpty()) {
                        val args: List<Any> =
                            tokens(value)
                                .sortedBy { it.substringAfter('%').substringBefore('$').toInt() }
                                .map { if (it.endsWith("d")) 42 else "example" }
                        String.format(Locale.ROOT, translated, *args.toTypedArray())
                    }
                }
            }
        }
    }

    @Test
    fun catalogAndLabelsAgree() {
        val strings = strings("values", listOf("catalog.xml"))
        assertEquals(
            labels.keys.map { "label_$it" }.toSet(),
            strings.keys.filter { it.startsWith("label_") }.toSet(),
        )
        assertEquals(
            details.keys.map { "detail_$it" }.toSet(),
            strings.keys.filter { it.startsWith("detail_") }.toSet(),
        )
        assertTrue(labels.keys.containsAll(details.keys))
    }

    @Test
    fun searchHandlesAccentsAndCyrillic() {
        assertEquals("Ecran".forSearch(), "Écran".forSearch())
        assertEquals("прием".forSearch(), "Приём".forSearch())
    }

    @Test
    fun changingLanguageKeepsTheSameSettingAndChoices() {
        fun sample(folder: String): Item {
            val text = strings(folder)
            val words = Words { id, _ ->
                when (id) {
                    R.string.label_screen_brightness_mode ->
                        text.getValue("label_screen_brightness_mode")
                    R.string.group_display -> text.getValue("group_display")
                    R.string.on_label -> text.getValue("on_label")
                    else -> error("Unexpected resource id $id")
                }
            }
            return Item(words, "system", "screen_brightness_mode", "1")
        }

        val english = sample("values")
        val russian = sample("values-ru")
        assertEquals(english.id, russian.id)
        assertEquals(english.group, russian.group)
        assertEquals(english.choices, russian.choices)
        assertEquals("On", english.format())
        assertEquals("Вкл", russian.format())
        assertTrue("brightness" in english.search)
        assertTrue("яркость" in russian.search)
        assertTrue("screen_brightness_mode" in russian.search)
    }
}
