package com.fit2081.yanyi33524378.data.nutriCoachTip

import android.content.Context
import com.fit2081.yanyi33524378.data.NutriTrackDatabase
import kotlinx.coroutines.flow.Flow

class NutriCoachTipRepository{
    var tipDao: NutriCoachTipDao

    constructor(context: Context) {
        tipDao = NutriTrackDatabase.Companion.getDatabase(context).nutriCoachTipDao()
    }

    suspend fun saveTip(patientId: String, tip: String) {
        tipDao.insertTip(NutriCoachTip(patientId = patientId, savedTipText = tip))
    }

    fun getTipsForPatient(patientId: String): Flow<List<NutriCoachTip>> {
        return tipDao.getTipsForPatient(patientId)
    }
}