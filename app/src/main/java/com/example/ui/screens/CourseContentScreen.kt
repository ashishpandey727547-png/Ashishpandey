package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CourseEntity
import com.example.data.model.LessonEntity
import com.example.data.model.LessonStatus
import com.example.ui.components.VideoPlayerView
import com.example.ui.theme.LuminaOutlineVariant
import com.example.ui.theme.LuminaPrimary
import com.example.ui.theme.LuminaSecondary
import com.example.ui.theme.LuminaSurface
import com.example.ui.theme.LuminaSurfaceHigh
import com.example.ui.viewmodel.CourseViewModel
import com.example.ui.viewmodel.PlayerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseContentScreen(
    course: CourseEntity?,
    lessons: List<LessonEntity>,
    playingLesson: LessonEntity?,
    playerState: PlayerState,
    userMessage: String?,
    viewModel: CourseViewModel,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Course Content",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClicked,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.testTag("more_options_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "More Options",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Toggle Captions") },
                            onClick = {
                                viewModel.toggleCaptions()
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Change Speed (${playerState.playbackSpeed}x)") },
                            onClick = {
                                viewModel.cyclePlaybackSpeed()
                                showMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (course?.isSaved == true) "Remove Bookmark" else "Bookmark Course") },
                            onClick = {
                                course?.let { viewModel.toggleSaveCourse(it) }
                                showMenu = false
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LuminaSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // 1. Video Player Section
            val totalSec = playingLesson?.durationSeconds ?: 2700
            val thumbnail = course?.thumbnailDrawableName ?: "img_firestore_thumb_1786180929612"

            VideoPlayerView(
                playerState = playerState,
                totalDurationSeconds = totalSec,
                thumbnailDrawableName = thumbnail,
                onTogglePlayPause = { viewModel.togglePlayPause() },
                onSeek = { viewModel.seekToPosition(it) },
                onToggleCaptions = { viewModel.toggleCaptions() },
                onCycleSpeed = { viewModel.cyclePlaybackSpeed() },
                onToggleFullscreen = { viewModel.toggleFullscreen() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Lecture Details Header
            val lessonTitle = playingLesson?.title ?: "1. Introduction to Firebase Firestore"
            val moduleTitle = playingLesson?.moduleTitle ?: "Module 1: Getting Started"

            Text(
                text = lessonTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 28.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = moduleTitle,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Save action
                    val isSaved = course?.isSaved == true
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .testTag("save_course_button")
                            .clickable { course?.let { viewModel.toggleSaveCourse(it) } }
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) LuminaPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSaved) "Saved" else "Save",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSaved) LuminaPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Download action
                    val isDownloaded = playingLesson?.isDownloaded == true
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .testTag("download_lesson_button")
                            .clickable { playingLesson?.let { viewModel.toggleDownloadLesson(it) } }
                            .padding(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Filled.Download else Icons.Outlined.Download,
                            contentDescription = "Download",
                            tint = if (isDownloaded) LuminaSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isDownloaded) "Downloaded" else "Download",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDownloaded) LuminaSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Module Completion Card
            val completedCount = lessons.count { it.status == LessonStatus.COMPLETED.name }
            val totalCount = lessons.size.coerceAtLeast(1)
            val completionPercent = ((completedCount.toFloat() / totalCount.toFloat()) * 100).toInt()

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LuminaSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, LuminaOutlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("module_completion_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Module Completion",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "$completionPercent%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuminaPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { completionPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = LuminaPrimary,
                        trackColor = LuminaSurfaceHigh
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 4. Up Next Header
            Text(
                text = "Up Next",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Syllabus List Container
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LuminaSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, LuminaOutlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
                    .testTag("syllabus_list_container")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    lessons.forEachIndexed { index, lesson ->
                        LessonListItem(
                            lesson = lesson,
                            isPlaying = lesson.id == playingLesson?.id,
                            onClick = { viewModel.selectLesson(lesson) }
                        )
                        if (index < lessons.size - 1) {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(LuminaSurfaceHigh)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonListItem(
    lesson: LessonEntity,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val isCompleted = lesson.status == LessonStatus.COMPLETED.name
    val isLocked = lesson.status == LessonStatus.LOCKED.name

    val containerColor = if (isPlaying) LuminaSurfaceHigh else LuminaSurface
    val titleWeight = if (isPlaying) FontWeight.Bold else FontWeight.Normal
    val alpha = if (isCompleted) 0.7f else 1.0f

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("lesson_item_${lesson.lessonIndex}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left edge indicator bar if playing
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(LuminaPrimary)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            // Status Icon
            when {
                isCompleted -> {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Completed",
                        tint = LuminaSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                isPlaying -> {
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = "Playing",
                        tint = LuminaPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                else -> {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.title,
                    fontSize = 14.sp,
                    fontWeight = titleWeight,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = alpha)
                )
                Spacer(modifier = Modifier.height(2.dp))
                val subtext = if (isPlaying) "${lesson.durationText} • Playing" else lesson.durationText
                val subcolor = if (isPlaying) LuminaPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                Text(
                    text = subtext,
                    fontSize = 12.sp,
                    fontWeight = if (isPlaying) FontWeight.Medium else FontWeight.Normal,
                    color = subcolor
                )
            }
        }
    }
}
