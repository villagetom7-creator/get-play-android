package com.getplay.movies.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY isUserAdded DESC, addedAt DESC, id ASC LIMIT 2500")
    fun observeAllMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isUserAdded = 1 ORDER BY addedAt DESC")
    fun observeUserAddedMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isInMyList = 1 ORDER BY addedAt DESC")
    fun observeMyList(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isDownloaded = 1 OR isUserAdded = 1 ORDER BY isDownloaded DESC, addedAt DESC")
    fun observeDownloadsAndSaved(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE title LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY isUserAdded DESC, id ASC LIMIT 120")
    fun searchMovies(query: String): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    suspend fun getMovieById(id: Long): MovieEntity?

    @Query("SELECT COUNT(*) FROM movies")
    fun observeMovieCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun getMovieCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movie: MovieEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(movies: List<MovieEntity>)

    @Update
    suspend fun update(movie: MovieEntity)

    @Delete
    suspend fun delete(movie: MovieEntity)

    @Query("DELETE FROM movies WHERE isUserAdded = 0 AND title NOT IN ('Tears of Steel', 'Sintel', 'Big Buck Bunny', 'Elephant''s Dream')")
    suspend fun removeFakeGeneratedMovies()

    @Query("DELETE FROM movies WHERE isUserAdded = 0")
    suspend fun clearSampleMovies()
}
