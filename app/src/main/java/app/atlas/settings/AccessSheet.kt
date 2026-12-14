package app.atlas.settings

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

@Composable
fun Command(cmd: String) {
    val c = LocalContext.current
    val res = LocalResources.current
    Surface(shape = RoundedCornerShape(14.dp), color = palette.surfaceVariant) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(cmd, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp)
            TextButton(
                onClick = {
                    c.getSystemService(android.content.ClipboardManager::class.java)!!
                        .setPrimaryClip(ClipData.newPlainText("ADB", cmd))
                    android.widget.Toast.makeText(
                            c,
                            res.getString(R.string.copied),
                            android.widget.Toast.LENGTH_SHORT,
                        )
                        .show()
                }
            ) {
                Text(res.getString(R.string.copy))
            }
        }
    }
}

@Composable
fun Access(s: Store) {
    val c = LocalContext.current
    val res = LocalResources.current
    Heading(res.getString(R.string.access_title))
    Hint(res.getString(R.string.access_intro))
    Text(res.getString(R.string.snapshot), fontWeight = FontWeight.Bold)
    if (s.time > 0)
        Hint(
            sources
                .mapIndexed { idx, n -> names[idx] + " " + s.items.count { it.ns == n } }
                .joinToString("  ·  ")
        )
    Hint(
        if (s.time > 0)
            res.getString(R.string.updated, stamp(s.time)) + " " + res.getString(R.string.repeat)
        else res.getString(R.string.import_hint)
    )
    Command(importCommand)
    RootAccess(s)
    if (s.time > 0)
        OutlinedButton(
            onClick = {
                synchronized(revision) { c.snapshotFile().delete() }
                s.refresh()
            }
        ) {
            Text(res.getString(R.string.forget))
        }
    Text(res.getString(R.string.system_access), fontWeight = FontWeight.Bold)
    OutlinedButton(
        onClick = {
            runCatching {
                    c.startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_WRITE_SETTINGS,
                            Uri.parse("package:" + c.packageName),
                        )
                    )
                }
                .onFailure { s.message = res.getString(R.string.special) }
        }
    ) {
        Text(if (s.system) res.getString(R.string.allowed) else res.getString(R.string.request))
    }
    Text(res.getString(R.string.secure_access), fontWeight = FontWeight.Bold)
    Hint(if (s.grant) res.getString(R.string.revoke) else res.getString(R.string.grant))
    Command(if (s.grant) grantCommand.replace("grant", "revoke") else grantCommand)
    Button(onClick = s::refresh) { Text(res.getString(R.string.refresh)) }
}
