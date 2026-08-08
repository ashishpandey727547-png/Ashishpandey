package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LuminaDatabase
import com.example.data.model.CourseEntity
import com.example.data.model.LessonEntity
import com.example.data.model.LessonStatus
import com.example.data.repository.CourseRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NavigationTab {
    HOME,
    MY_COURSES,
    DOWNLOADS,
    PROFILE
}

data class PlayerState(
    val isPlaying: Boolean = false,
    val currentPositionSec: Int = 754, // 12:34
    val playbackSpeed: Float = 1.0f,
    val captionsEnabled: Boolean = false,
    val isFullscreen: Boolean = false
)

class CourseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CourseRepository
    
    private val _selectedTab = MutableStateFlow(NavigationTab.MY_COURSES)
    val selectedTab: StateFlow<NavigationTab> = _selectedTab.asStateFlow()

    private val _selectedCourseId = MutableStateFlow("firestore_101")
    val selectedCourseId: StateFlow<String> = _selectedCourseId.asStateFlow()

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private var playbackJob: Job? = null

    init {
        val database = LuminaDatabase.getDatabase(application)
        repository = CourseRepository(database.courseDao())
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    val allCourses: StateFlow<List<CourseEntity>> = repository.allCourses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentCourse: StateFlow<CourseEntity?> = _selectedCourseId
        .flatMapLatest { id -> repository.getCourseById(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val currentLessons: StateFlow<List<LessonEntity>> = _selectedCourseId
        .flatMapLatest { id -> repository.getLessonsForCourse(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentPlayingLesson: StateFlow<LessonEntity?> = combine(currentLessons, _playerState) { lessons, _ ->
        lessons.find { it.status == LessonStatus.PLAYING.name } ?: lessons.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val downloadedLessons: StateFlow<List<LessonEntity>> = repository.downloadedLessons
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectTab(tab: NavigationTab) {
        _selectedTab.value = tab
    }

    fun selectCourse(courseId: String) {
        _selectedCourseId.value = courseId
    }

    fun togglePlayPause() {
        val nextPlaying = !_playerState.value.isPlaying
        _playerState.value = _playerState.value.copy(isPlaying = nextPlaying)
        if (nextPlaying) {
            startPlaybackTimer()
        } else {
            playbackJob?.cancel()
        }
    }

    fun seekToPosition(positionSec: Int) {
        _playerState.value = _playerState.value.copy(currentPositionSec = positionSec)
    }

    fun toggleCaptions() {
        val nextCaptions = !_playerState.value.captionsEnabled
        _playerState.value = _playerState.value.copy(captionsEnabled = nextCaptions)
        showMessage(if (nextCaptions) "Captions enabled" else "Captions disabled")
    }

    fun cyclePlaybackSpeed() {
        val current = _playerState.value.playbackSpeed
        val nextSpeed = when (current) {
            1.0f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 2.0f
            else -> 1.0f
        }
        _playerState.value = _playerState.value.copy(playbackSpeed = nextSpeed)
        showMessage("Speed set to ${nextSpeed}x")
    }

    fun toggleFullscreen() {
        val nextFullscreen = !_playerState.value.isFullscreen
        _playerState.value = _playerState.value.copy(isFullscreen = nextFullscreen)
    }

    fun selectLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.selectPlayingLesson(lesson.courseId, lesson)
            _playerState.value = _playerState.value.copy(
                currentPositionSec = lesson.lastPositionSeconds,
                isPlaying = true
            )
            startPlaybackTimer()
            showMessage("Now playing: ${lesson.title}")
        }
    }

    fun toggleSaveCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.toggleSaveCourse(course)
            val action = if (course.isSaved) "Removed from" else "Saved to"
            showMessage("$action bookmarks")
        }
    }

    fun toggleDownloadLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.toggleDownloadLesson(lesson)
            val action = if (lesson.isDownloaded) "Deleted download" else "Downloaded lesson"
            showMessage("$action for offline viewing")
        }
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    private fun showMessage(msg: String) {
        _userMessage.value = msg
    }

    private fun startPlaybackTimer() {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            while (_playerState.value.isPlaying) {
                val speed = _playerState.value.playbackSpeed
                val delayMs = (1000 / speed).toLong()
                delay(delayMs)
                val currentLesson = currentPlayingLesson.value
                val maxDuration = currentLesson?.durationSeconds ?: 2700
                val nextPos = _playerState.value.currentPositionSec + 1
                if (nextPos >= maxDuration) {
                    _playerState.value = _playerState.value.copy(isPlaying = false, currentPositionSec = maxDuration)
                    currentLesson?.let { repository.markLessonCompleted(it) }
                    showMessage("Lesson completed!")
                    break
                } else {
                    _playerState.value = _playerState.value.copy(currentPositionSec = nextPos)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
    }
}
