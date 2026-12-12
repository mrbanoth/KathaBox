package com.example.audio

import android.content.Context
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

data class AudioPlaybackState(
    val currentBook: Book? = null,
    val currentChapter: Chapter? = null,
    val isPlaying: Boolean = false,
    val progressFraction: Float = 0f,
    val elapsedSeconds: Int = 0,
    val totalSeconds: Int = 180,
    val playbackSpeed: Float = 1.0f,
    val isShuffleOn: Boolean = false,
    val isTtsReady: Boolean = false,
    val onChapterFinished: ((String) -> Unit)? = null
)

class AudiobookPlayerManager(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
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

    fun playChapter(book: Book, chapter: Chapter) {
        val totalSecs = chapter.durationSeconds.coerceAtLeast(30)
        _state.update {
            it.copy(
                currentBook = book,
                currentChapter = chapter,
                isPlaying = true,
                progressFraction = 0f,
                elapsedSeconds = 0,
                totalSeconds = totalSecs
            )
        }
        speakText(chapter)
        startTicker()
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
        tts?.stop()
        _state.update { it.copy(isPlaying = false) }
    }

    fun resume() {
        val current = _state.value
        val chapter = current.currentChapter ?: return
        _state.update { it.copy(isPlaying = true) }
        speakText(chapter, startFraction = current.progressFraction)
        startTicker()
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
        if (current.isPlaying && current.currentChapter != null) {
            speakText(current.currentChapter, startFraction = clamped)
        }
    }

    fun setSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        tts?.setSpeechRate(speed)
        val current = _state.value
        if (current.isPlaying && current.currentChapter != null) {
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
                delay((1000L / _state.value.playbackSpeed).toLong().coerceAtLeast(350L))
                val cur = _state.value
                if (!cur.isPlaying) break
                val nextElapsed = cur.elapsedSeconds + 1
                if (nextElapsed >= cur.totalSeconds) {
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
                        } else {
                            pause()
                            _state.update { it.copy(progressFraction = 1f, elapsedSeconds = cur.totalSeconds) }
                        }
                    } else {
                        pause()
                    }
                } else {
                    _state.update {
                        it.copy(
                            elapsedSeconds = nextElapsed,
                            progressFraction = nextElapsed.toFloat() / cur.totalSeconds.coerceAtLeast(1)
                        )
                    }
                }
            }
        }
    }

    fun release() {
        tickerJob?.cancel()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
