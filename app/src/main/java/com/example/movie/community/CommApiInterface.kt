package com.example.movie.community

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface CommApiInterface {

    @Multipart
    @POST("movies/posts/")
    suspend fun addPost(
        @Header("Authorization") token: String,

        @Part("title") title: String,
        @Part("content") content: String,
        @Part("category") category: String,
        @Part image:MultipartBody.Part?

    ): Response<CreatePostResponse>

    @GET("movies/posts/")
    suspend fun getAllPosts(
        @Header("Authorization") token: String,
        //@Query("page") page: Int,
        @Query("category") category: String?=null
    ) : Response<PostResponse>

    @GET("movies/get-person-posts/{id}/")
    suspend fun getPersonPosts(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        //@Query("page") page: Int,
       // @Query("category") category: String?=null
    ) : Response<PostResponse>


    @GET("movies/posts/me")
    suspend fun getMyPosts(
        @Header("Authorization") token: String,
        //@Query("page") page: Int,
        @Query("category") category: String?=null
    ) : Response<List<Post>>

    @GET("accounts/surveys/create/")
    suspend fun getAllSurveys(
        @Header("Authorization") token: String,
    ) : Response<AllSurveyResponse>

    @GET("accounts/surveys/{id}/")
    suspend fun getSingleSurvey(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
    ) : Response<SingleSurveyResponse>

    @POST("accounts/surveys/submit-survey-response/")
    suspend fun userSurveyRes(
        @Header("Authorization") token: String,
        @Body body: List<UserSurveyResponse>
    ): Response<List<UserSurveyResponse>>

    @GET("accounts/my-attended-surveys/")
    suspend fun getMySurveys(
        @Header("Authorization") token: String,
    ) : Response<List<UserAttendedSurvey>>



    @POST("movies/posts/like/{post_id}/")
    suspend fun likePost(
        @Header("Authorization") token: String,
        @Path("post_id") postId: Int
    ): Response<LikeResponse>

    @POST("chats/create-room/")
    suspend fun createChatRoom(
        @Header("Authorization") token: String,
        @Body body: CreateRoomReq
    ): Response<CreateRoomRes>

    @GET("chats/create-room/")
    suspend fun getChatRooms(
        @Header("Authorization") token: String,
    ): Response<List<InboxRes>>


    @Multipart
    @POST("community/create-group/")
    suspend fun createGroup(
        @Header("Authorization") token: String,
        @Part("name") name: String,
        @Part("description") description: String,
        @Part icon: MultipartBody.Part?
    ): Response<CreateGroupRes>

    @GET("community/create-group/")
    suspend fun getGroups(
        @Header("Authorization") token: String,
    ): Response<List<Group>>

    @GET("community/create-group/")
    suspend fun searchGroup(
        @Header("Authorization") token: String,
        @Query("search") search: String,
    ): Response<List<Group>>

    @GET("community/get-group/{id}")
    suspend fun getGroup(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
    ): Response<Group>


    @POST("community/join-group/")
    suspend fun joinGroup(
        @Header("Authorization") token: String,
        @Body body: JoinGroupReq
    ): Response<JoinGroupRes>


    @GET("community/my-groups/")
    suspend fun myGroups(
        @Header("Authorization") token: String,
    ): Response<List<Group>>






}