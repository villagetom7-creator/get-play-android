package com.getplay.movies.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Database(entities = [MovieEntity::class], version = 1, exportSchema = false)
abstract class GetPlayDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    companion object {
        @Volatile
        private var INSTANCE: GetPlayDatabase? = null

        fun getInstance(context: Context): GetPlayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GetPlayDatabase::class.java,
                    "getplay_movies.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object CatalogSeeder {
    private val realPlayableMovies = listOf(
        MovieEntity(
            title = "Tears of Steel",
            description = "In a dystopian Amsterdam, warriors and scientists gather at the Oude Kerk to make a final stand against robotic dominance.",
            category = "Sci-Fi & Fantasy",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/TearsOfSteel.jpg",
            releaseYear = 2024,
            durationMinutes = 12,
            rating = "8.9",
            isUserAdded = false,
            isInMyList = false
        ),
        MovieEntity(
            title = "Sintel",
            description = "A lonely young woman embarks on a perilous quest across frozen peaks and deserts to rescue her dragon companion.",
            category = "Action & Thrillers",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/Sintel.jpg",
            releaseYear = 2024,
            durationMinutes = 15,
            rating = "9.1",
            isUserAdded = false,
            isInMyList = false
        ),
        MovieEntity(
            title = "Big Buck Bunny",
            description = "A kind-hearted giant rabbit faces off against three mischievous forest rodents in a hilarious animated adventure.",
            category = "Comedy",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/BigBuckBunny.jpg",
            releaseYear = 2023,
            durationMinutes = 10,
            rating = "8.7",
            isUserAdded = false,
            isInMyList = false
        ),
        MovieEntity(
            title = "Elephant's Dream",
            description = "Two travelers explore a surreal living mechanical world where every corridor shifts with their imagination.",
            category = "Drama",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ElephantsDream.jpg",
            releaseYear = 2023,
            durationMinutes = 11,
            rating = "8.3",
            isUserAdded = false,
            isInMyList = false
        )
    )

    suspend fun ensureSeeded(dao: MovieDao) = withContext(Dispatchers.IO) {
        // Remove any previously seeded fake movies while keeping all user-added movies intact
        dao.removeFakeGeneratedMovies()

        if (dao.getMovieCount() == 0) {
            dao.insertAll(realPlayableMovies)
        }
    }
}
