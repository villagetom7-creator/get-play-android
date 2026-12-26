package com.getplay.movies.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val category: String,
    val videoUrl: String,
    val youtubeId: String? = null,
    val thumbnailUrl: String,
    val releaseYear: Int = 2025,
    val durationMinutes: Int = 115,
    val rating: String = "8.5",
    val isUserAdded: Boolean = false,
    val isInMyList: Boolean = false,
    val isDownloaded: Boolean = false,
    val localFilePath: String? = null,
    val downloadId: Long? = null,
    val addedAt: Long = System.currentTimeMillis()
)
