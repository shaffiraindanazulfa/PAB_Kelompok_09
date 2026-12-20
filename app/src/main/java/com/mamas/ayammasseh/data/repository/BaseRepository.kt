package com.mamas.ayammasseh.data.repository

import com.google.gson.Gson
import com.mamas.ayammasseh.data.model.ApiResponse
import com.mamas.ayammasseh.utils.Resource
import retrofit2.Response
import java.io.IOException

open class BaseRepository {

    protected suspend fun <T> safeApiCall(call: suspend () -> Response<ApiResponse<T>>): Resource<T> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null && body.status && body.data != null) {
                Resource.Success(body.data, body.message)
            } else {
                Resource.Error(readErrorMessage(response))
            }
        } catch (e: IOException) {
            Resource.Error("Tidak bisa terhubung ke server. Cek koneksi dan alamat server.")
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.message}")
        }
    }

    protected suspend fun safeApiCallMessage(call: suspend () -> Response<ApiResponse<Any>>): Resource<String> {
        return try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null && body.status) {
                Resource.Success(body.message, body.message)
            } else {
                Resource.Error(readErrorMessage(response))
            }
        } catch (e: IOException) {
            Resource.Error("Tidak bisa terhubung ke server. Cek koneksi dan alamat server.")
        } catch (e: Exception) {
            Resource.Error("Terjadi kesalahan: ${e.message}")
        }
    }


    private fun readErrorMessage(response: Response<*>): String {
        val body = response.body()
        if (body is ApiResponse<*>) return body.message
        return try {
            val json = response.errorBody()?.string()
            Gson().fromJson(json, ApiResponse::class.java).message
        } catch (e: Exception) {
            "Terjadi kesalahan (kode ${response.code()})"
        }
    }
}
