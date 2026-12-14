package app.atlas.settings

import android.content.*
import android.net.Uri
import android.os.*
import android.util.AtomicFile
import java.io.File
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.MutableStateFlow

fun Context.snapshotFile() = AtomicFile(File(noBackupFilesDir, "atlas.tsv"))

val revision = MutableStateFlow(0L)

class Snapshot : ContentProvider() {
    override fun onCreate() = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        check(Binder.getCallingUid() == 2000 && uri.path == "/load" && mode.startsWith("w"))
        val (read, write) = ParcelFileDescriptor.createPipe()
        val target = requireNotNull(context).snapshotFile()
        thread {
            runCatching {
                val values =
                    ParcelFileDescriptor.AutoCloseInputStream(read).bufferedReader().useLines {
                        parse(it)
                    }
                saveSnapshot(target, values)
            }
        }
        return write
    }

    override fun getType(uri: Uri) = "text/plain"

    override fun query(
        u: Uri,
        p: Array<out String>?,
        s: String?,
        a: Array<out String>?,
        o: String?,
    ) = null

    override fun insert(u: Uri, v: ContentValues?) = null

    override fun update(u: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0

    override fun delete(u: Uri, s: String?, a: Array<out String>?) = 0
}

internal fun saveSnapshot(target: AtomicFile, values: Map<String, String>) {
    val bytes = values.entries.joinToString("\n") { it.key + "\t" + it.value }.toByteArray()
    synchronized(revision) {
        val out = target.startWrite()
        try {
            out.write(bytes)
            target.finishWrite(out)
        } catch (e: Exception) {
            target.failWrite(out)
            throw e
        }
        revision.value = System.currentTimeMillis()
    }
}
