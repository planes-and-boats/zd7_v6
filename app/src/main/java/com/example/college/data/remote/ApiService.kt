package com.example.college.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("v1/images/search")
    suspend fun getRandomCatImage(
        @Query("limit") limit: Int = 1
    ): List<CatImageResponse>
}

data class CatImageResponse(val url: String)