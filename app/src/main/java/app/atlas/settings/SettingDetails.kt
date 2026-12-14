package app.atlas.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*

@Composable
fun Details(s: Store, i: Item, access: () -> Unit) {
    val res = LocalResources.current
    var pending by remember(i.id, i.value) { mutableStateOf<String?>(null) }
    Heading(i.title)
    if (i.detail.isNotBlank()) Hint(i.detail)
    Hint(res.getString(i.group) + "   /   " + i.ns)
    androidx.compose.foundation.text.selection.SelectionContainer {
        Text(i.displayKey, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
    }
    Text(
        res.getString(
            R.string.value,
            when (i.value) {
                "•••" -> res.getString(R.string.hidden)
                "∅" -> res.getString(R.string.empty_value)
                else -> i.value
            },
        ),
        fontWeight = FontWeight.Bold,
    )
    Hint(
        if (i.snapshot) res.getString(R.string.snapshot_date, stamp(s.time))
        else res.getString(R.string.last_read)
    )
    if (i.choices.isEmpty()) {
        Hint(res.getString(R.string.read_only))
    } else {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            i.choices.forEach { v ->
                Chip(i.format(v), same(i.value, v)) {
                    s.message = ""
                    pending = v.takeUnless { same(it, i.value) }
                }
            }
        }
        val old = s.undo[i.id]
        if (old != null)
            OutlinedButton(onClick = { pending = old }) {
                Text(res.getString(R.string.restore, i.format(old)))
            }
        if (!s.canWrite(i) || i.snapshot) {
            Hint(res.getString(R.string.manual))
            TextButton(onClick = access) { Text(res.getString(R.string.configure)) }
        }
        pending?.let { v ->
            val applyDirect = s.canWrite(i) && !i.snapshot
            Text(i.format() + "  →  " + i.format(v), fontWeight = FontWeight.Bold)
            if (applyDirect) Hint(res.getString(R.string.undo_hint))
            if (applyDirect)
                Button(onClick = { s.change(i, v) }, enabled = !s.saving) {
                    Text(res.getString(R.string.confirm))
                }
            if (!applyDirect || s.message.isNotEmpty()) {
                Hint(res.getString(R.string.manual_hint))
                val cmd = "adb shell settings"
                Command("$cmd get ${i.ns} ${i.key}")
                Command("$cmd put ${i.ns} ${i.key} $v")
                Hint(res.getString(R.string.restore_command))
                Command("$cmd put ${i.ns} ${i.key} ${i.value}")
            }
        }
    }
}
