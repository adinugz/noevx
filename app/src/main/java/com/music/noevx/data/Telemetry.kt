package com.music.noevx.data

import android.content.Context
import android.os.Build
import com.music.noevx.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

/**
 * Telemetri aplikasi: masukan pengguna + ping hitung perangkat aktif.
 * Tanpa login, tanpa data pribadi — yang dikirim cuma jenis masukan / pesan
 * (feedback) atau ID acak per install + versi (ping).
 *
 * ID install dibuat sekali di HP ini (UUID acak, SharedPreferences) dan
 * tidak pernah berubah kecuali data aplikasi dihapus — jadi satu HP yang
 * ping berkali-kali tetap terhitung satu perangkat. Satu orang dua HP
 * terhitung dua; itu batas desain anonimnya, dan angkanya dilabeli
 * "perangkat aktif", bukan "orang".
 */
object Telemetry {

    private const val BASE_URL = "https://noevx.noenu.my.id"
    private const val PREFS = "telemetry"
    private const val KEY_INSTALL_ID = "install_id"
    private const val KEY_LAST_PING_MS = "last_ping_ms"
    private const val PING_INTERVAL_MS = 24 * 3600 * 1000L
    private const val CRASH_LOG_FILE = "crash-last.txt"
    private const val CRASH_LOG_MAX_CHARS = 16 * 1024
    private const val JSON_MEDIA_TYPE = "application/json"

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var crashHandlerInstalled = false


    /** ID acak per install; dibuat sekali dan disimpan di HP ini. */
    fun installId(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_INSTALL_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val fresh = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_INSTALL_ID, fresh).apply()
        return fresh
    }

    internal fun deviceLabel(): String = "${Build.MODEL} (Android ${Build.VERSION.RELEASE})"

    /**
     * Pasang penangkap crash: jejak crash terakhir disimpan ke file internal
     * (cuma jejak aplikasi sendiri — nama error + baris kode, tanpa logcat
     * penuh, tanpa data pengguna). File-nya cuma dikirim kalau pengguna
     * mencentang "Lampirkan log crash terakhir" di dialog laporan bug.
     * Handler sebelumnya tetap dipanggil, jadi aplikasi tetap jatuh seperti
     * biasa — tidak ada crash yang ditelan. Jejaknya dilengkapi statistik
     * heap + dump semua thread, supaya log dari aplikasi selengkap dump
     * bawaan HP (OOM darurat sering datang tanpa stack trace).
     */
    fun installCrashHandler(context: Context) {
        if (crashHandlerInstalled) return
        crashHandlerInstalled = true
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // Langkah 1: jejak dasar dulu (kecil, paling mungkin berhasil
            // ditulis walau heap sudah habis).
            runCatching {
                val basic = buildString {
                    append("noevx ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n")
                    append("thread: ${thread.name}\n")
                    val rt = Runtime.getRuntime()
                    append("heap: max=${rt.maxMemory() / 1048576}MB total=${rt.totalMemory() / 1048576}MB free=${rt.freeMemory() / 1048576}MB\n")
                    append(throwable.stackTraceToString())
                }.take(CRASH_LOG_MAX_CHARS / 2)
                context.openFileOutput(CRASH_LOG_FILE, Context.MODE_PRIVATE).use {
                    it.write(basic.toByteArray())
                }
            }
            // Langkah 2: dump semua thread, ditempel di belakang jejak dasar.
            // OOM darurat JVM sering datang tanpa stack trace (tidak bisa
            // alokasi exception), tapi dump ini tetap menunjukkan apa yang
            // tiap thread kerjakan saat crash.
            runCatching {
                val dump = buildString {
                    append("threads:\n")
                    val all = Thread.getAllStackTraces()
                    val ordered = all.entries.sortedByDescending { (t, _) -> if (t === thread) 1 else 0 }
                    for ((t, frames) in ordered) {
                        append("  ${t.name} (${t.state})\n")
                        val limit = if (t === thread) 30 else 8
                        for (frame in frames.take(limit)) append("    at $frame\n")
                    }
                }.take(CRASH_LOG_MAX_CHARS / 2)
                context.openFileOutput(CRASH_LOG_FILE, Context.MODE_APPEND).use {
                    it.write(dump.toByteArray())
                }
            }
            previous?.uncaughtException(thread, throwable)
                ?: android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    /** Jejak crash terakhir, atau null kalau belum pernah crash / sudah dikirim. */
    fun readCrashLog(context: Context): String? = runCatching {
        context.openFileInput(CRASH_LOG_FILE).bufferedReader().use { it.readText() }
            .takeIf { it.isNotBlank() }
    }.getOrNull()

    /** Hapus jejak crash — dipanggil setelah log berhasil terkirim. */
    fun clearCrashLog(context: Context) {
        runCatching { context.deleteFile(CRASH_LOG_FILE) }
    }

    private fun postJson(url: String, body: JsonObject): Int? {
        val request = Request.Builder()
            .url(url)
            .post(body.toString().toRequestBody(JSON_MEDIA_TYPE.toMediaType()))
            .build()
        return Http.client.newCall(request).execute().use { response ->
            val code = response.code
            // Baca habis body-nya supaya koneksinya bisa dipakai ulang.
            response.body?.close()
            code
        }
    }

    /**
     * Ping sekali sehari, dipanggil dari Application.onCreate. Gagal jaringan
     * tidak dicatat sebagai ping — dicoba lagi saat aplikasi dibuka berikutnya.
     * Tidak pernah melempar.
     */
    suspend fun maybePing(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val last = prefs.getLong(KEY_LAST_PING_MS, 0L)
            if (System.currentTimeMillis() - last < PING_INTERVAL_MS) return@runCatching
            val body = buildJsonObject {
                put("id", installId(context))
                put("version", BuildConfig.VERSION_NAME)
                put("versionCode", BuildConfig.VERSION_CODE)
            }
            val code = postJson("$BASE_URL/api/ping", body) ?: return@runCatching
            if (code in 200..299) {
                prefs.edit().putLong(KEY_LAST_PING_MS, System.currentTimeMillis()).apply()
            }
        }
    }

    /**
     * Kirim masukan pengguna. Versi dan perangkat dilampirkan otomatis;
     * [type] harus "saran", "bug", atau "fitur".
     */
}
