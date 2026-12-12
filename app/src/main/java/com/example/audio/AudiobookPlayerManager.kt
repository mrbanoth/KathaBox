package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.Book
import com.example.data.model.Chapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

enum class AudioEngineMode {
    STREAM_MP3,
    VOICE_TTS
}

data class AudioPlaybackState(
    val currentBook: Book? = null,
    val currentChapter: Chapter? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val engineMode: AudioEngineMode = AudioEngineMode.STREAM_MP3,
    val progressFraction: Float = 0f,
    val elapsedSeconds: Int = 0,
    val totalSeconds: Int = 180,
    val playbackSpeed: Float = 1.0f,
    val isShuffleOn: Boolean = false,
    val isTtsReady: Boolean = false,
    val streamErrorMessage: String? = null
)

class AudiobookPlayerManager(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null
    private var isBookPurchasedCheck: (String) -> Boolean = { false }
    private var onChapterCompletedCallback: (String) -> Unit = {}

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {}
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {}
                })
                _state.update { it.copy(isTtsReady = true) }
            }
        }
    }

    fun bindCallbacks(
        isPurchased: (String) -> Boolean,
        onChapterCompleted: (String) -> Unit
    ) {
        isBookPurchasedCheck = isPurchased
        onChapterCompletedCallback = onChapterCompleted
    }

    fun setEngineMode(mode: AudioEngineMode) {
        val current = _state.value
        if (current.engineMode == mode) return
        val wasPlaying = current.isPlaying
        val book = current.currentBook
        val chapter = current.currentChapter
        stopMediaAndTts()
        _state.update { it.copy(engineMode = mode, isBuffering = false, streamErrorMessage = null) }
        if (wasPlaying && book != null && chapter != null) {
            playChapter(book, chapter)
        }
    }

    fun playChapter(book: Book, chapter: Chapter) {
        stopMediaAndTts()
        val totalSecs = chapter.durationSeconds.coerceAtLeast(30)
        val mode = _state.value.engineMode
        _state.update {
            it.copy(
                currentBook = book,
                currentChapter = chapter,
                isPlaying = true,
                isBuffering = mode == AudioEngineMode.STREAM_MP3 && chapter.audioUrl.startsWith("http"),
                progressFraction = 0f,
                elapsedSeconds = 0,
                totalSeconds = totalSecs,
                streamErrorMessage = null
            )
        }

        if (mode == AudioEngineMode.STREAM_MP3 && chapter.audioUrl.startsWith("http")) {
            startMediaStream(book, chapter)
        } else {
            speakText(chapter)
            startTicker()
        }
    }

    private fun startMediaStream(book: Book, chapter: Chapter) {
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(chapter.audioUrl)
                setOnPreparedListener { preparedMp ->
                    val durationSecs = (preparedMp.duration / 1000).coerceAtLeast(chapter.durationSeconds.coerceAtLeast(30))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        runCatching {
                            preparedMp.playbackParams = preparedMp.playbackParams.setSpeed(_state.value.playbackSpeed)
                        }
                    }
                    preparedMp.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            totalSeconds = durationSecs
                        )
                    }
                    startTicker()
                }
                setOnCompletionListener {
                    onPlaybackReachedEnd()
                }
                setOnErrorListener { _, _, _ ->
                    // Graceful fallback to TTS narration if network stream is unavailable
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            engineMode = AudioEngineMode.VOICE_TTS,
                            streamErrorMessage = "Stream offline — switched to Voice Narration"
                        )
                    }
                    speakText(chapter)
                    startTicker()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    engineMode = AudioEngineMode.VOICE_TTS,
                    streamErrorMessage = "Switched to Voice Narration"
                )
            }
            speakText(chapter)
            startTicker()
        }
    }

    fun togglePlayPause(fallbackBook: Book? = null, fallbackChapter: Chapter? = null) {
        val current = _state.value
        if (current.currentChapter == null && fallbackBook != null && fallbackChapter != null) {
            playChapter(fallbackBook, fallbackChapter)
            return
        }
        if (current.isPlaying) {
            pause()
        } else {
            resume()
        }
    }

    fun pause() {
        tickerJob?.cancel()
        runCatching {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        }
        tts?.stop()
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
    }

    fun resume() {
        val current = _state.value
        val chapter = current.currentChapter ?: return
        if (current.engineMode == AudioEngineMode.STREAM_MP3 && mediaPlayer != null) {
            runCatching {
                mediaPlayer?.start()
                _state.update { it.copy(isPlaying = true) }
                startTicker()
            }.onFailure {
                val book = current.currentBook ?: return@onFailure
                playChapter(book, chapter)
            }
        } else {
            _state.update { it.copy(isPlaying = true) }
            speakText(chapter, startFraction = current.progressFraction)
            startTicker()
        }
    }

    fun seekTo(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        val current = _state.value
        val total = current.totalSeconds.coerceAtLeast(1)
        val newElapsed = (clamped * total).toInt()
        _state.update {
            it.copy(
                progressFraction = clamped,
                elapsedSeconds = newElapsed
            )
        }
        if (current.engineMode == AudioEngineMode.STREAM_MP3 && mediaPlayer != null) {
            runCatching {
                val ms = (clamped * (mediaPlayer?.duration ?: (total * 1000))).toInt()
                mediaPlayer?.seekTo(ms)
            }
        } else if (current.isPlaying && current.currentChapter != null) {
            speakText(current.currentChapter, startFraction = clamped)
        }
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        mp.playbackParams = mp.playbackParams.setSpeed(speed)
                    }
                }
            }
        }
        tts?.setSpeechRate(speed)
        val current = _state.value
        if (current.engineMode == AudioEngineMode.VOICE_TTS && current.isPlaying && current.currentChapter != null) {
            speakText(current.currentChapter, startFraction = current.progressFraction)
        }
    }

    fun toggleShuffle() {
        _state.update { it.copy(isShuffleOn = !it.isShuffleOn) }
    }

    fun skipNext() {
        val current = _state.value
        val book = current.currentBook ?: return
        val chapter = current.currentChapter ?: return
        val unlockedChapters = book.chapters.filter {
            it.isPreviewFree || isBookPurchasedCheck(book.id)
        }
        if (unlockedChapters.isEmpty()) return
        val idx = unlockedChapters.indexOfFirst { it.id == chapter.id }
        val next = if (current.isShuffleOn && unlockedChapters.size > 1) {
            unlockedChapters.filter { it.id != chapter.id }.random()
        } else if (idx in 0 until unlockedChapters.lastIndex) {
            unlockedChapters[idx + 1]
        } else {
            unlockedChapters.first()
        }
        playChapter(book, next)
    }

    fun skipPrevious() {
        val current = _state.value
        val book = current.currentBook ?: return
        val chapter = current.currentChapter ?: return
        if (current.elapsedSeconds > 6) {
            seekTo(0f)
            return
        }
        val unlockedChapters = book.chapters.filter {
            it.isPreviewFree || isBookPurchasedCheck(book.id)
        }
        val idx = unlockedChapters.indexOfFirst { it.id == chapter.id }
        val prev = if (idx > 0) unlockedChapters[idx - 1] else unlockedChapters.firstOrNull() ?: return
        playChapter(book, prev)
    }

    private fun speakText(chapter: Chapter, startFraction: Float = 0f) {
        val engine = tts ?: return
        if (!_state.value.isTtsReady) return
        engine.setSpeechRate(_state.value.playbackSpeed)
        val fullText = "${chapter.title}. ${chapter.contentText}"
        val startIndex = ((fullText.length * startFraction).toInt()).coerceIn(0, (fullText.length - 1).coerceAtLeast(0))
        val slice = fullText.substring(startIndex).take(3500)
        engine.speak(slice, TextToSpeech.QUEUE_FLUSH, null, chapter.id)
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (_state.value.isPlaying) {
                delay(500L)
                val cur = _state.value
                if (!cur.isPlaying) break
                if (cur.engineMode == AudioEngineMode.STREAM_MP3 && mediaPlayer != null) {
                    val mp = mediaPlayer
                    if (mp != null && !cur.isBuffering) {
                        val posSecs = runCatching { mp.currentPosition / 1000 }.getOrDefault(cur.elapsedSeconds)
                        val durSecs = runCatching { (mp.duration / 1000).coerceAtLeast(1) }.getOrDefault(cur.totalSeconds.coerceAtLeast(1))
                        _state.update {
                            it.copy(
                                elapsedSeconds = posSecs,
                                totalSeconds = durSecs,
                                progressFraction = (posSecs.toFloat() / durSecs.toFloat()).coerceIn(0f, 1f)
                            )
                        }
                    }
                } else {
                    delay((500L / cur.playbackSpeed).toLong().coerceAtLeast(250L))
                    val latest = _state.value
                    if (!latest.isPlaying) break
                    val nextElapsed = latest.elapsedSeconds + 1
                    if (nextElapsed >= latest.totalSeconds) {
                        onPlaybackReachedEnd()
                    } else {
                        _state.update {
                            it.copy(
                                elapsedSeconds = nextElapsed,
                                progressFraction = nextElapsed.toFloat() / latest.totalSeconds.coerceAtLeast(1)
                            )
                        }
                    }
                }
            }
        }
    }

    private fun onPlaybackReachedEnd() {
        val cur = _state.value
        cur.currentChapter?.let { onChapterCompletedCallback(it.id) }
        val book = cur.currentBook
        val chapter = cur.currentChapter
        if (book != null && chapter != null) {
            val unlocked = book.chapters.filter {
                it.isPreviewFree || isBookPurchasedCheck(book.id)
            }
            val idx = unlocked.indexOfFirst { it.id == chapter.id }
            if (idx in 0 until unlocked.lastIndex) {
                playChapter(book, unlocked[idx + 1])
                return
            }
        }
        pause()
        _state.update { it.copy(progressFraction = 1f, elapsedSeconds = cur.totalSeconds) }
    }

    private fun stopMediaAndTts() {
        tickerJob?.cancel()
        tts?.stop()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopMediaAndTts()
        tts?.shutdown()
        tts = null
    }
}
