package com.mamas.ayammasseh.data.repository

import com.mamas.ayammasseh.data.model.LoginRequest
import com.mamas.ayammasseh.data.model.RegisterRequest
import com.mamas.ayammasseh.data.model.UpdateProfileRequest
import com.mamas.ayammasseh.data.remote.ApiClient
import okhttp3.MultipartBody
class AuthRepository : BaseRepository() {

    private val api = ApiClient.service

    suspend fun login(email: String, password: String) =
        safeApiCall { api.login(LoginRequest(email, password)) }

    suspend fun register(request: RegisterRequest) =
        safeApiCallMessage { api.register(request) }

    suspend fun logout() =
        safeApiCallMessage { api.logout() }

    suspend fun getProfile() =
        safeApiCall { api.getProfile() }

    suspend fun updateProfile(request: UpdateProfileRequest) =
        safeApiCall { api.updateProfile(request) }

    suspend fun updateAvatar(image: MultipartBody.Part) =
        safeApiCallMessage { api.updateAvatar(image) }
}
