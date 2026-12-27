package io.github.sammynashed.emran.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sammynashed.emran.data.hadith.HadithId
import io.github.sammynashed.emran.data.hadith.HadithIdBook
import io.github.sammynashed.emran.data.hadith.HadithIdBookmarks
import io.github.sammynashed.emran.data.hadith.HadithIdItem
import io.github.sammynashed.emran.data.hadith.HadithIdState
import io.github.sammynashed.emran.ui.components.ItemActions
import io.github.sammynashed.emran.ui.design.Brand
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.GlassDivider
import io.github.sammynashed.emran.ui.design.GlassIconButton
import io.github.sammynashed.emran.ui.design.GlassSectionLabel
import io.github.sammynashed.emran.ui.design.InnerPage
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.Radius
import io.github.sammynashed.emran.ui.design.ScreenHeader
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.design.glassEntrance
import io.github.sammynashed.emran.ui.design.glassSurface
import io.github.sammynashed.emran.ui.design.pressRow
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Layar Hadis Bahasa Indonesia (bahasa aplikasi "id"): sembilan kitab dengan teks Arab +
 * terjemahan Indonesia dari Hadith API gadingnst (lihat [HadithId]). Kitab diunduh saat
 * diketuk lalu disimpan di HP, sama seperti kitab Inggris/Arab.
 *
 * Satu tema Hafizh Hub/Emran: langit hidup + permukaan kaca (glassSurface),
 * baris pressRow, bentuk Radius, dan animasi Emran — baris/kartu naik
 * berurutan glassEntrance spring, cincin unduhan berputar halus. Tanpa
 * TextField/progress/tombol ikon M3 generik.
 */

private fun shareIdText(context: Context, book: HadithIdBook, item: HadithIdItem) {
    val text = "${item.indonesia}\n\n— ${book.title} no. ${item.number}"
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, "Bagikan hadis").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

private fun copyIdText(context: Context, book: HadithIdBook, item: HadithIdItem) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Hadis", "${item.indonesia}\n\n— ${book.title} no. ${item.number}"))
}

/**
 * Cincin kemajuan kaca: rel tinta tipis, busur aksen langit. Tanpa [fraction]
 * busurnya berputar (mengunduh, ukuran belum diketahui).
 */
