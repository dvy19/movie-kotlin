package com.example.movie.movie

import com.example.movie.ApiClient
import com.example.movie.auth.SessionManager
import org.intellij.lang.annotations.Language
import retrofit2.Response

class MovieRepo(
    private val sessionManager: SessionManager
) {

    val api= ApiClient.movieAPI

    suspend fun getGenre():Response <MovieGenreResponse>{

        return api.getGenre()
    }

    suspend fun getMoviesByGenre(
        genreId: String,
        page: Int = 1,
        query: String = ""
    ): Result<MovieByGenreResponse> {
        return try {
            val response = api.getMoviesByGenre(
                genreId = genreId,
                page = page,
                query = query
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }



    suspend fun getPopularMovies(
        page: Int = 1
    ): Response<PopularMovieResponse> {

        return api.getPopularMovies(
            page = page
        )

    }

    suspend fun getMovieDetails(
        movieId: String
    ): Response<MovieDetails> {
        return api.getMovieDetails(
            movieId = movieId
        )

    }

    suspend fun searchMovies(
        query: String,
        page: Int = 1
    ): Response<PopularMovieResponse> {
        return api.searchMovies(
            query = query,
            page = page
        )
    }

    suspend fun getFilterMovies(
        page:Int,
        language: String,
        sortBy: String = "popularity.desc",
        originalLanguage: String? = null,
        with_origin_country:String,
        includeAdult: Boolean = false,
        releaseYear: Int? = null,

        releaseDateGte: String? = null,
        releaseDateLte: String? = null
    ) : Response<PopularMovieResponse>{
        return api.getFilterMovies(

            page = page,
            language = language,
            sortBy = sortBy,
            originalLanguage = originalLanguage,
            with_origin_country = with_origin_country,
            includeAdult = includeAdult,
            releaseYear = releaseYear,
            releaseDateGte = releaseDateGte,
            releaseDateLte = releaseDateLte
        )

    }

    suspend fun recentSearched(): Response<RecentSearch>{

        return api.recentSearches(
            token="Bearer ${sessionManager.getAccessToken()}"
        )




    }


}