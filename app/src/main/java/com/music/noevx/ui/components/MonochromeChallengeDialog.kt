package com.music.noevx.ui.components

import android.graphics.Color
import android.webkit.JavascriptInterface
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.music.noevx.data.monochrome.MonochromeService
import com.music.noevx.data.monochrome.MonochromeSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Monochrome's browser check, in place.
 *
 * The audio backends now require a playback session earned from a Turnstile
 * check. This renders that same widget — Monochrome's site key, on
 * Monochrome's origin, the way its own challenge page does — and exchanges
 * the token for a session immediately. The token never leaves the exchange;
 * only the session is stored, for about twelve hours.
 */
@Composable
fun MonochromeChallengeDialog(
    onDismiss: () -> Unit,
    onDone: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Quick check before playback") }
    var exchanging by remember { mutableStateOf(false) }
    // The widget lives in a WebView, whose default white background and
    // light Turnstile theme stood out as a white box inside the dark
    // dialog. Match all three layers to the dialog: the page background,
    // the WebView itself, and the widget's own theme.
    val dialogColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val darkTheme = dialogColor.luminance() < 0.5f
    val challengeHtml = remember(dialogColor, darkTheme) {
        challengeHtml(
            backgroundHex = "#%06X".format(dialogColor.toArgb() and 0xFFFFFF),
            darkTheme = darkTheme,
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = dialogColor,
        title = { Text("Monochrome") },
        text = {
            Column {
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(dialogColor),
                    factory = { context ->
                        WebView(context).apply {
                            setBackgroundColor(Color.TRANSPARENT)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            addJavascriptInterface(
                                object {
                                    @JavascriptInterface
                                    fun onToken(token: String) {
                                        if (exchanging) return
                                        exchanging = true
                                        scope.launch {
                                            status = "Verifying…"
                                            val exchanged = withContext(Dispatchers.IO) {
                                                MonochromeService.exchangeSession(token)
                                            }
                                            if (exchanged != null) {
                                                MonochromeSession.save(
                                                    exchanged.first,
                                                    exchanged.second,
                                                )
                                                onDone()
                                            } else {
                                                exchanging = false
                                                status = "Check failed. Close and try again."
                                            }
                                        }
                                    }

                                    @JavascriptInterface
                                    fun onError() {
                                        status = "Check failed. Close and try again."
                                    }
                                },
                                "NoevxChallenge",
                            )
                            loadDataWithBaseURL(
                                "https://monochrome.st/",
                                challengeHtml,
                                "text/html",
                                "utf-8",
                                null,
                            )
                        }
                    },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

/**
 * The same widget Monochrome's challenge page renders, bridged to the app,
 * themed to sit inside the dialog instead of glowing white in it.
 */
private fun challengeHtml(backgroundHex: String, darkTheme: Boolean): String {
    val colorScheme = if (darkTheme) "dark" else "light"
    return """
<!doctype html>
<html><head><meta charset="utf-8" />
<meta name="color-scheme" content="$colorScheme" />
<style>html,body{margin:0;background:$backgroundHex;color-scheme:$colorScheme;overflow:hidden}</style>
</head><body><div id="w"></div>
<script>
window.onTurnstile = () => {
  const id = turnstile.render('#w', {
    sitekey: '0x4AAAAAAGmew3RJQYpSCpQZ',
    appearance: 'interaction-only',
    theme: '$colorScheme',
    callback: (token) => NoevxChallenge.onToken(token),
    'error-callback': () => NoevxChallenge.onError(),
    'timeout-callback': () => turnstile.reset(id),
  });
};
</script>
<script src="https://challenges.cloudflare.com/turnstile/v0/api.js?render=explicit&onload=onTurnstile" async defer></script>
</body></html>
"""
}
