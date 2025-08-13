package com.fit2081.yanyi33524378.data.fruit

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface FruityViceAPI {
    @GET("fruit/{fruitName}")
    suspend fun getFruitInfo(@Path("fruitName") fruitName: String): Response<FruitInfo>

    companion object {
        private const val BASE_URL = "https://www.fruityvice.com/api/"

        fun create(): FruityViceAPI {
            val retrofit = Retrofit.Builder()
                .addConverterFactory(GsonConverterFactory.create())
                .baseUrl(BASE_URL)
                .build()
            return retrofit.create(FruityViceAPI::class.java)
        }
    }
}