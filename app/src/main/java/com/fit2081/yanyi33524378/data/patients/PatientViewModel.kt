package com.fit2081.yanyi33524378.data.patients

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PatientViewModel(context: Context) : ViewModel() {
    private val patientRepo = PatientRepository(context)

    val allPatients: Flow<List<Patient>> = patientRepo.getAllPatients()

    private val _userIDVerification = MutableStateFlow<Boolean?>(null)
    val userIDVerification: StateFlow<Boolean?> = _userIDVerification

    private val _phoneNumberVerification = MutableStateFlow<Boolean?>(null)
    val phoneNumberVerification: StateFlow<Boolean?> = _phoneNumberVerification

    private val _firstLoginPatient = MutableStateFlow<Patient?>(null)
    val firstLoginPatient: StateFlow<Patient?> = _firstLoginPatient

    suspend fun getPatient(userId: String): Patient{
        return patientRepo.getPatient(userId)
    }

    suspend fun isAuthorized(userId: String, password: String, patientViewModel: PatientViewModel): Boolean {
        val patient = patientViewModel.getPatient(userId)
        return patient.password == password
    }

    fun verifyUserId(userId: String) {
        viewModelScope.launch {
            val patient = patientRepo.getPatient(userId)
            _userIDVerification.value = patient.userId == userId
        }
    }

    fun verifyPhoneNumber(userId: String, phoneNumber: String) {
        viewModelScope.launch {
            val patient = patientRepo.getPatient(userId)
            _phoneNumberVerification.value = patient.phoneNumber == phoneNumber
        }
    }

    fun verifyFirstLogin(userId: String, phoneNumber: String) {
        viewModelScope.launch {
            _firstLoginPatient.value = patientRepo.getUnregisteredPatient(userId, phoneNumber)
        }
    }

    fun claimAccount(patient: Patient, name: String, password: String)
    {
        viewModelScope.launch {
            patientRepo.updatePatient(patient.copy(name = name, password = password))
        }
    }

    fun initializeDatabase(patients: List<Patient>) {
        viewModelScope.launch {
            if (patientRepo.getPatientCount() == 0) {
                patients.forEach {
                    patientRepo.insertPatient(it)
                }
            }
        }
    }

    class PatientViewModelFactory(context: Context): ViewModelProvider.Factory {
        private val context = context.applicationContext

        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            PatientViewModel(context) as T
    }
}