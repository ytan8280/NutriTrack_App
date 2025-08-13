package com.fit2081.yanyi33524378.data.patients

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {

    @Insert
    suspend fun insertPatient(patient: Patient)

    @Update
    suspend fun updatePatient(patient: Patient)

    @Query("SELECT * FROM patients WHERE userId = :userId AND phoneNumber = :phoneNumber")
    suspend fun getUnregisteredPatient(userId: String, phoneNumber: String): Patient?

    @Query("SELECT * FROM patients WHERE userId = :userId")
    suspend fun getPatient(userId: String): Patient

    @Query("SELECT COUNT(*) FROM patients")
    suspend fun getPatientCount(): Int

    @Query("SELECT * FROM patients")
    fun getAllPatients(): Flow<List<Patient>>

}