package com.fit2081.yanyi33524378.data.nutriCoachTip

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NutriCoachTipDao {
    @Insert
    suspend fun insertTip(tip: NutriCoachTip)

    @Query("SELECT * FROM nutri_coach_tips WHERE patientId = :patientId ORDER BY id DESC")
    fun getTipsForPatient(patientId: String): Flow<List<NutriCoachTip>>
}