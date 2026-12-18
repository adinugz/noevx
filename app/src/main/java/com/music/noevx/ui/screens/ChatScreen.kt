// Chat 1-1 noevx (v1) — daftar percakapan + percakapan dengan partner Dengar
// Bareng. Dibuka sebagai overlay dari MainActivity: daftar chat, atau langsung
// 1-1 bila [peer] diisi ("Kirim pesan" di daftar member party).
//
// v1: teks, kartu lagu (ketuk = putar di noevx), reaksi emoji (5 emoji party),
// Request to Jam (buat party lalu kirim kartu; ketuk kartu = gabung).
// Pesan hilang otomatis setelah 7 hari (server). Polling 5 detik saat layar
// terbuka; tanpa push, tanpa WebSocket.
package com.music.noevx.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.music.noevx.R
import com.music.noevx.data.YtMusicRepository
import com.music.noevx.data.chat.ChatClient
import com.music.noevx.data.chat.ChatException
import com.music.noevx.data.chat.ChatInfo
import com.music.noevx.data.chat.ChatMessage
import com.music.noevx.data.listentogether.ListenTogether
import com.music.noevx.data.listentogether.PartyChatEmojis
import com.music.noevx.data.listentogether.PartyMember
import com.music.noevx.data.listentogether.PartyTrack
import com.music.noevx.data.model.SearchFilter
import com.music.noevx.data.model.SearchResult
import com.music.noevx.data.model.Song
import com.music.noevx.playback.playSongs
import com.music.noevx.playback.rememberMediaController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    peer: PartyMember? = null,
    onBack: () -> Unit,
    /** Dibuka layar party-nya setelah gabung lewat kartu jam (dari tab Anda). */
    onOpenParty: () -> Unit = {},
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = rememberMediaController()

    var chats by remember { mutableStateOf<List<ChatInfo>>(emptyList()) }
    var openChat by remember { mutableStateOf<ChatInfo?>(null) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var lastTs by remember { mutableStateOf(0L) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var showSongPicker by remember { mutableStateOf(false) }
    var reactingTo by remember { mutableStateOf<ChatMessage?>(null) }
    var jamBusy by remember { mutableStateOf(false) }

    fun loadList() {
        scope.launch {
            loading = true
            error = null
            runCatching { ChatClient.listChats() }
                .onSuccess { chats = it }
                .onFailure { error = (it as? ChatException)?.message ?: context.getString(R.string.chat_error_generic) }
            loading = false
        }
    }

    fun loadMessages(chatId: String, since: Long) {
        scope.launch {
            runCatching { ChatClient.getMessages(chatId, since) }
                .onSuccess { fresh ->
                    if (fresh.isNotEmpty()) {
                        messages = (messages + fresh).distinctBy { it.id }.sortedBy { it.ts }
                        lastTs = messages.maxOf { it.ts }
                    }
                }
                .onFailure { /* polling gagal: diam, coba lagi 5 detik berikut */ }
        }
    }

    // Buka langsung 1-1 dari Dengar Bareng; tanpa peer, tampilkan daftar chat.
    LaunchedEffect(peer) {
        if (peer == null) {
            loadList()
        } else {
            loading = true
            error = null
            runCatching { ChatClient.openChat(peer.userId) }
                .onSuccess { opened ->
                    openChat = ChatInfo(chatId = opened.chatId, peerId = peer.userId, peerName = opened.peerName)
                    messages = emptyList()
                    lastTs = 0L
                    loadMessages(opened.chatId, 0L)
                    loading = false
                }
                .onFailure {
                    error = (it as? ChatException)?.message ?: context.getString(R.string.chat_error_generic)
                    loading = false
                }
        }
    }

    // Polling pesan baru selama percakapan terbuka.
    val openChatId = openChat?.chatId
    LaunchedEffect(openChatId) {
        if (openChatId == null) return@LaunchedEffect
        while (true) {
            delay(ChatClient.POLL_INTERVAL_MS)
            loadMessages(openChatId, lastTs)
        }
    }

    fun sendText() {
        val text = input.trim()
        val chatId = openChat?.chatId ?: return
        if (text.isEmpty() || sending) return
        input = ""
        sending = true
        scope.launch {
            runCatching { ChatClient.sendText(chatId, text) }
                .onSuccess { sent ->
                    messages = (messages + sent).distinctBy { it.id }.sortedBy { it.ts }
                    lastTs = maxOf(lastTs, sent.ts)
                }
                .onFailure {
                    input = text
                    Toast.makeText(context, (it as? ChatException)?.message ?: context.getString(R.string.chat_error_generic), Toast.LENGTH_SHORT).show()
                }
            sending = false
        }
    }

    fun sendSong(track: PartyTrack) {
        val chatId = openChat?.chatId ?: return
        showSongPicker = false
        scope.launch {
            runCatching { ChatClient.sendSong(chatId, track) }
                .onSuccess { sent ->
                    messages = (messages + sent).distinctBy { it.id }.sortedBy { it.ts }
                    lastTs = maxOf(lastTs, sent.ts)
                }
                .onFailure {
                    Toast.makeText(context, (it as? ChatException)?.message ?: context.getString(R.string.chat_error_generic), Toast.LENGTH_SHORT).show()
                }
        }
    }

    fun requestJam() {
        val chatId = openChat?.chatId ?: return
        if (jamBusy) return
        jamBusy = true
        scope.launch {
            val result = ListenTogether.createParty()
            result.onSuccess { code ->
                runCatching { ChatClient.sendJam(chatId, code) }
                    .onSuccess { sent ->
                        messages = (messages + sent).distinctBy { it.id }.sortedBy { it.ts }
                        lastTs = maxOf(lastTs, sent.ts)
                    }
                    .onFailure {
                        Toast.makeText(context, (it as? ChatException)?.message ?: context.getString(R.string.chat_error_generic), Toast.LENGTH_SHORT).show()
                    }
            }.onFailure {
                Toast.makeText(context, it.message ?: context.getString(R.string.chat_error_generic), Toast.LENGTH_SHORT).show()
            }
            jamBusy = false
        }
    }

    fun joinJam(code: String) {
        scope.launch {
            ListenTogether.joinParty(code).onSuccess {
                Toast.makeText(context, context.getString(R.string.chat_jam_joined), Toast.LENGTH_SHORT).show()
                onOpenParty()
                onBack()
            }.onFailure {
                Toast.makeText(context, it.message ?: context.getString(R.string.chat_error_generic), Toast.LENGTH_SHORT).show()
            }
        }
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        // contentPadding = clearance halaman ini (status bar di atas, nav bar
        // kaca di bawah). Tanpa ini komposer ketutup nav bar dan header
        // ketiban status bar — persis yang ketangkep di QA.
        Column(Modifier.fillMaxSize().padding(contentPadding).imePadding()) {
            // Judul besar di dalam halaman, standar yang sama dengan
            // Dengar Bareng; tombol kembali dari top bar aplikasi.
            Text(
                text = openChat?.peerName?.ifBlank { null }
                    ?: stringResource(R.string.chat_title),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 14.dp),
            )
            if (openChat != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = ::requestJam, enabled = !jamBusy) {
                        Text(stringResource(R.string.chat_request_jam))
                    }
                }
            }

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.chat_loading), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (error != null && openChat == null && chats.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(error!!, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(24.dp))
                }
            } else if (openChat == null) {
                // Daftar percakapan.
                if (chats.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                            Text(stringResource(R.string.chat_no_chats), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                stringResource(R.string.chat_no_chats_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
                        items(chats, key = { it.chatId }) { chat ->
                            ChatListRow(chat = chat, onClick = {
                                openChat = chat
                                messages = emptyList()
                                lastTs = 0L
                                loadMessages(chat.chatId, 0L)
                            })
                        }
                    }
                }
            } else if (showSongPicker) {
                SongPicker(
                    onPick = ::sendSong,
                    onClose = { showSongPicker = false },
                )
            } else {
                // Percakapan.
                ChatMessageList(
                    modifier = Modifier.weight(1f),
                    messages = messages,
                    myId = ChatClient.myId().orEmpty(),
                    reactingTo = reactingTo,
                    onLongPress = { reactingTo = it },
                    onReact = { message, emoji ->
                        reactingTo = null
                        scope.launch {
                            runCatching { ChatClient.react(openChat!!.chatId, message.id, emoji) }
                                .onSuccess { reactions ->
                                    messages = messages.map { if (it.id == message.id) it.copy(reactions = reactions) else it }
                                }
                                .onFailure {
                                    Toast.makeText(context, (it as? ChatException)?.message ?: context.getString(R.string.chat_error_generic), Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    onPlaySong = { track ->
                        val c = controller ?: return@ChatMessageList
                        scope.launch {
                            runCatching {
                                c.playSongs(listOf(Song(videoId = track.videoId, title = track.title, artist = track.artist, thumbnailUrl = track.thumbnailUrl)), 0)
                            }
                        }
                    },
                    onJoinJam = ::joinJam,
                )
                // Komposer.
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { showSongPicker = true }) {
                        Icon(Icons.Default.MusicNote, contentDescription = stringResource(R.string.chat_attach_song))
                    }
                    OutlinedTextField(
                        value = input,
                        onValueChange = { if (it.length <= ChatClient.MAX_TEXT_CHARS) input = it },
                        placeholder = { Text(stringResource(R.string.chat_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendText() }),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    TextButton(onClick = ::sendText, enabled = input.isNotBlank() && !sending) {
                        Text(stringResource(R.string.chat_send))
                    }
                }
                Text(
                    text = stringResource(R.string.chat_expires_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatListRow(chat: ChatInfo, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = chat.peerName.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(chat.peerName, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val last = chat.lastMessage
            if (last != null) {
                Text(
                    text = when (last.kind) {
                        "song" -> "♪ ${last.track?.title.orEmpty()}"
                        "jam" -> "♪ ${last.senderName}"
                        else -> last.text.orEmpty()
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ChatMessageList(
    modifier: Modifier = Modifier,
    messages: List<ChatMessage>,
    myId: String,
    reactingTo: ChatMessage?,
    onLongPress: (ChatMessage) -> Unit,
    onReact: (ChatMessage, String) -> Unit,
    onPlaySong: (PartyTrack) -> Unit,
    onJoinJam: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(messages, key = { it.id }) { message ->
            val mine = message.senderId == myId
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
            ) {
                if (!mine) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (mine) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                        )
                        .combinedClickable(
                            onClick = {
                                if (message.kind == "song") message.track?.let(onPlaySong)
                                if (message.kind == "jam") message.text?.let(onJoinJam)
                            },
                            onLongClick = { if (message.kind != "jam") onLongPress(message) },
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    when (message.kind) {
                        "song" -> {
                            val track = message.track
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (track?.thumbnailUrl != null) {
                                    AsyncImage(
                                        model = track.thumbnailUrl,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                }
                                Column {
                                    Text(track?.title.orEmpty(), style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track?.artist.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(stringResource(R.string.chat_play), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        "jam" -> {
                            Column {
                                Text(stringResource(R.string.chat_jam_title), style = MaterialTheme.typography.bodyLarge)
                                Text(stringResource(R.string.chat_jam_join), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        else -> {
                            Text(message.text.orEmpty(), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val grouped = message.reactions.filterValues { it.isNotEmpty() }
                    if (grouped.isNotEmpty()) {
                        Text(
                            text = grouped.entries.joinToString(" ") { (emoji, who) -> "$emoji ${who.size}" },
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = timeFormat.format(Date(message.ts)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (reactingTo?.id == message.id) {
                    Row(modifier = Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        PartyChatEmojis.forEach { emoji ->
                            TextButton(onClick = { onReact(message, emoji) }) { Text(emoji) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongPicker(
    onPick: (PartyTrack) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Song>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }

    fun search() {
        val q = query.trim()
        if (q.isEmpty()) return
        searching = true
        scope.launch {
            val found = YtMusicRepository.search(q, SearchFilter.SONGS).getOrNull()
                ?.filterIsInstance<SearchResult.Track>()?.map { it.song }
                .orEmpty()
            results = found
            searching = false
            if (found.isEmpty()) {
                Toast.makeText(context, context.getString(R.string.chat_song_not_found, q), Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.chat_search_song_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { search() }),
                trailingIcon = { IconButton(onClick = ::search) { Icon(Icons.Default.Search, contentDescription = null) } },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
            )
            TextButton(onClick = onClose) { Text(stringResource(R.string.chat_cancel)) }
        }
        if (searching) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.chat_loading), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(results, key = { it.videoId }) { song ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            onPick(PartyTrack(videoId = song.videoId, title = song.title, artist = song.artist, thumbnailUrl = song.thumbnailUrl))
                        }.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (song.thumbnailUrl != null) {
                            AsyncImage(
                                model = song.thumbnailUrl,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(song.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artist, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
