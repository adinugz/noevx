package com.music.noevx.data.spotify

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

data class SpotifyPlaybackState(
    val ready: Boolean = false,
    val loginRequired: Boolean = false,
    val trackName: String = "",
    val artistName: String = "",
    val uri: String = "",
    val isPaused: Boolean = true,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val error: String = "",
)

/**
 * Stage 2a+2b: hidden official Spotify Web Player (Widevine) driven through
 * the bundled player-bridge.js. Playback is Spotify's own, so listening
 * history syncs to the signed-in account. Ads on Free play as served.
 */
object SpotifyWebPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val main = Handler(Looper.getMainLooper())
    private var webView: WebView? = null
    private val ids = AtomicInteger(0)
    private val pending = ConcurrentHashMap<Int, (Result<JSONObject?>) -> Unit>()
    private val _state = MutableStateFlow(SpotifyPlaybackState())
    val state: StateFlow<SpotifyPlaybackState> = _state

    private class HostBridge {
        @JavascriptInterface
        fun postMessage(json: String) {
            main.post { onMessage(json) }
        }
    }

    private class NetBridge {
        @JavascriptInterface
        fun postMessage(json: String) { onRelay(json) }
    }

    private val http = OkHttpClient()
    private val relayed = Regex("^https://[a-z0-9-]+(\\.[a-z0-9-]+)*\\.spotify\\.com/(connect-state|track-playback)/v1/|^https://[a-z0-9-]+(\\.[a-z0-9-]+)*\\.spotify\\.com/melody/v1/msg/")

    private fun onRelay(raw: String) {
        val msg = runCatching { JSONObject(raw) }.getOrNull() ?: return
        val id = msg.optInt("id", -1)
        val url = msg.optString("url")
        if (id < 0 || !relayed.containsMatchIn(url)) return
        scope.launch(Dispatchers.IO) {
            val answer = runCatching {
                val method = msg.optString("method", "GET").uppercase()
                val bodyText = if (msg.isNull("body")) null else msg.optString("body")
                val builder = Request.Builder().url(url)
                val headers = msg.optJSONObject("headers")
                headers?.keys()?.forEach { key ->
                    if (!key.equals("x-requested-with", true) &&
                        !key.equals("host", true) && !key.equals("content-length", true)
                    ) builder.header(key, headers.optString(key))
                }
                val body = bodyText?.toRequestBody(
                    (headers?.optString("content-type") ?: "application/json").toMediaTypeOrNull()
                )
                builder.method(method, if (method == "GET" || method == "HEAD") null else body ?: "".toRequestBody(null))
                http.newCall(builder.build()).execute().use { resp ->
                    JSONObject()
                        .put("id", id).put("status", resp.code)
                        .put("body", resp.body?.string().orEmpty())
                }
            }.getOrElse {
                JSONObject().put("id", id).put("status", 0).put("body", "")
                    .put("error", it.message ?: "relay failed")
            }
            main.post {
                webView?.evaluateJavascript(
                    "window.__noevxRelayAnswer && window.__noevxRelayAnswer($answer)", null
                )
            }
        }
    }

    private const val RELAY_SCRIPT = """
        (() => {
          if (window.__noevxRelay) return;
          window.__noevxRelay = true;
          const pending = new Map();
          let seq = 0;
          window.__noevxRelayAnswer = a => {
            const p = pending.get(a.id);
            if (!p) return;
            pending.delete(a.id);
            if (a.status === 0) p.reject(new TypeError(a.error || 'relay failed'));
            else p.resolve(new Response(a.body, { status: a.status }));
          };
          const orig = window.fetch.bind(window);
          const relayed = /^https:\/\/[a-z0-9-]+(\.[a-z0-9-]+)*\.spotify\.com\/(connect-state|track-playback)\/v1\/|melody\/v1\/msg\//;
          window.fetch = async (input, init) => {
            try {
              const req = new Request(input, init);
              if (!relayed.test(req.url) || !window.MyspotiNet) return orig(input, init);
              const headers = {};
              req.headers.forEach((v, k) => { headers[k] = v; });
              const body = ['GET','HEAD'].includes(req.method) ? null : await req.clone().text();
              const id = ++seq;
              return await new Promise((resolve, reject) => {
                pending.set(id, { resolve, reject });
                window.MyspotiNet.postMessage(JSON.stringify(
                  { id, url: req.url, method: req.method, headers, body }));
                setTimeout(() => {
                  if (pending.delete(id)) reject(new TypeError('relay timeout'));
                }, 30000);
              });
            } catch (e) {
              if (e && e.message === 'relay timeout') throw e;
              return orig(input, init);
            }
          };
        })();
    """

    @SuppressLint("SetJavaScriptEnabled")
    fun attach(context: Context): WebView {
        webView?.let { return it }
        val app = context.applicationContext
        val view = WebView(app).apply {
            layoutParams = ViewGroup.LayoutParams(1, 1)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            // Desktop UA: phone UA only offers to open the Spotify app.
            settings.userAgentString =
                "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            addJavascriptInterface(HostBridge(), "MyspotiHost")
            addJavascriptInterface(NetBridge(), "MyspotiNet")
            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    // Protected media (Widevine) only.
                    val wanted = request.resources.filter {
                        it == PermissionRequest.RESOURCE_PROTECTED_MEDIA_ID
                    }.toTypedArray()
                    if (wanted.isNotEmpty()) request.grant(wanted) else request.deny()
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                    if (url.orEmpty().contains("open.spotify.com")) {
                        view.evaluateJavascript(RELAY_SCRIPT, null)
                    }
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest,
                ): Boolean = false

                override fun onPageFinished(view: WebView, url: String?) {
                    val u = url.orEmpty()
                    if (u.contains("accounts.spotify.com")) {
                        _state.value = _state.value.copy(loginRequired = true, ready = false)
                        return
                    }
                    if (u.contains("open.spotify.com")) {
                        _state.value = _state.value.copy(loginRequired = false)
                        view.evaluateJavascript(RELAY_SCRIPT, null)
                        injectBridge(view)
                    }
                }
            }
        }
        webView = view
        view.onResume()
        view.loadUrl("https://open.spotify.com/")
        return view
    }

    fun reload() {
        main.post {
            _state.value = _state.value.copy(ready = false, error = "")
            webView?.loadUrl("https://open.spotify.com/")
        }
    }

    private fun injectBridge(view: WebView) {
        scope.launch(Dispatchers.IO) {
            val script = runCatching {
                view.context.assets.open("bridge/player-bridge.js")
                    .bufferedReader().use { it.readText() }
            }.getOrNull() ?: return@launch
            main.post { view.evaluateJavascript(script, null) }
        }
    }

    private fun onMessage(raw: String) {
        val msg = runCatching { JSONObject(raw) }.getOrNull() ?: return
        when (msg.optString("type")) {
            "ready" -> _state.value = _state.value.copy(ready = true, error = "")
            "error", "jserror" -> _state.value =
                _state.value.copy(error = msg.optString("error").take(300))
            "result" -> {
                val id = msg.optInt("id", -1)
                val waiter = pending.remove(id) ?: return
                if (msg.optBoolean("ok")) {
                    waiter(Result.success(msg.optJSONObject("value")))
                } else {
                    waiter(Result.failure(Exception(msg.optString("error", "bridge error"))))
                }
            }
            "state" -> {
                val s = msg.optJSONObject("state") ?: return
                val track = s.optJSONObject("track")
                val artists = track?.optJSONArray("artists")
                val artist = if (artists != null && artists.length() > 0) {
                    artists.optJSONObject(0)?.optString("name").orEmpty()
                } else ""
                _state.value = _state.value.copy(
                    ready = true,
                    trackName = track?.optString("name").orEmpty(),
                    artistName = artist,
                    uri = track?.optString("uri").orEmpty(),
                    isPaused = s.optBoolean("isPaused", true),
                    isBuffering = s.optBoolean("isBuffering", false),
                    positionMs = s.optLong("positionMs", 0),
                    durationMs = s.optLong("durationMs", track?.optLong("durationMs", 0) ?: 0),
                )
            }
        }
    }

    private suspend fun call(method: String, args: JSONObject = JSONObject()): JSONObject? {
        val view = webView ?: throw IllegalStateException("Spotify player belum siap")
        val id = ids.incrementAndGet()
        val script = "window.Myspoti && window.Myspoti.call($id, ${JSONObject.quote(method)}, $args)"
        return withTimeoutOrNull(30_000) {
            suspendCancellableCoroutine { cont ->
                pending[id] = { result ->
                    if (cont.isActive) {
                        result.fold({ cont.resume(it) }, { cont.resumeWithException(it) })
                    }
                }
                main.post { view.evaluateJavascript(script, null) }
                cont.invokeOnCancellation { pending.remove(id) }
            }
        } ?: throw IllegalStateException("Spotify tidak menjawab ($method)")
    }

    suspend fun playUri(uri: String) {
        val clean = uri.trim()
        val trackUri = when {
            clean.startsWith("spotify:track:") -> clean
            clean.contains("open.spotify.com/track/") ->
                "spotify:track:" + clean.substringAfter("/track/").substringBefore("?").substringBefore("/")
            else -> clean
        }
        call(
            "player.play",
            JSONObject().put("contextUri", trackUri).put("trackUri", trackUri),
        )
    }

    suspend fun pause() { call("player.pause") }
    suspend fun resume() { call("player.resume") }
    suspend fun next() { call("player.next") }
    suspend fun previous() { call("player.previous") }
    suspend fun seekTo(positionMs: Long) {
        call("player.seek", JSONObject().put("positionMs", positionMs))
    }
    suspend fun refreshState() { call("player.state") }
}
