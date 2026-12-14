package app.atlas.settings

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import org.xmlpull.v1.XmlPullParser

private fun Context.preferredTag(): String =
    if (Build.VERSION.SDK_INT >= 33) {
        getSystemService(LocaleManager::class.java)!!
            .applicationLocales[0]
            ?.toLanguageTag()
            .orEmpty()
    } else {
        getSharedPreferences("atlas", 0).getString("language", "").orEmpty()
    }

fun Context.localized(): Context {
    if (Build.VERSION.SDK_INT >= 33) return this
    val tag = preferredTag()
    if (tag.isEmpty()) return this
    return createConfigurationContext(
        Configuration(resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
    )
}

// Read the same registry as Android's per-app language settings, including on API 28–32.
internal fun android.content.res.Resources.supportedLanguages(): List<Pair<String, String>> =
    getXml(R.xml.locales_config).use { xml ->
        buildList {
            while (xml.next() != XmlPullParser.END_DOCUMENT) {
                if (xml.eventType != XmlPullParser.START_TAG || xml.name != "locale") continue
                val tag =
                    xml.getAttributeValue("http://schemas.android.com/apk/res/android", "name")
                val locale = Locale.forLanguageTag(tag)
                add(tag to locale.getDisplayName(locale).replaceFirstChar { it.titlecase(locale) })
            }
        }
    }

@Composable
fun stamp(time: Long): String {
    val locale = Locale.forLanguageTag(stringResource(R.string.language_tag))
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale)
        .format(Date(time))
}

@Composable
fun LanguagePicker(close: () -> Unit) {
    val activity = androidx.activity.compose.LocalActivity.current as MainActivity
    val selected = activity.preferredTag()
    val resources = LocalResources.current
    val languages = remember(resources) { resources.supportedLanguages() }
    Heading(stringResource(R.string.language))
    for ((tag, name) in listOf("" to stringResource(R.string.automatic)) + languages) {
        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                close()
                if (tag == selected) return@TextButton
                activity.store.message = ""
                if (Build.VERSION.SDK_INT >= 33) {
                    activity.getSystemService(LocaleManager::class.java)!!.applicationLocales =
                        LocaleList.forLanguageTags(tag)
                } else {
                    activity
                        .getSharedPreferences("atlas", 0)
                        .edit()
                        .putString("language", tag)
                        .apply()
                    activity.recreate()
                }
            },
        ) {
            Text(if (selected == tag) "✓  $name" else name)
        }
    }
}
