package com.fit2081.yanyi33524378.data.foodIntake

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodIntakeDao {
    @Insert
    suspend fun insert(foodIntake: FoodIntake)

    @Query("SELECT * FROM food_intake WHERE patientId = :patientId")
    fun getFoodIntakesByPatient(patientId: String): Flow<List<FoodIntake>>
}