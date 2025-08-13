package com.fit2081.yanyi33524378.data.fruit

import retrofit2.Response

class FruitRepository {
    private val apiService = FruityViceAPI.create()

    suspend fun getFruitInfo(fruitName: String): FruitInfo? {
        return try {
            val response: Response<FruitInfo> = apiService.getFruitInfo(fruitName.lowercase())
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}