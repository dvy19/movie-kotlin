package com.example.movie.community

import android.util.Log
import com.example.movie.ApiClient
import com.example.movie.auth.SessionManager
import okhttp3.MultipartBody
import retrofit2.Response

class CommRepo(
    private val sessionManager: SessionManager
) {

    val api= ApiClient.commApi

    val token=sessionManager.getAccessToken()




    suspend fun addPost(
        title:String,
        content:String,
        image: MultipartBody.Part?,
        category:String
    ): Response<CreatePostResponse>{


        return api.addPost(
            token="Bearer $token",
            title=title,
            content=content,
            image=image,
            category=category

        )
    }

    suspend fun getAllPosts(
        category: String?
    ): Response<PostResponse>{
        return api.getAllPosts(
            token="Bearer $token",
            category=category
        )

    }

    suspend fun getMyPosts(
        category: String?
    ): Response<List<Post>> {
        return api.getMyPosts(
            token = "Bearer $token",
            category = category
        )
    }

    suspend fun getAllSurveys(): Response<AllSurveyResponse>{
        return api.getAllSurveys(
            token="Bearer $token"
        )
    }

    suspend fun getSingleSurvey(id: Int): Response<SingleSurveyResponse>{
        return api.getSingleSurvey(
            token="Bearer $token",
            id=id
        )
    }

    suspend fun userSurveyResponse(request: List<UserSurveyResponse>): Response<List<UserSurveyResponse>>{
        return api.userSurveyRes(
            token="Bearer $token",
            body=request
        )

    }

    suspend fun createGroup(
        name:String,
        description:String,
        icon: MultipartBody.Part?
    ):Response<CreateGroupRes>{

        Log.d("GroupRepo", "Repository called")

        return api.createGroup(
            token="Bearer $token",
            name=name,
            description=description,
            icon=icon
        )


    }

    suspend fun getGroups(): Response<List<Group>> {
        return api.getGroups(
            token = "Bearer $token"
        )
    }

    suspend fun searchGroup(search: String): Response<List<Group>> {
        return api.searchGroup(
            token = "Bearer $token",
            search = search
        )
    }


    suspend fun likePost(
        postId: Int
    ): Response<LikeResponse> {
        return api.likePost(
            token = "Bearer $token",
            postId = postId
        )
    }

    suspend fun getGroup(id: Int): Response<Group> {
        return api.getGroup(
            token = "Bearer $token",
            id = id
        )
    }

    suspend fun getMySurveys(): Response<List<UserAttendedSurvey>> {
        return api.getMySurveys(
            token = "Bearer $token"
        )
    }

    suspend fun createChatRoom(
        request: CreateRoomReq
    ): Response<CreateRoomRes> {
        return api.createChatRoom(
            token = "Bearer $token",
            request
        )
    }

    suspend fun myGroups(): Response<List<Group>> {
        return api.myGroups(
            token = "Bearer $token"
        )
    }

    suspend fun getPersonPosts(id:Int): Response<PostResponse>
    {
        return api.getPersonPosts(
            token="Bearer $token",
            id=id
        )
    }

    suspend fun joinGroup(
        body: JoinGroupReq
    ): Response<JoinGroupRes> {
        return api.joinGroup(
            token = "Bearer $token",
            body
        )
    }


    suspend fun getChatRooms(): Response<List<InboxRes>> {
        return api.getChatRooms(
            token = "Bearer $token"
        )
    }




}