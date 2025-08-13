package com.fit2081.yanyi33524378.data.foodIntake

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FoodIntakeViewModel(context: Context) : ViewModel() {
    private val foodIntakeRepo = FoodIntakeRepository(context)

    private val _foodHistory = MutableStateFlow<List<FoodIntake>?>(null)

    val foodHistory: StateFlow<List<FoodIntake>?> = _foodHistory.asStateFlow()

    fun getFoodHistory(patientId: String): Flow<List<FoodIntake>> {
        return foodIntakeRepo.getFoodIntakesByPatient(patientId)
    }

    fun saveFoodIntake(foodIntake: FoodIntake) = viewModelScope.launch {
        foodIntakeRepo.insertFoodIntake(foodIntake)
    }

    class FoodIntakeViewModelFactory(context: Context): ViewModelProvider.Factory {
        private val context = context.applicationContext

        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FoodIntakeViewModel(context) as T
    }
}