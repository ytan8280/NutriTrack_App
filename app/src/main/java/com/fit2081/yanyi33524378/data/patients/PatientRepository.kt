package com.fit2081.yanyi33524378.data.patients

import android.content.Context
import com.fit2081.yanyi33524378.data.NutriTrackDatabase
import kotlinx.coroutines.flow.Flow

class PatientRepository {
    var patientDao: PatientDao

    constructor(context: Context) {
        patientDao = NutriTrackDatabase.Companion.getDatabase(context).patientDao()
    }

    suspend fun insertPatient(patient: Patient) {
        patientDao.insertPatient(patient)
    }

    suspend fun updatePatient(patient: Patient) {
        patientDao.updatePatient(patient)
    }

    suspend fun getUnregisteredPatient(userId: String, phoneNumber: String): Patient? {
        return patientDao.getUnregisteredPatient(userId, phoneNumber)
    }

    suspend fun getPatient(userId: String): Patient {
        return patientDao.getPatient(userId)
    }

    suspend fun getPatientCount(): Int {
        return patientDao.getPatientCount()
    }

    fun getAllPatients(): Flow<List<Patient>> {
        return patientDao.getAllPatients()
    }
}