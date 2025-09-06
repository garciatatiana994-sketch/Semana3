package com.example.semana3

import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("pokemon")
    fun getPokemons(): Call<Map<String, Any>>
}