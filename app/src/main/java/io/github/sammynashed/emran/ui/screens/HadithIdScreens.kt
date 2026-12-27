package io.github.sammynashed.emran.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Color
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
import io.github.sammynashed.emran.ui.design.GlassDialog
import io.github.sammynashed.emran.ui.design.GlassDivider
import io.github.sammynashed.emran.ui.design.GlassSectionLabel
import io.github.sammynashed.emran.ui.design.LocalSky
import io.github.sammynashed.emran.ui.design.ScreenHeader
import io.github.sammynashed.emran.ui.design.Space
import io.github.sammynashed.emran.ui.localization.Text
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Layar Hadis Bahasa Indonesia (bahasa aplikasi "id"): sembilan kitab dengan teks Arab +
 * terjemahan Indonesia dari Hadith API gadingnst (lihat [HadithId]). Kitab diunduh saat
 * diketuk lalu disimpan di HP, sama seperti kitab Inggris/Arab. Satu tema Emran.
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

@Composable
fun HadithIdLibraryScreen(
    onBack: () -> Unit,
    onOpenBook: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenSaved: (String, Int) -> Unit,
) {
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
                    Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { onSearch() }.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = sky.ink.copy(alpha = 0.85f), modifier = Modifier.size(23.dp))
                    Text("Cari hadis, atau ketik nomornya", color = sky.ink, fontSize = 18.sp, maxLines = 2)
                }
            }
            if (bookmarks.isNotEmpty()) {
                item { GlassSectionLabel("TERSIMPAN · ${bookmarks.size}") }
                items(bookmarks, key = { "bm-$it" }) { key ->
                    val bookId = key.substringBefore(':')
                    val number = key.substringAfter(':').toIntOrNull() ?: 0
                    val book = HadithId.book(bookId)
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp)
                            .clickable { if (HadithId.isDownloaded(context, bookId)) onOpenSaved(bookId, number) }
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = sky.inkSoft, modifier = Modifier.size(21.dp))
                        Text("${book?.title ?: bookId} no. $number", color = sky.ink, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    GlassDivider()
                }
            }
            if (ready.isNotEmpty()) {
                item { GlassSectionLabel("SIAP DIBACA") }
                items(ready, key = { "r-${it.id}" }) { book ->
                    HadithIdBookRow(
                        book = book,
                        subtitle = "Sudah di HP Anda · bisa dibaca tanpa internet",
                        state = states[book.id] ?: HadithIdState.Idle,
                        downloaded = true,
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
                items(available, key = { "a-${it.id}" }) { book ->
                    HadithIdBookRow(
                        book = book,
                        subtitle = "Teks Arab + terjemahan Indonesia",
                        state = states[book.id] ?: HadithIdState.Idle,
                        downloaded = false,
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
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    val sky = LocalSky.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 68.dp)
                .clickable(enabled = state !is HadithIdState.Downloading) { onClick() }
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
                    is HadithIdState.Failed -> Text(state.note, color = Color(0xFFFF8A80), fontSize = 14.sp, lineHeight = 19.sp)
                    else -> Text(subtitle, color = sky.inkSoft, fontSize = 14.sp, lineHeight = 19.sp)
                }
            }
            Box(Modifier.size(48.dp), Alignment.Center) {
                when {
                    state is HadithIdState.Downloading ->
                        if (state.fraction >= 0) CircularProgressIndicator(
                            progress = { state.fraction }, modifier = Modifier.size(24.dp), strokeWidth = 3.dp, color = sky.ink,
                        ) else CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp, color = sky.ink)
                    !downloaded -> Icon(Icons.Default.Download, "Unduh", tint = sky.ink, modifier = Modifier.size(23.dp))
                    onDelete != null -> IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, "Hapus", tint = sky.inkSoft, modifier = Modifier.size(20.dp))
                    }
                    else -> Unit
                }
            }
        }
        GlassDivider()
    }
}

@Composable
fun HadithIdReaderScreen(bookId: String, focusNumber: Int?, onBack: () -> Unit) {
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
                CircularProgressIndicator(color = sky.ink)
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
                items(list, key = { it.number }) { item ->
                    HadithIdCard(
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
    book: HadithIdBook?,
    item: HadithIdItem,
    bookmarked: Boolean,
    focused: Boolean,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
) {
    val sky = LocalSky.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "No. ${item.number}",
                color = sky.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, bypassNumerals = true,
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
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari kata, atau ketik nomor hadis…", color = sky.inkSoft, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = sky.inkSoft) },
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                    Icon(Icons.Default.Close, contentDescription = "Bersihkan", tint = sky.inkSoft)
                }
            },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = sky.ink.copy(alpha = 0.08f),
                unfocusedContainerColor = sky.ink.copy(alpha = 0.06f),
                focusedTextColor = sky.ink,
                unfocusedTextColor = sky.ink,
                cursorColor = sky.ink,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = Space.screen),
        )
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
            items(hits, key = { "${it.first.id}:${it.second.number}" }) { (book, item) ->
                Column(
                    Modifier.fillMaxWidth().clickable { onOpen(book.id, item.number) }.padding(horizontal = 4.dp, vertical = 10.dp),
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
