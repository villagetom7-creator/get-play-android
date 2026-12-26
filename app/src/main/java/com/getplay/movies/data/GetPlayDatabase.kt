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
    private val categories = listOf(
        "Trending Now",
        "Action & Thrillers",
        "Sci-Fi & Fantasy",
        "Drama",
        "Comedy",
        "Horror & Mystery",
        "Documentary"
    )

    private data class SeedTemplate(
        val title: String,
        val description: String,
        val category: String,
        val videoUrl: String,
        val youtubeId: String?,
        val thumbnailUrl: String,
        val year: Int,
        val duration: Int,
        val rating: String
    )

    private val playableTemplates = listOf(
        SeedTemplate(
            title = "Tears of Steel",
            description = "In a dystopian Amsterdam, a group of warriors and scientists gather at the Oude Kerk to stage a desperate stand against robotic dominance.",
            category = "Sci-Fi & Fantasy",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            youtubeId = null,
            thumbnailUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/70/Tears_of_Steel_poster.jpg/640px-Tears_of_Steel_poster.jpg",
            year = 2024,
            duration = 12,
            rating = "8.9"
        ),
        SeedTemplate(
            title = "Sintel",
            description = "A lonely young woman named Sintel embarks on a dangerous quest across frozen peaks and deserts to rescue her dragon companion, Scales.",
            category = "Trending Now",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            youtubeId = null,
            thumbnailUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Sintel_poster.jpg/640px-Sintel_poster.jpg",
            year = 2024,
            duration = 15,
            rating = "9.1"
        ),
        SeedTemplate(
            title = "Big Buck Bunny",
            description = "A giant, kind-hearted rabbit faces off against three mischievous rodents in an unforgettable forest comedy adventure.",
            category = "Comedy",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            youtubeId = null,
            thumbnailUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Big_buck_bunny_poster_big.jpg/640px-Big_buck_bunny_poster_big.jpg",
            year = 2023,
            duration = 10,
            rating = "8.7"
        ),
        SeedTemplate(
            title = "Elephant's Dream",
            description = "Two travelers explore a surreal, living mechanical world where every corridor shifts according to their deepest fears.",
            category = "Horror & Mystery",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            youtubeId = null,
            thumbnailUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e8/Elephants_Dream_s5_proog.jpg/640px-Elephants_Dream_s5_proog.jpg",
            year = 2023,
            duration = 11,
            rating = "8.3"
        ),
        SeedTemplate(
            title = "For Bigger Blazes",
            description = "High-octane action and explosive stunts ignite the screen in this fast-paced thriller showcase.",
            category = "Action & Thrillers",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerBlazes.jpg",
            year = 2025,
            duration = 95,
            rating = "8.4"
        ),
        SeedTemplate(
            title = "For Bigger Escape",
            description = "When the walls close in, one agent must outrun an entire syndicate across mountain passes.",
            category = "Action & Thrillers",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/ForBiggerEscapes.jpg",
            year = 2025,
            duration = 108,
            rating = "8.6"
        ),
        SeedTemplate(
            title = "Subaru Outback: On Street & Dirt",
            description = "A rugged documentary journey across untamed coastlines, alpine ridges, and desert trails.",
            category = "Documentary",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/SubaruOutbackOnStreetAndDirt.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/SubaruOutbackOnStreetAndDirt.jpg",
            year = 2024,
            duration = 82,
            rating = "8.1"
        ),
        SeedTemplate(
            title = "We Are Going On Bullrun",
            description = "Follow daring drivers through a cross-country rally full of drama, speed, and unexpected rivalries.",
            category = "Drama",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/WeAreGoingOnBullrun.mp4",
            youtubeId = null,
            thumbnailUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/images/WeAreGoingOnBullrun.jpg",
            year = 2025,
            duration = 112,
            rating = "8.2"
        )
    )

    private val adjectives = listOf(
        "Crimson", "Midnight", "Shadow", "Neon", "Silent", "Golden", "Broken", "Eternal",
        "Last", "Hidden", "Iron", "Velvet", "Shattered", "Obsidian", "Electric", "Frozen",
        "Phantom", "Silver", "Wild", "Dark", "Solar", "Cyber", "Lost", "Quantum"
    )

    private val nouns = listOf(
        "Horizon", "Protocol", "Empire", "Echo", "Vengeance", "Odyssey", "Mirage", "Signal",
        "Legacy", "Chronicle", "Frontier", "Whisper", "Syndicate", "Eclipse", "Reckoning",
        "Sanctuary", "Pulse", "Voyage", "Paradox", "Storm", "Code", "Dawn", "Knight", "Drift"
    )

    suspend fun ensureSeeded(dao: MovieDao, targetCount: Int = 2050) = withContext(Dispatchers.IO) {
        val existing = dao.getMovieCount()
        if (existing >= targetCount) return@withContext

        val toInsert = ArrayList<MovieEntity>(targetCount)
        val now = System.currentTimeMillis()

        // First add the featured playable movies
        playableTemplates.forEachIndexed { index, tpl ->
            toInsert.add(
                MovieEntity(
                    title = tpl.title,
                    description = tpl.description,
                    category = tpl.category,
                    videoUrl = tpl.videoUrl,
                    youtubeId = tpl.youtubeId,
                    thumbnailUrl = tpl.thumbnailUrl,
                    releaseYear = tpl.year,
                    durationMinutes = tpl.duration,
                    rating = tpl.rating,
                    isUserAdded = false,
                    isInMyList = index < 2,
                    addedAt = now - index * 1000L
                )
            )
        }

        // Populate remaining entries up to 2,050+ movies
        var seq = 1
        while (toInsert.size < targetCount) {
            val adj = adjectives[(seq * 7) % adjectives.size]
            val noun = nouns[(seq * 13) % nouns.size]
            val cat = categories[seq % categories.size]
            val tpl = playableTemplates[seq % playableTemplates.size]
            val chapter = if (seq > adjectives.size * nouns.size) " ${(seq / (adjectives.size * nouns.size)) + 1}" else ""
            val title = "$adj $noun$chapter"
            val year = 2018 + (seq % 9)
            val duration = 88 + (seq % 65)
            val ratingVal = String.format("%.1f", 7.1 + ((seq % 25) / 10.0))

            toInsert.add(
                MovieEntity(
                    title = title,
                    description = "A gripping $cat feature film — $title ($year). Stream in HD or add your own custom link.",
                    category = cat,
                    videoUrl = tpl.videoUrl,
                    youtubeId = tpl.youtubeId,
                    thumbnailUrl = tpl.thumbnailUrl,
                    releaseYear = year,
                    durationMinutes = duration,
                    rating = ratingVal,
                    isUserAdded = false,
                    isInMyList = false,
                    addedAt = now - (seq + 100) * 1000L
                )
            )
            seq++
        }

        // Insert in chunks for speed & memory safety
        toInsert.chunked(500).forEach { chunk ->
            dao.insertAll(chunk)
        }
    }
}