@Composable
private fun GlassProgressRing(fraction: Float?, modifier: Modifier = Modifier) {
    val sky = LocalSky.current
    val transition = rememberInfiniteTransition(label = "hadithDownloadSpin")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "hadithDownloadAngle",
    )
    val rotation = if (fraction == null) spin else -90f
    Canvas(modifier.size(24.dp)) {
        val stroke = 3.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(
            color = sky.ink.copy(alpha = 0.16f),
            startAngle = 0f, sweepAngle = 360f, useCenter = false,
            topLeft = Offset(inset, inset), size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
            color = sky.accent,
            startAngle = rotation,
            sweepAngle = if (fraction == null) 110f else 360f * fraction.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = Offset(inset, inset), size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun HadithIdLibraryScreen(
    onBack: () -> Unit,
    onOpenBook: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenSaved: (String, Int) -> Unit,
) {
    InnerPage()
    val context = LocalContext.current
    val sky = LocalSky.current
    val scope = rememberCoroutineScope()
    val states by HadithId.states.collectAsState()
    val bookmarks by HadithIdBookmarks.all.collectAsState()
    var refresh by remember { mutableIntStateOf(0) }
    var confirmDelete by remember { mutableStateOf<HadithIdBook?>(null) }
    LaunchedEffect(Unit) { HadithIdBookmarks.ensureLoaded(context) }

    val rows = remember(states, refresh) { HadithId.books.map { it to HadithId.isDownloaded(context, it.id) } }
    val ready = rows.filter { it.second }.map { it.first }
    val available = rows.filter { !it.second }.map { it.first }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = "Hadis",
            subtitle = "Teks Arab dan terjemahan Indonesia",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = Space.screen),
        )
        LazyColumn(
            Modifier.fillMaxSize(),
            // Padding bawah lega: daftar tidak tertutup mini player/pemutar yang melayang di bawah.
            contentPadding = PaddingValues(start = Space.screen, end = Space.screen, bottom = 168.dp),
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth().glassEntrance(0).heightIn(min = 56.dp)
                        .pressRow(onSearch, corner = Radius.row).padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape)
                            .background(sky.ink.copy(alpha = 0.08f))
                            .border(1.dp, sky.ink.copy(alpha = 0.10f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = sky.accent, modifier = Modifier.size(21.dp))
                    }
                    Text("Cari hadis, atau ketik nomornya", color = sky.ink, fontSize = 18.sp, maxLines = 2)
                }
            }
            if (bookmarks.isNotEmpty()) {
                item { GlassSectionLabel("TERSIMPAN · ${bookmarks.size}") }
                itemsIndexed(bookmarks, key = { _, key -> "bm-$key" }) { index, key ->
                    val bookId = key.substringBefore(':')
                    val number = key.substringAfter(':').toIntOrNull() ?: 0
                    val book = HadithId.book(bookId)
                    Row(
                        Modifier.fillMaxWidth().glassEntrance(minOf(index + 1, 8)).heightIn(min = 56.dp)
                            .pressRow(
                                if (HadithId.isDownloaded(context, bookId)) {
                                    { onOpenSaved(bookId, number) }
                                } else null,
                                corner = Radius.row,
                            )
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = sky.accent, modifier = Modifier.size(21.dp))
                        Text("${book?.title ?: bookId} no. $number", color = sky.ink, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    GlassDivider()
                }
            }
            if (ready.isNotEmpty()) {
                item { GlassSectionLabel("SIAP DIBACA") }
                itemsIndexed(ready, key = { _, book -> "r-${book.id}" }) { index, book ->
                    HadithIdBookRow(
                        book = book,
                        subtitle = "Sudah di HP Anda · bisa dibaca tanpa internet",
                        state = states[book.id] ?: HadithIdState.Idle,
                        downloaded = true,
                        enterIndex = minOf(index + 1, 8),
                        onClick = { onOpenBook(book.id) },
                        onDelete = { confirmDelete = book },
                    )
                }
            }
            if (available.isNotEmpty()) {
                item {
                    Column {
                        GlassSectionLabel("UNDUH KITAB")
                        Text(
                            "Ketuk kitab untuk mengunduhnya sekali, sesudah itu dibaca tanpa internet. " +
                                "Unduhan hanya berjalan saat Anda mengetuk.",
                            color = sky.inkSoft, fontSize = 14.sp, lineHeight = 21.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 6.dp),
                        )
                    }
                }
                itemsIndexed(available, key = { _, book -> "a-${book.id}" }) { index, book ->
                    HadithIdBookRow(
                        book = book,
                        subtitle = "Teks Arab + terjemahan Indonesia",
                        state = states[book.id] ?: HadithIdState.Idle,
                        downloaded = false,
                        enterIndex = minOf(index + 1, 8),
                        onClick = { scope.launch { HadithId.download(context, book); refresh++ } },
                        onDelete = null,
                    )
                }
            }
            item {
                Text(
                    HadithId.CREDIT + ". Kitab yang diunduh tersimpan di HP Anda saja.",
                    color = sky.inkSoft, fontSize = 13.sp, lineHeight = 19.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 18.dp),
                )
            }
        }
    }

    confirmDelete?.let { book ->
        GlassDialog(
            onDismiss = { confirmDelete = null },
            title = "Hapus ${book.title}?",
            subtitle = "Kitab ini dihapus dari HP Anda. Bisa diunduh lagi kapan saja; hadis tersimpan tetap ada.",
            confirmLabel = "Hapus",
            onConfirm = { HadithId.delete(context, book.id); refresh++; confirmDelete = null },
            dismissLabel = "Batal",
        ) { }
    }
}

