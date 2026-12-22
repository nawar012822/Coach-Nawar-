package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.Locale

private const val TAG = "EgyptianVoiceCoach"
private const val SAMPLE_RATE_HZ = 24000
private const val TTS_TIMEOUT_MS = 22_000L
private const val MAX_CACHE_BYTES = 40L * 1024L * 1024L // 40 MB max cached coaching audio

/**
 * Natural Egyptian Arabic voice coach:
 * 1) Tries Gemini 3.1 Flash TTS (`gemini-3.1-flash-tts-preview`) with local disk caching for
 *    warm, human Egyptian coaching audio (no robotic monotone!).
 * 2) Falls back seamlessly to on-device Android TextToSpeech preferring `ar-EG` neural voices
 *    when offline or if audio synthesis fails.
 */
class EgyptianVoiceCoach(private val context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val cacheDir = File(appContext.cacheDir, "egyptian_tts_cache").apply { mkdirs() }

    @Volatile
    private var activeTrack: AudioTrack? = null

    private var offlineTts: TextToSpeech? = null
    private var offlineReady: Boolean = false

    private fun ensureOfflineTts(onReady: (Boolean) -> Unit) {
        val current = offlineTts
        if (current != null && offlineReady) {
            onReady(true)
            return
        }
        offlineTts = TextToSpeech(appContext) { status ->
            val engine = offlineTts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                val egLocale = Locale.Builder().setLanguage("ar").setRegion("EG").build()
                val resEg = engine.setLanguage(egLocale)
                if (resEg == TextToSpeech.LANG_MISSING_DATA || resEg == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val arLocale = Locale.Builder().setLanguage("ar").build()
                    val resAr = engine.setLanguage(arLocale)
                    if (resAr == TextToSpeech.LANG_MISSING_DATA || resAr == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale.getDefault())
                    }
                }
                // Pick best Egyptian / natural Arabic voice if installed on device
                runCatching {
                    val best = engine.voices
                        ?.filter { it.locale.language == "ar" && !it.isNetworkConnectionRequired }
                        ?.sortedByDescending { v ->
                            var score = 0
                            if (v.locale.country.equals("EG", ignoreCase = true)) score += 100
                            if (v.name.contains("eg", ignoreCase = true)) score += 50
                            score += v.quality
                            score
                        }
                        ?.firstOrNull()
                    if (best != null) engine.voice = best
                }
                engine.setSpeechRate(0.95f)
                engine.setPitch(1.0f)
                offlineReady = true
                onReady(true)
            } else {
                offlineReady = false
                onReady(false)
            }
        }
    }

    suspend fun speak(
        scriptAr: String,
        onStateChanged: (isPlaying: Boolean, statusLabelAr: String?) -> Unit
    ) {
        val cleaned = scriptAr.replace(Regex("[*#`•]+"), " ").replace(Regex("\\s+"), " ").trim()
            .take(650)
        if (cleaned.isBlank()) return

        stop()

        val canUseLive = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (canUseLive) {
            onStateChanged(true, "جاري تجهيز صوت الكوتش المصري...")
            val pcmBytes = try {
                loadOrGenerateGeminiPcm(cleaned)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Gemini TTS failed; falling back to local ar-EG voice", e)
                null
            }

            if (pcmBytes != null && pcmBytes.isNotEmpty()) {
                onStateChanged(true, "صوت مصري طبيعي")
                playPcm(pcmBytes)
                onStateChanged(false, null)
                return
            }
        }

        // Seamless offline fallback prioritizing ar-EG
        onStateChanged(true, "صوت الجهاز (عربي)")
        speakOffline(cleaned) {
            mainHandler.post { onStateChanged(false, null) }
        }
    }

    private fun pruneCacheIfNeeded() {
        runCatching {
            val files = cacheDir.listFiles { f -> f.isFile && f.extension == "pcm" } ?: return
            var total = files.sumOf { it.length() }
            if (total <= MAX_CACHE_BYTES) return
            files.sortedBy { it.lastModified() }.forEach { f ->
                if (total <= MAX_CACHE_BYTES * 0.75) return@forEach
                val len = f.length()
                if (f.delete()) {
                    total -= len
                }
            }
        }
    }

    fun clearAudioCache() {
        runCatching {
            cacheDir.listFiles()?.forEach { it.delete() }
        }
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun loadOrGenerateGeminiPcm(text: String): ByteArray = withContext(Dispatchers.IO) {
        val cacheKey = sha256("v1_eg_$text")
        val cached = File(cacheDir, "$cacheKey.pcm")
        if (cached.exists() && cached.length() > 1000L) {
            return@withContext cached.readBytes()
        }

        val model = Firebase.ai.generativeModel(
            modelName = "gemini-3.1-flash-tts-preview",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(
                    voice = Voice("Charon")
                )
            }
        )

        val prompt = "اقرأ الكلام التالي بصوت مدرب جيم مصري طبيعي وودود وواضح، بلهجة مصرية قاهرية مريحة ومشجعة (بدون أي إضافة أو مقدمات):\n$text"
        val buffer = ByteArrayOutputStream()
        withTimeout(TTS_TIMEOUT_MS) {
            val response = model.generateContent(prompt)
            response.candidates.forEach { candidate ->
                candidate.content.parts.forEach { part ->
                    if (part is InlineDataPart) {
                        buffer.write(part.inlineData)
                    }
                }
            }
        }

        val bytes = buffer.toByteArray()
        if (bytes.isNotEmpty()) {
            runCatching {
                cached.writeBytes(bytes)
                cached.setLastModified(System.currentTimeMillis())
                pruneCacheIfNeeded()
            }
        }
        bytes
    }

    private suspend fun playPcm(pcmBytes: ByteArray) = withContext(Dispatchers.IO) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, pcmBytes.size.coerceAtMost(256 * 1024)))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeTrack = track
        try {
            track.play()
            var offset = 0
            val chunkSize = 4096
            while (offset < pcmBytes.size && activeTrack === track) {
                val len = minOf(chunkSize, pcmBytes.size - offset)
                val written = track.write(pcmBytes, offset, len)
                if (written <= 0) break
                offset += written
            }
            if (activeTrack === track) {
                runCatching { track.stop() }
            }
        } finally {
            if (activeTrack === track) activeTrack = null
            runCatching { track.release() }
        }
    }

    private fun speakOffline(text: String, onDone: () -> Unit) {
        ensureOfflineTts { ready ->
            val engine = offlineTts
            if (!ready || engine == null) {
                onDone()
                return@ensureOfflineTts
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { onDone() }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) { onDone() }
            })
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nawar_coach_${System.currentTimeMillis()}")
        }
    }

    fun stop() {
        val track = activeTrack
        activeTrack = null
        if (track != null) {
            runCatching {
                track.pause()
                track.flush()
                track.stop()
                track.release()
            }
        }
        runCatching { offlineTts?.stop() }
    }

    fun release() {
        stop()
        runCatching {
            offlineTts?.shutdown()
            offlineTts = null
            offlineReady = false
        }
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }
}
