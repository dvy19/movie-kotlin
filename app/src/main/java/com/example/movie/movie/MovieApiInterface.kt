package com.example.movie.movie

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApiInterface{

    @GET("movies/get-genre/")
    suspend fun getGenre(): Response<MovieGenreResponse>

    @GET("movies/genres/{genre_id}/movies/")
    suspend fun getMoviesByGenre(
        @Path("genre_id") genreId: String,
        @Query("page") page: Int= 1,
        @Query("query") query: String = ""
    ): Response<MovieByGenreResponse>

    @GET("movies/popular/")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1
    ): Response<PopularMovieResponse>

    @GET("movies/movies/{movie_id}/")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: String
    ): Response<MovieDetails>

    @GET("movies/search/")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): Response<PopularMovieResponse>

    @GET("movies/filter-movies/")
    suspend fun getFilterMovies(
        @Query("page") page: Int,
        @Query("language") language: String,
        @Query("sort_by") sortBy: String,
        @Query("with_original_language") originalLanguage: String?,
        @Query("with_origin_country") with_origin_country: String?,
        @Query("include_adult") includeAdult: Boolean,
        @Query("primary_release_year") releaseYear: Int?,
        @Query("release_date.gte") releaseDateGte: String?,
        @Query("release_date.lte") releaseDateLte: String?
    ) : Response<PopularMovieResponse>

    @GET("movies/recent-searches/")
    suspend fun recentSearches(
        @Header("Authorization") token: String
    ): Response<RecentSearch>

    @POST("movies/movie-review/")
    suspend fun addReview(
        @Header("Authorization") token: String,
        @Body req: MovieReviewReq
    ): Response<MovieReviewRes>



}