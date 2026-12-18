// Chat 1-1 noevx (v1) — model wire, sama persis dengan ChatStore di worker
// (lt-worker/src/chat-store.js). Kartu lagu memakai PartyTrack yang sama
// dengan party (bukan Song): yang dibagikan hanya identitas lagu + tempat,
// audio tetap urusan masing-masing perangkat.
package com.music.noevx.data.chat

import com.music.noevx.data.listentogether.PartyTrack
import kotlinx.serialization.Serializable

/** Satu pesan chat 1-1. kind: "text" | "song" | "jam" (kartu ajak party). */
@Serializable
data class ChatMessage(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val kind: String = "text",
    val text: String? = null,
    val track: PartyTrack? = null,
    /** emoji -> [userId yang bereaksi], bentuk wire yang sama dengan party. */
    val reactions: Map<String, List<String>> = emptyMap(),
    val ts: Long = 0,
)

/** Satu percakapan di daftar chat. */
@Serializable
data class ChatInfo(
    val chatId: String = "",
    val peerId: String = "",
    val peerName: String = "",
    val lastMessage: ChatMessage? = null,
    val lastTs: Long = 0,
)

@Serializable
data class ChatOpenResponse(
    val chatId: String = "",
    val peerName: String = "",
)

@Serializable
data class ChatListResponse(
    val chats: List<ChatInfo> = emptyList(),
)

@Serializable
data class ChatMessagesResponse(
    val messages: List<ChatMessage> = emptyList(),
)

@Serializable
data class ChatSendResponse(
    val message: ChatMessage,
)

@Serializable
data class ChatReactResponse(
    val messageId: String = "",
    val reactions: Map<String, List<String>> = emptyMap(),
)
