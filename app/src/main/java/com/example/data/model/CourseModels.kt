package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val instructor: String,
    val totalDuration: String,
    val isSaved: Boolean = false,
    val thumbnailDrawableName: String = "img_firestore_thumb_1786180929612"
)

enum class LessonStatus {
    COMPLETED,
    PLAYING,
    LOCKED,
    UPCOMING
}

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: String,
    val moduleTitle: String,
    val lessonIndex: Int,
    val title: String,
    val durationText: String,
    val durationSeconds: Int,
    val status: String, // COMPLETED, PLAYING, LOCKED
    val isDownloaded: Boolean = false,
    val downloadProgress: Float = 0f,
    val lastPositionSeconds: Int = 0
)
