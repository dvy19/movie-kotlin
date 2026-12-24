package com.example.movie.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface GenreDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGenre(genre:List <GenreEntity>)

    @Query("SELECT * FROM genre_table")
    suspend fun getAllGenre(): List<GenreEntity>

}


@Dao
interface MovieDao{

    @Query("SELECT EXISTS(SELECT 1 FROM saved_movie WHERE movie_id = :movieId)")
    suspend fun isMovieSaved(movieId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie:MovieEntity)

    @Query("SELECT * FROM saved_movie")
    suspend fun getAllMovies():List<MovieEntity>

}
