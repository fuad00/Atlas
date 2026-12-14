package app.atlas.settings

import android.content.Context
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

// Only invoked after the user confirms this specific import. No input from settings
// or other applications is ever interpolated into the privileged command.
internal fun Context.readRootSnapshot() {
    val process =
        ProcessBuilder("su", "-c", "set -e; $readCommand")
            .redirectError(ProcessBuilder.Redirect.to(java.io.File("/dev/null")))
            .start()
    val reader = FutureTask {
        process.inputStream.bufferedReader().useLines { lines -> parse(lines) }
    }
    try {
        process.outputStream.close()
        thread(isDaemon = true, name = "Atlas snapshot") { reader.run() }
        check(process.waitFor(45, TimeUnit.SECONDS) && process.exitValue() == 0)
        val data = reader.get(5, TimeUnit.SECONDS)
        check(sources.all { section -> data.keys.any { it.startsWith("$section/") } })
        saveSnapshot(snapshotFile(), data)
    } finally {
        if (process.isAlive) process.destroyForcibly()
        reader.cancel(true)
        process.inputStream.close()
    }
}

@Composable
fun RootAccess(store: Store) {
    var confirm by remember { mutableStateOf(false) }
    HorizontalDivider()
    Text(stringResource(R.string.optional_root), style = MaterialTheme.typography.titleMedium)
    Hint(stringResource(R.string.root_summary))
    OutlinedButton(enabled = !store.readingRoot, onClick = { confirm = true }) {
        Text(stringResource(if (store.readingRoot) R.string.root_reading else R.string.root_action))
    }
    if (confirm)
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.root_confirm)) },
            text = { Text(stringResource(R.string.root_summary)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        store.importRoot()
                    }
                ) {
                    Text(stringResource(R.string.root_allow))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
}
