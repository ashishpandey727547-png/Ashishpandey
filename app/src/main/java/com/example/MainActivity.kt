package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.BottomNavBar
import com.example.ui.screens.CourseContentScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.LuminaTheme
import com.example.ui.viewmodel.CourseViewModel
import com.example.ui.viewmodel.NavigationTab

class MainActivity : ComponentActivity() {

    private val viewModel: CourseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LuminaTheme {
                LuminaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun LuminaApp(viewModel: CourseViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val courses by viewModel.allCourses.collectAsStateWithLifecycle()
    val currentCourse by viewModel.currentCourse.collectAsStateWithLifecycle()
    val currentLessons by viewModel.currentLessons.collectAsStateWithLifecycle()
    val playingLesson by viewModel.currentPlayingLesson.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val downloadedLessons by viewModel.downloadedLessons.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            BottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { viewModel.selectTab(it) }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)

        when (selectedTab) {
            NavigationTab.HOME -> {
                HomeScreen(
                    courses = courses,
                    viewModel = viewModel,
                    onCourseClicked = { courseId ->
                        viewModel.selectCourse(courseId)
                        viewModel.selectTab(NavigationTab.MY_COURSES)
                    },
                    modifier = modifier
                )
            }

            NavigationTab.MY_COURSES -> {
                CourseContentScreen(
                    course = currentCourse,
                    lessons = currentLessons,
                    playingLesson = playingLesson,
                    playerState = playerState,
                    userMessage = userMessage,
                    viewModel = viewModel,
                    onBackClicked = { viewModel.selectTab(NavigationTab.HOME) },
                    modifier = modifier
                )
            }

            NavigationTab.DOWNLOADS -> {
                DownloadsScreen(
                    downloadedLessons = downloadedLessons,
                    viewModel = viewModel,
                    onPlayLesson = { lesson ->
                        viewModel.selectCourse(lesson.courseId)
                        viewModel.selectLesson(lesson)
                        viewModel.selectTab(NavigationTab.MY_COURSES)
                    },
                    modifier = modifier
                )
            }

            NavigationTab.PROFILE -> {
                ProfileScreen(
                    savedCourses = courses.filter { it.isSaved },
                    viewModel = viewModel,
                    onCourseClicked = { courseId ->
                        viewModel.selectCourse(courseId)
                        viewModel.selectTab(NavigationTab.MY_COURSES)
                    },
                    modifier = modifier
                )
            }
        }
    }
}