@Composable
private fun HadithIdBookRow(
    book: HadithIdBook,
    subtitle: String,
    state: HadithIdState,
    downloaded: Boolean,
    enterIndex: Int = 0,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val sky = LocalSky.current
    Column(Modifier.fillMaxWidth().glassEntrance(enterIndex)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp)
                .pressRow(
                    if (state is HadithIdState.Downloading) null else onClick,
                    corner = Radius.row,
                )
                .padding(start = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(book.title, color = sky.ink, fontSize = 19.sp, lineHeight = 25.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                when (state) {
                    is HadithIdState.Downloading -> Text(
                        if (state.fraction >= 0 && state.done > 0) "Mengunduh… ${(state.fraction * 100).toInt()}% (${state.done} hadis)"
                        else if (state.fraction >= 0) "Mengunduh… ${(state.fraction * 100).toInt()}%"
                        else if (state.done > 0) "Mengunduh… ${state.done} hadis"
                        else "Mengunduh…",
                        color = sky.inkSoft, fontSize = 14.sp, lineHeight = 19.sp,
                    )
                    is HadithIdState.Failed -> Text(state.note, color = Brand.lampOrange, fontSize = 14.sp, lineHeight = 19.sp)
                    else -> Text(subtitle, color = sky.inkSoft, fontSize = 14.sp, lineHeight = 19.sp)
                }
            }
            Box(Modifier.size(48.dp), Alignment.Center) {
                when {
                    state is HadithIdState.Downloading ->
                        GlassProgressRing(fraction = if (state.fraction >= 0) state.fraction else null)
                    !downloaded -> Box(
                        Modifier.size(40.dp).clip(CircleShape)
                            .background(sky.ink.copy(alpha = 0.08f))
                            .border(1.dp, sky.ink.copy(alpha = 0.10f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Download, "Unduh", tint = sky.accent, modifier = Modifier.size(21.dp))
                    }
                    onDelete != null -> GlassIconButton(Icons.Default.Delete, "Hapus", onDelete)
                    else -> Unit
                }
            }
        }
        GlassDivider()
    }
}

@Composable
fun HadithIdReaderScreen(bookId: String, focusNumber: Int?, onBack: () -> Unit) {
    InnerPage()
    val context = LocalContext.current
    val sky = LocalSky.current
    val book = remember(bookId) { HadithId.book(bookId) }
    val bookmarks by HadithIdBookmarks.all.collectAsState()
    LaunchedEffect(Unit) { HadithIdBookmarks.ensureLoaded(context) }
    val items by produceState<List<HadithIdItem>?>(null, bookId) { value = HadithId.load(context, bookId) }
    val listState = rememberLazyListState()
    LaunchedEffect(items) {
        val list = items ?: return@LaunchedEffect
        val idx = if (focusNumber == null) -1 else list.indexOfFirst { it.number == focusNumber }
        if (idx >= 0) listState.scrollToItem(idx)
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            title = book?.title ?: "Hadis",
            subtitle = items?.let { "${it.size} hadis · Arab + terjemahan Indonesia" },
            onBack = onBack,
            modifier = Modifier.padding(horizontal = Space.screen),
        )
        val list = items
        when {
            list == null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                GlassProgressRing(fraction = null, modifier = Modifier.size(36.dp))
            }
            list.isEmpty() -> Text(
                "Kitab ini belum diunduh. Kembali ke daftar Hadis, lalu ketuk kitabnya untuk mengunduh.",
                color = sky.inkSoft, fontSize = 15.sp, lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = Space.screen, vertical = 16.dp),
            )
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = Space.screen, end = Space.screen, bottom = 168.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(list, key = { _, item -> item.number }) { index, item ->
                    HadithIdCard(
                        enterIndex = minOf(index, 8),
                        book = book,
                        item = item,
                        bookmarked = "$bookId:${item.number}" in bookmarks,
                        focused = item.number == focusNumber,
                        onToggleBookmark = { HadithIdBookmarks.toggle(context, bookId, item.number) },
                        onCopy = { book?.let { copyIdText(context, it, item) } },
                        onShare = { book?.let { shareIdText(context, it, item) } },
                    )
                }
                item {
                    Text(
                        HadithId.CREDIT,
                        color = sky.inkSoft, fontSize = 13.sp, lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HadithIdCard(
    enterIndex: Int = 0,
    book: HadithIdBook?,
    item: HadithIdItem,
    bookmarked: Boolean,
    focused: Boolean,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
) {
    val sky = LocalSky.current
    Column(
        Modifier.fillMaxWidth().glassEntrance(enterIndex)
            .then(
                if (focused) {
                    Modifier
                        .background(sky.ink.copy(alpha = 0.07f), RoundedCornerShape(Radius.row))
                        .border(1.dp, sky.accent.copy(alpha = 0.45f), RoundedCornerShape(Radius.row))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                } else {
                    Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                },
            ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "No. ${item.number}",
                color = sky.accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, bypassNumerals = true,
            )
            Spacer(Modifier.weight(1f))
            ItemActions(bookmarked = bookmarked, onToggleBookmark = onToggleBookmark, onCopy = onCopy, onShare = onShare)
        }
        if (item.arab.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                item.arab,
                color = sky.ink, fontSize = 21.sp, lineHeight = 36.sp,
                fontFamily = SurahNameFontFamily, textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth(), bypassNumerals = true,
            )
        }
        if (item.indonesia.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                item.indonesia,
                color = sky.ink, fontSize = 17.sp, lineHeight = 27.sp, bypassNumerals = true,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            listOfNotNull(book?.title, "no. ${item.number}").joinToString(" · "),
            color = sky.inkSoft, fontSize = 13.sp, bypassNumerals = true,
        )
        Spacer(Modifier.height(14.dp))
        GlassDivider()
    }
}

