package com.example.dogappv20.data

import retrofit2.http.GET
import retrofit2.http.Path

data class DogResponse<T>(val message: T, val status: String)

interface DogApi {
    @GET("breeds/list/all")
    suspend fun breeds(): DogResponse<Map<String, List<String>>>

    @GET("breed/{breed}/images/random")
    suspend fun image(@Path("breed") breed: String): DogResponse<String>
}
