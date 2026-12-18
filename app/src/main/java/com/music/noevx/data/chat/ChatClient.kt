// Chat 1-1 noevx (v1) — klien HTTP ke /api/chats di worker yang sama dengan
// party (ListenTogether.effectiveIdleServerBase).
//
// Identitas = identitas party (ListenTogether.myUserId: hash akun + profil;
// myDisplayName: nickname/profile/akun). BUKAN install ID telemetri —
// server mencatat pasangan party dengan userId party, jadi chat harus memakai
// userId yang sama supaya gerbang "pernah party bareng" cocok. Butuh masuk
// akun, sama seperti party.
//
// Transport v1: polling biasa (GET messages tiap beberapa detik saat layar
// chat terbuka). Tanpa WebSocket, tanpa push — pesan baru hanya terlihat saat
// app dibuka. Batas server: teks maks 500 karakter, 10 kirim/menit.
package com.music.noevx.data.chat

import android.content.Context
import com.music.noevx.data.listentogether.ApiError
import com.music.noevx.data.listentogether.ListenTogether
import com.music.noevx.data.listentogether.PartyTrack
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import java.util.concurrent.TimeUnit
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class ChatException(val code: String, message: String) : Exception(message)

@Serializable
private data class ChatOpenRequest(
    val me: String,
    val myName: String,
    val peerId: String,
)

@Serializable
private data class ChatSendRequest(
    val senderId: String,
    val senderName: String,
    val kind: String,
    val text: String? = null,
    val track: PartyTrack? = null,
    val code: String? = null,
)

@Serializable
private data class ChatReactRequest(
    val messageId: String,
    val senderId: String,
    val emoji: String,
)

object ChatClient {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val http = HttpClient(OkHttp) {
        engine {
            config {
                connectTimeout(15, TimeUnit.SECONDS)
                readTimeout(30, TimeUnit.SECONDS)
                retryOnConnectionFailure(true)
            }
        }
        install(ContentNegotiation) { json(json) }
        install(HttpTimeout)
        // Off, supaya 403 "bukan partner party" bisa dibaca dari body dan
        // ditampilkan apa adanya, bukan jadi transport exception.
        expectSuccess = false
    }

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /** userId party (hash akun + profil). Null bila belum masuk akun. */
    fun myId(): String? = ListenTogether.myUserId()

    fun myName(): String = ListenTogether.myDisplayName() ?: ListenTogether.nickname()

    private fun requireId(): String =
        myId() ?: throw ChatException("not_signed_in", "Masuk dulu untuk chat.")

    private fun base(): String = ListenTogether.effectiveIdleServerBase()

    private suspend fun errorOf(res: HttpResponse): ChatException {
        val err = try {
            json.decodeFromString<ApiError>(res.bodyAsText())
        } catch (_: Exception) {
            null
        }
        val code = err?.code?.ifBlank { null } ?: "http_${res.status.value}"
        val msg = err?.message?.ifBlank { null } ?: res.status.description
        return ChatException(code, msg)
    }

    private suspend inline fun <reified T> read(res: HttpResponse): T {
        if (!res.status.isSuccess()) throw errorOf(res)
        return res.body<T>()
    }

    /** Buka (atau buat) chat dengan partner party. 403 bila belum pernah party. */
    suspend fun openChat(peerUserId: String): ChatOpenResponse {
        val res: HttpResponse = http.post("${base()}/api/chats") {
            contentType(ContentType.Application.Json)
            setBody(ChatOpenRequest(me = requireId(), myName = myName(), peerId = peerUserId))
        }
        return read(res)
    }

    /** Daftar chat (partner party + pesan terakhir). */
    suspend fun listChats(): List<ChatInfo> {
        val res: HttpResponse = http.get("${base()}/api/chats") {
            parameter("me", requireId())
        }
        return read<ChatListResponse>(res).chats
    }

    /** Pesan chat sejak [since] (serverMs). Pesan >7 hari sudah disapu server. */
    suspend fun getMessages(chatId: String, since: Long = 0): List<ChatMessage> {
        val res: HttpResponse = http.get("${base()}/api/chats/$chatId/messages") {
            parameter("me", requireId())
            parameter("since", since)
        }
        return read<ChatMessagesResponse>(res).messages
    }

    private suspend fun send(request: ChatSendRequest, chatId: String): ChatMessage {
        val res: HttpResponse = http.post("${base()}/api/chats/$chatId/messages") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return read<ChatSendResponse>(res).message
    }

    suspend fun sendText(chatId: String, text: String): ChatMessage =
        send(
            ChatSendRequest(senderId = requireId(), senderName = myName(), kind = "text", text = text),
            chatId,
        )

    /** Kartu lagu: hanya identitas lagu (videoId + judul + artis + sampul). */
    suspend fun sendSong(chatId: String, track: PartyTrack): ChatMessage =
        send(
            ChatSendRequest(senderId = requireId(), senderName = myName(), kind = "song", track = track),
            chatId,
        )

    /** Kartu ajak Dengar Bareng: [code] kode party yang sudah dibuat. */
    suspend fun sendJam(chatId: String, code: String): ChatMessage =
        send(
            ChatSendRequest(senderId = requireId(), senderName = myName(), kind = "jam", code = code),
            chatId,
        )

    /** Toggle reaksi (emoji sama dikirim lagi = lepas). Hanya 5 emoji party. */
    suspend fun react(chatId: String, messageId: String, emoji: String): Map<String, List<String>> {
        val res: HttpResponse = http.post("${base()}/api/chats/$chatId/reactions") {
            contentType(ContentType.Application.Json)
            setBody(ChatReactRequest(messageId = messageId, senderId = requireId(), emoji = emoji))
        }
        return read<ChatReactResponse>(res).reactions
    }

    /** Daftar chat tidak dibuka dari layar yang tidak punya server. */
    fun hasServer(): Boolean = ListenTogether.hasServer

    val MAX_TEXT_CHARS = 500
    val POLL_INTERVAL_MS = 5_000L
}