@Composable
fun HadithIdSearchScreen(onBack: () -> Unit, onOpen: (String, Int) -> Unit) {
    InnerPage()
    val context = LocalContext.current
    val sky = LocalSky.current
    var query by remember { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<Pair<HadithIdBook, HadithIdItem>>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    val downloaded = remember { HadithId.books.count { HadithId.isDownloaded(context, it.id) } }

    LaunchedEffect(query) {
        val q = query.trim()
        if (q.length < 2 && q.toIntOrNull() == null) {
            hits = emptyList(); searching = false; return@LaunchedEffect
        }
        delay(250)
        searching = true
        hits = HadithId.search(context, q)
        searching = false
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Cari Hadis", onBack = onBack, modifier = Modifier.padding(horizontal = Space.screen))
        // Kolom cari kaca: permukaan glassSurface + tepi tinta tipis, bukan TextField M3.
        Row(
            Modifier.fillMaxWidth().glassEntrance(0)
                .padding(horizontal = Space.screen)
                .glassSurface(Radius.row)
                .border(1.dp, sky.ink.copy(alpha = 0.10f), RoundedCornerShape(Radius.row))
                .heightIn(min = 56.dp)
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Search, contentDescription = null, tint = sky.accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        "Cari kata, atau ketik nomor hadis…",
                        color = sky.inkSoft, fontSize = 15.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = sky.ink, fontSize = 16.sp, lineHeight = 22.sp,
                    ),
                    cursorBrush = SolidColor(sky.accent),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                )
            }
            if (searching) {
                GlassProgressRing(fraction = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
            }
            if (query.isNotEmpty()) {
                GlassIconButton(Icons.Default.Close, "Bersihkan", { query = "" })
            }
        }
        Spacer(Modifier.height(8.dp))
        val status = when {
            downloaded == 0 -> "Belum ada kitab yang diunduh. Unduh dulu kitabnya di daftar Hadis, lalu cari di sini."
            query.isBlank() -> "Mencari di $downloaded kitab yang sudah diunduh."
            query.trim().length < 2 && query.trim().toIntOrNull() == null -> "Ketik minimal dua huruf."
            searching -> "Mencari…"
            hits.isEmpty() -> "Tidak ada hasil. Coba kata lain, atau unduh kitab lain dulu."
            else -> "${hits.size} hasil"
        }
        Text(status, color = sky.inkSoft, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(horizontal = Space.screen))
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = Space.screen, end = Space.screen, top = 8.dp, bottom = 168.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(hits, key = { _, hit -> "${hit.first.id}:${hit.second.number}" }) { index, (book, item) ->
                Column(
                    Modifier.fillMaxWidth().glassEntrance(minOf(index, 8))
                        .pressRow({ onOpen(book.id, item.number) }, corner = Radius.row)
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Text(
                        "${book.title} · no. ${item.number}",
                        color = sky.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, bypassNumerals = true,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        item.indonesia.ifBlank { item.arab },
                        color = sky.inkSoft, fontSize = 16.sp, lineHeight = 24.sp,
                        maxLines = 4, overflow = TextOverflow.Ellipsis, bypassNumerals = true,
                    )
                }
                GlassDivider()
            }
        }
    }
}
