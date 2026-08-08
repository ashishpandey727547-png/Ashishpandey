package com.example.data.repository

import com.example.data.local.CourseDao
import com.example.data.model.CourseEntity
import com.example.data.model.LessonEntity
import com.example.data.model.LessonStatus
import kotlinx.coroutines.flow.Flow

class CourseRepository(private val courseDao: CourseDao) {

    val allCourses: Flow<List<CourseEntity>> = courseDao.getAllCourses()
    val downloadedLessons: Flow<List<LessonEntity>> = courseDao.getDownloadedLessons()

    fun getCourseById(courseId: String): Flow<CourseEntity?> = courseDao.getCourseById(courseId)
    fun getLessonsForCourse(courseId: String): Flow<List<LessonEntity>> = courseDao.getLessonsForCourse(courseId)

    suspend fun seedDatabaseIfEmpty() {
        if (courseDao.getCourseCount() == 0) {
            val courses = listOf(
                CourseEntity(
                    id = "firestore_101",
                    title = "Firebase Firestore: NoSQL Cloud Database",
                    category = "Backend & Cloud",
                    instructor = "Google Cloud Experts",
                    totalDuration = "2h 45m",
                    isSaved = false,
                    thumbnailDrawableName = "img_firestore_thumb_1786180929612"
                ),
                CourseEntity(
                    id = "kotlin_201",
                    title = "Jetpack Compose & Kotlin Coroutines Mastery",
                    category = "Mobile Engineering",
                    instructor = "Android Dev Team",
                    totalDuration = "4h 30m",
                    isSaved = true,
                    thumbnailDrawableName = "img_kotlin_thumb_1786180941086"
                )
            )
            courseDao.insertCourses(courses)

            val firestoreLessons = listOf(
                LessonEntity(
                    courseId = "firestore_101",
                    moduleTitle = "Module 1: Getting Started",
                    lessonIndex = 0,
                    title = "0. Course Overview",
                    durationText = "05:22",
                    durationSeconds = 322,
                    status = LessonStatus.COMPLETED.name,
                    isDownloaded = true,
                    downloadProgress = 1.0f
                ),
                LessonEntity(
                    courseId = "firestore_101",
                    moduleTitle = "Module 1: Getting Started",
                    lessonIndex = 1,
                    title = "1. Introduction to Firebase Firestore",
                    durationText = "45:00",
                    durationSeconds = 2700,
                    status = LessonStatus.PLAYING.name,
                    isDownloaded = false,
                    downloadProgress = 0f,
                    lastPositionSeconds = 754 // 12:34
                ),
                LessonEntity(
                    courseId = "firestore_101",
                    moduleTitle = "Module 1: Getting Started",
                    lessonIndex = 2,
                    title = "2. Setting up your project",
                    durationText = "18:45",
                    durationSeconds = 1125,
                    status = LessonStatus.LOCKED.name
                ),
                LessonEntity(
                    courseId = "firestore_101",
                    moduleTitle = "Module 1: Getting Started",
                    lessonIndex = 3,
                    title = "3. Understanding Collections and Documents",
                    durationText = "22:10",
                    durationSeconds = 1330,
                    status = LessonStatus.LOCKED.name
                ),
                LessonEntity(
                    courseId = "firestore_101",
                    moduleTitle = "Module 2: Realtime Sync & Queries",
                    lessonIndex = 4,
                    title = "4. Realtime Query Listeners & Indexes",
                    durationText = "31:15",
                    durationSeconds = 1875,
                    status = LessonStatus.LOCKED.name
                )
            )

            val kotlinLessons = listOf(
                LessonEntity(
                    courseId = "kotlin_201",
                    moduleTitle = "Module 1: Core Concepts",
                    lessonIndex = 0,
                    title = "0. Modern Android Architecture 2026",
                    durationText = "12:00",
                    durationSeconds = 720,
                    status = LessonStatus.COMPLETED.name,
                    isDownloaded = true,
                    downloadProgress = 1.0f
                ),
                LessonEntity(
                    courseId = "kotlin_201",
                    moduleTitle = "Module 1: Core Concepts",
                    lessonIndex = 1,
                    title = "1. StateFlow and SharedFlow Deep Dive",
                    durationText = "28:30",
                    durationSeconds = 1710,
                    status = LessonStatus.PLAYING.name
                ),
                LessonEntity(
                    courseId = "kotlin_201",
                    moduleTitle = "Module 2: Jetpack Compose UI",
                    lessonIndex = 2,
                    title = "2. Building Responsive Layouts with M3",
                    durationText = "35:10",
                    durationSeconds = 2110,
                    status = LessonStatus.UPCOMING.name
                )
            )

            courseDao.insertLessons(firestoreLessons)
            courseDao.insertLessons(kotlinLessons)
        }
    }

    suspend fun toggleSaveCourse(course: CourseEntity) {
        val updated = course.copy(isSaved = !course.isSaved)
        courseDao.updateCourse(updated)
    }

    suspend fun selectPlayingLesson(courseId: String, selectedLesson: LessonEntity) {
        // Unlock if locked or set to playing
        val updatedSelected = selectedLesson.copy(status = LessonStatus.PLAYING.name)
        courseDao.updateLesson(updatedSelected)
    }

    suspend fun toggleDownloadLesson(lesson: LessonEntity) {
        val isNowDownloaded = !lesson.isDownloaded
        val updated = lesson.copy(
            isDownloaded = isNowDownloaded,
            downloadProgress = if (isNowDownloaded) 1.0f else 0f
        )
        courseDao.updateLesson(updated)
    }

    suspend fun updateLessonProgress(lesson: LessonEntity, currentPositionSec: Int) {
        val updated = lesson.copy(lastPositionSeconds = currentPositionSec)
        courseDao.updateLesson(updated)
    }

    suspend fun markLessonCompleted(lesson: LessonEntity) {
        val updated = lesson.copy(status = LessonStatus.COMPLETED.name)
        courseDao.updateLesson(updated)
    }
}
