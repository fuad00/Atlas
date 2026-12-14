package app.atlas.settings

import android.app.Application
import android.provider.Settings
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest

class Store(val app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("atlas", 0)
    var items by mutableStateOf(listOf<Item>())
    var stars by mutableStateOf(prefs.getStringSet("stars", emptySet()).orEmpty().toSet())
    var undo by mutableStateOf(history())
    var busy by mutableStateOf(true)
    var message by mutableStateOf("")
    var time by mutableLongStateOf(0L)
    var grant by mutableStateOf(false)
    var system by mutableStateOf(false)
    var readingRoot by mutableStateOf(false)

    fun importRoot() {
        if (readingRoot) return
        readingRoot = true
        message = ""
        viewModelScope.launch {
            try {
                val ok =
                    withContext(Dispatchers.IO) { runCatching { app.readRootSnapshot() }.isSuccess }
                message =
                    app.localized().getString(if (ok) R.string.root_done else R.string.root_failure)
            } finally {
                readingRoot = false
            }
        }
    }

    var saving by mutableStateOf(false)
    private var job: Job? = null

    private fun history() =
        prefs.all
            .filterKeys { it.startsWith("undo:") }
            .mapKeys { it.key.removePrefix("undo:") }
            .mapValues { it.value.toString() }

    init {
        viewModelScope.launch { revision.collectLatest { refresh() } }
    }

    fun star(id: String) {
        stars = if (id in stars) stars - id else stars + id
        prefs.edit().putStringSet("stars", stars).apply()
    }

    fun refresh() {
        job?.cancel()
        job =
            viewModelScope.launch {
                busy = true
                grant =
                    app.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") ==
                        android.content.pm.PackageManager.PERMISSION_GRANTED
                system = Settings.System.canWrite(app)
                val local = app.localized()
                val data = withContext(Dispatchers.IO) { runCatching { local.load() } }
                data
                    .onSuccess { items = it }
                    .onFailure { message = local.getString(R.string.load_failed) }
                time = app.snapshotFile().baseFile.lastModified()
                busy = false
            }
    }

    fun canWrite(i: Item) = if (i.ns == "system") system else grant

    fun change(i: Item, new: String) {
        if (saving || !canWrite(i) || i.choices.none { same(it, new) }) return
        saving = true
        viewModelScope.launch {
            val local = app.localized()
            message =
                withContext(Dispatchers.IO) {
                    val before =
                        app.read(i.ns, i.key)
                            ?: return@withContext local.getString(R.string.read_failed)
                    if (!same(before, i.value)) return@withContext local.getString(R.string.stale)
                    val ok =
                        runCatching {
                                when (i.ns) {
                                    "system" ->
                                        Settings.System.putString(app.contentResolver, i.key, new)
                                    "secure" ->
                                        Settings.Secure.putString(app.contentResolver, i.key, new)
                                    "global" ->
                                        Settings.Global.putString(app.contentResolver, i.key, new)
                                    else -> false
                                }
                            }
                            .getOrDefault(false)
                    if (!ok) return@withContext local.getString(R.string.rejected)
                    val key = "undo:" + i.id
                    val original = prefs.getString(key, before)
                    prefs
                        .edit()
                        .apply {
                            if (same(new, original)) remove(key) else putString(key, original)
                        }
                        .commit()
                    delay(180)
                    if (same(app.read(i.ns, i.key), new))
                        local.getString(R.string.verified, i.format(new))
                    else local.getString(R.string.unverified)
                }
            undo = history()
            saving = false
            refresh()
        }
    }
}
