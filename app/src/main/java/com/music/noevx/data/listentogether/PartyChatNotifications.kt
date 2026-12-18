package com.music.noevx.data.listentogether

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.music.noevx.MainActivity
import com.music.noevx.R

/**
 * The party chat, surfaced like a messaging app: a message from another
 * member becomes a notification with an inline reply, so nobody has to
 * open Settings to answer. The tap opens the party screen directly.
 *
 * This only works while the app is alive in the background (the playback
 * service keeps the party socket up while music plays). There is no
 * server push here: a fully killed app hears nothing until it is opened
 * again, and the welcome resync on reconnect marks history seen rather
 * than notifying for it.
 */
object PartyChatNotifications {

    /**
     * New channel id on purpose: a channel's importance is fixed at
     * creation, so the old DEFAULT channel could never be upgraded to
     * banner. The old channel is deleted in [ensureChannel].
     */
    private const val CHANNEL_ID = "party_chat_high"
    private const val LEGACY_CHANNEL_ID = "party_chat"

    /** Distinct from downloads' (0x8175) and WebDAV uploads' (0x8176). */
    private const val NOTIFICATION_ID = 0x8177

    internal const val REPLY_KEY = "party_chat_reply"

    fun ensureChannel(context: Context) {
        runCatching {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            manager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.party_chat_channel_name),
                    // HIGH so the message peeks as a banner like a messaging
                    // app instead of landing silently in the shade.
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = context.getString(R.string.party_chat_channel_description)
                },
            )
        }
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    /**
     * Posts (or refreshes) the notification for [messages], which must
     * already be filtered to the conversation worth showing. The newest
     * message is the content line; the last few form the style's history.
     * Returns what happened, for the party screen's diagnostic readout.
     */
    fun post(context: Context, code: String, messages: List<PartyChatMessage>, youName: String): String {
        ensureChannel(context)
        if (!canPost(context)) return "skipped(no-permission)"
        val recent = messages.filter { !it.system && it.text.isNotBlank() }.takeLast(5)
        if (recent.isEmpty()) return "skipped(empty)"
        val style = NotificationCompat.MessagingStyle(
            Person.Builder().setName(youName.ifBlank { "You" }).build(),
        )
            .setConversationTitle("Party $code")
            .setGroupConversation(true)
        recent.forEach { message ->
            style.addMessage(
                message.text,
                message.serverMs,
                Person.Builder().setName(message.displayName.ifBlank { "?" }).build(),
            )
        }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = PartyChatLink.ACTION_OPEN
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val replyIntent = Intent(context, PartyChatReplyReceiver::class.java)
        // A reply action's PendingIntent MUST be mutable: the system fills
        // the RemoteInput result into it. IMMUTABLE here made every notify()
        // throw ("PendingIntents attached to actions with remote inputs
        // must be mutable") — the swallowed error behind all the empty
        // shades. The tap action stays IMMUTABLE (it carries no input).
        val replyFlags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
        val replyPending = PendingIntent.getBroadcast(
            context,
            0,
            replyIntent,
            replyFlags,
        )
        val replyAction = NotificationCompat.Action.Builder(
            R.drawable.ic_notification_logo,
            context.getString(R.string.listen_together_chat_reply),
            replyPending,
        ).addRemoteInput(
            RemoteInput.Builder(REPLY_KEY)
                .setLabel(context.getString(R.string.listen_together_chat_hint))
                .build(),
        ).build()
        val latest = recent.last()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_logo)
            .setStyle(style)
            .setContentTitle("Party $code")
            .setContentText("${latest.displayName}: ${latest.text}")
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .addAction(replyAction)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        return runCatching {
            context.getSystemService(NotificationManager::class.java)?.notify(NOTIFICATION_ID, notification)
        }.fold(
            onSuccess = { "posted" },
            onFailure = { "error:${it.message}" },
        )
    }

    fun cancel(context: Context) {
        runCatching {
            context.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
        }
    }
}

/** Sends a notification-shade reply into the party, then clears the reply's spinner. */
class PartyChatReplyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val text = RemoteInput.getResultsFromIntent(intent)
            ?.getCharSequence(PartyChatNotifications.REPLY_KEY)?.toString().orEmpty()
        if (text.isBlank()) return
        // Same failure mode as sending from the chat box: if the socket is
        // down, the frame is dropped rather than queued. The common case —
        // a live party with the service up — sends immediately.
        ListenTogether.ensureConnected()
        ListenTogether.sendChat(text)
        // Do not just cancel: cancelling while the system is still settling
        // the RemoteInput result left the reply field's "sending" spinner
        // stuck even though the message had arrived (qa5). Posting an update
        // that includes the sent message replaces the notification object,
        // which clears the spinner deterministically — the pattern messaging
        // apps use for inline replies. The notification then stays, updated,
        // like a normal conversation.
        val state = ListenTogether.state.value
        val code = state.code
        if (code == null) {
            PartyChatNotifications.cancel(context)
            return
        }
        val you = state.you
        val echo = PartyChatMessage(
            id = -1,
            memberId = you?.memberId.orEmpty(),
            displayName = you?.displayName.orEmpty(),
            text = text,
            serverMs = System.currentTimeMillis(),
        )
        PartyChatNotifications.post(
            context,
            code,
            ListenTogether.chatMessages.value + echo,
            you?.displayName.orEmpty(),
        )
    }
}
