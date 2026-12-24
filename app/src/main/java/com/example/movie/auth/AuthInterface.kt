package com.example.movie.auth

import androidx.room.Delete
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface AuthInterface{

    @POST("accounts/register/")
    suspend fun register(
        @Body registerReq: RegisterReq
    ):Response<RegisterResponse>

    @POST("accounts/login/")
    suspend fun login(
        @Body loginReq: LoginReq
    ):Response<RegisterResponse>

    @Multipart
    @POST("accounts/create-user/")
    suspend fun createUser(
        @Header("Authorization") token: String,

        @Part("name") name:String,
        @Part("gender") gender:String,
        @Part("city") city:String,
        @Part("country") country:String,
        @Part profile: MultipartBody.Part?

    ):Response<USerProfileRes>


    @GET("accounts/create-user/")
    suspend fun getAllUsers(
        @Header("Authorization") token: String
    ) : Response<List<User>>

    @GET("accounts/get-user-details/{id}")
    suspend fun getUserDetails(
        @Header("Authorization") token: String,
        @Path("id") id:Int
    ):Response<User>

    @DELETE("accounts/delete-account/")
    suspend fun deleteAcc(
        @Header("Authorization") token: String
    ) : Response<DeleteAccountRes>

    @GET("accounts/get-self-profile/")
    suspend fun getMyProfile(
        @Header("Authorization") token: String
    ):Response<User>

    @POST("accounts/forgot-password/")
    suspend fun forgotPassword(
        @Body sendEmail: SendEmail
    ):Response<OtpRes>

    @POST("accounts/verify-reset-otp//")
    suspend fun verifyOtp(
        //@Header("Authorization") token: String,
        @Body sendOtpReq: SendOtpReq
    ):Response<OtpVerifyRes>

    @POST("accounts/reset-password/")
    suspend fun resetPassword(
        //@Header("Authorization") token: String,
        @Body newPasswordReq: NewPasswordReq
    ):Response<NewPassRes>




}