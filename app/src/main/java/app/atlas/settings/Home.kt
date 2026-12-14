@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package app.atlas.settings

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*

val names = listOf("System", "Secure", "Global", "DeviceConfig", "Getprop")

@Composable
fun Home(s: Store) {
    val res = LocalResources.current
    val scopes =
        listOf(
            res.getString(R.string.all),
            res.getString(R.string.editable),
            res.getString(R.string.favorites),
            res.getString(R.string.explained),
            res.getString(R.string.my_changes),
        )
    var q by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableIntStateOf(0) }
    var ns by rememberSaveable { mutableStateOf("") }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var dialog by rememberSaveable { mutableStateOf("") }
    val state = rememberLazyListState()
    val tabScroll = rememberScrollState()
    val keyboard = LocalSoftwareKeyboardController.current
    fun show(id: String) {
        keyboard?.hide()
        dialog = id
    }
    val host = remember { SnackbarHostState() }
    LaunchedEffect(s.message, dialog) {
        if (dialog.isEmpty() && s.message.isNotBlank()) {
            host.showSnackbar(s.message)
            s.message = ""
        }
    }
    val result =
        remember(s.items, q, cat, ns, tab, s.stars, s.undo) {
            val words = q.forSearch().split(Regex("\\s+")).filter { it.isNotEmpty() }
            s.items.filter { i ->
                (cat == 0 || cat == i.group) &&
                    (ns == "" || ns == i.ns) &&
                    when (tab) {
                        1 -> i.choices.isNotEmpty()
                        2 -> i.id in s.stars
                        3 -> i.label.isNotEmpty()
                        4 -> i.id in s.undo
                        else -> true
                    } &&
                    words.all { it in i.search }
            }
        }
    LaunchedEffect(q, cat, ns, tab) { state.scrollToItem(0) }
    fun reset() {
        q = ""
        ns = ""
        cat = 0
        tab = 0
    }
    LaunchedEffect(tab) { if (tab == 0) tabScroll.scrollTo(0) }
    BackHandler(dialog == "" && (q != "" || ns != "" || cat != 0 || tab != 0)) { reset() }
    Scaffold(snackbarHost = { SnackbarHost(host) }) { pad ->
        Column(
            Modifier.padding(pad)
                .imePadding()
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().height(66.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Glyph("logo", "Atlas", palette.primary)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Atlas",
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp,
                    color = palette.onSurface,
                )
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { show("language") },
                    contentPadding = PaddingValues(4.dp),
                    modifier =
                        Modifier.widthIn(min = 42.dp).semantics {
                            contentDescription = res.getString(R.string.language)
                        },
                ) {
                    Text(
                        res.getString(R.string.language_tag)
                            .substringBefore('-')
                            .uppercase(java.util.Locale.ROOT)
                    )
                }
                Chip(res.getString(R.string.access), false) { show("adb") }
                IconButton(onClick = s::refresh) {
                    Glyph("reload", res.getString(R.string.refresh))
                }
            }
            Text(
                Build.MANUFACTURER.replaceFirstChar { it.uppercase() } +
                    " " +
                    Build.MODEL +
                    "   ·   Android " +
                    Build.VERSION.RELEASE,
                color = palette.onSurfaceVariant,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth()
                    .background(palette.surface, round)
                    .heightIn(min = 56.dp)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Glyph("search", res.getString(R.string.search), palette.onSurfaceVariant)
                BasicTextField(
                    q,
                    { q = it },
                    Modifier.weight(1f).padding(horizontal = 10.dp),
                    singleLine = true,
                    cursorBrush = SolidColor(palette.primary),
                    textStyle = TextStyle(fontSize = 16.sp, color = palette.onSurface),
                    decorationBox = { inner ->
                        Box {
                            if (q.isEmpty())
                                Text(
                                    res.getString(R.string.search_hint),
                                    color = palette.onSurfaceVariant,
                                )
                            inner()
                        }
                    },
                )
                if (q.isNotEmpty())
                    IconButton(onClick = { q = "" }) {
                        Glyph("close", res.getString(R.string.clear))
                    }
                IconButton(onClick = { show("filters") }) {
                    Glyph("filter", res.getString(R.string.filters), palette.primary)
                }
            }
            Row(
                Modifier.horizontalScroll(tabScroll).padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                scopes.forEachIndexed { i, t -> Chip(t, tab == i) { tab = i } }
            }
            Row(
                Modifier.fillMaxWidth().height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    listOf(result.size.toString(), if (cat == 0) "" else res.getString(cat), ns)
                        .filter { it != "" }
                        .joinToString("  ·  "),
                    Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = palette.onSurfaceVariant,
                    fontSize = 14.sp,
                )
                if (ns != "" || cat != 0 || tab != 0 || q != "")
                    TextButton(onClick = { reset() }) { Text(res.getString(R.string.reset)) }
                else
                    TextButton(onClick = { show("filters") }) {
                        Text(res.getString(R.string.categories))
                    }
            }
            if (s.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (result.isEmpty() && !s.busy) {
                Text(
                    if (s.items.isEmpty()) res.getString(R.string.empty_device)
                    else res.getString(R.string.empty),
                    color = palette.onSurface,
                )
                TextButton(onClick = { if (s.items.isEmpty()) show("adb") else reset() }) {
                    Text(
                        if (s.items.isEmpty()) res.getString(R.string.connect_help)
                        else res.getString(R.string.show_all)
                    )
                }
            }
            Surface(shape = round, color = palette.surface) {
                LazyColumn(state = state, modifier = Modifier.fillMaxSize()) {
                    items(result, key = { it.id }) { i ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { show(i.id) }
                                .padding(start = 16.dp, end = 3.dp, top = 14.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    i.title,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 16.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (i.label == "") i.ns else i.key,
                                    color = palette.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                i.format(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color =
                                    if (i.choices.isEmpty()) palette.onSurfaceVariant
                                    else palette.primary,
                                modifier = Modifier.widthIn(max = 88.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val fav = i.id in s.stars
                            IconButton(onClick = { s.star(i.id) }) {
                                Glyph(
                                    if (fav) "fav" else "star",
                                    if (fav) res.getString(R.string.unfavorite)
                                    else res.getString(R.string.favorite),
                                    if (fav) palette.primary
                                    else palette.onSurfaceVariant.copy(alpha = .5f),
                                )
                            }
                        }
                        HorizontalDivider(
                            Modifier.padding(start = 16.dp),
                            color = palette.outlineVariant,
                        )
                    }
                }
            }
        }
    }
    if (dialog != "")
        ModalBottomSheet(
            onDismissRequest = { dialog = "" },
            containerColor = palette.surface,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (dialog) {
                    "filters" -> {
                        Heading(res.getString(R.string.categories))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            (listOf(0) +
                                    s.items
                                        .map { it.group }
                                        .distinct()
                                        .sortedBy { res.getString(it) })
                                .forEach { g ->
                                    Chip(
                                        res.getString(if (g == 0) R.string.all_topics else g),
                                        cat == g,
                                    ) {
                                        cat = g
                                    }
                                }
                        }
                        Heading(res.getString(R.string.source))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Chip(res.getString(R.string.all), ns == "") { ns = "" }
                            sources.forEachIndexed { idx, n ->
                                Chip(names[idx], ns == n) { ns = n }
                            }
                        }
                        Button(onClick = { dialog = "" }, modifier = Modifier.fillMaxWidth()) {
                            Text(res.getString(R.string.show_count, result.size))
                        }
                    }
                    "language" -> LanguagePicker { dialog = "" }
                    "adb" -> Access(s)
                    else ->
                        s.items
                            .firstOrNull { it.id == dialog }
                            ?.let { i -> Details(s, i) { show("adb") } }
                }
                if (s.message != "") Text(s.message, color = palette.primary)
                TextButton(
                    onClick = {
                        dialog = ""
                        s.message = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(res.getString(R.string.close))
                }
            }
        }
}
