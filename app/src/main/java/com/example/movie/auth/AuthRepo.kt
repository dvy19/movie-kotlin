package com.example.movie.auth

import android.util.Log
import com.example.movie.ApiClient
import okhttp3.MultipartBody
import retrofit2.Response




class AuthRepo(
    private val sessionManager: SessionManager
){

    val api=ApiClient.authAPI

    suspend fun register(request: RegisterReq):Response<RegisterResponse>{

        return api.register(request)
    }

    suspend fun login(request: LoginReq):Response<RegisterResponse>{

        return api.login(request)

    }

    suspend fun createUser(
        name:String,
        gender:String,
        city:String,
        country:String,
        profile: MultipartBody.Part?
    ):Response<USerProfileRes>{
        val token="Bearer ${sessionManager.getAccessToken()}"
        Log.d("m",token)
        return api.createUser(
            token=token,
            name=name,
            gender=gender,
            city=city,
            profile=profile,
            country=country
        )
    }

    suspend fun getAllUsers():Response<List<User>>{
        val token="Bearer ${sessionManager.getAccessToken()}"
        Log.d("m",token)
        return api.getAllUsers(
            token=token
        )

    }

    suspend fun getUserDetails(id:Int):Response<User> {
        val token = "Bearer ${sessionManager.getAccessToken()}"
        Log.d("m", token)
        return api.getUserDetails(
            token = token,
            id = id
        )
    }

    suspend fun deleteAcc():Response<DeleteAccountRes> {
        val token = "Bearer ${sessionManager.getAccessToken()}"
        Log.d("m", token)
        return api.deleteAcc(
            token = token
        )
    }

    suspend fun getMyProfile():Response<User> {
        val token = "Bearer ${sessionManager.getAccessToken()}"
        Log.d("m", token)
        return api.getMyProfile(
            token = token
        )
    }

    suspend fun forgotPassword(email:String):Response<OtpRes>{
        return api.forgotPassword(
            //token = "Bearer ${sessionManager.getAccessToken()}",
            sendEmail = SendEmail(email)
        )
    }

    suspend fun verifyOtp(req:SendOtpReq):Response<OtpVerifyRes>{
        return api.verifyOtp(
            //token = "Bearer ${sessionManager.getAccessToken()}",
            sendOtpReq = req
        )

    }

    suspend fun resetPassword(req:NewPasswordReq):Response<NewPassRes> {
        return api.resetPassword(
            //token = "Bearer ${sessionManager.getAccessToken()}",
            newPasswordReq = req
        )
    }


}