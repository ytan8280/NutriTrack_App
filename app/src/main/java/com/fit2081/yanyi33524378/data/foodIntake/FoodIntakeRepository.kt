package com.fit2081.yanyi33524378.data.foodIntake

import android.content.Context
import com.fit2081.yanyi33524378.data.NutriTrackDatabase
import kotlinx.coroutines.flow.Flow

class FoodIntakeRepository {
    var foodIntakeDao: FoodIntakeDao

    constructor(context: Context) {
        foodIntakeDao = NutriTrackDatabase.Companion.getDatabase(context).foodIntakeDao()
    }

    suspend fun insertFoodIntake(foodIntake: FoodIntake) {
        foodIntakeDao.insert(foodIntake)
    }

    fun getFoodIntakesByPatient(patientId: String): Flow<List<FoodIntake>> {
        return foodIntakeDao.getFoodIntakesByPatient(patientId)
    }
}