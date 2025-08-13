package com.fit2081.yanyi33524378.data.nutriCoachTip

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fit2081.yanyi33524378.data.UiState
import com.fit2081.yanyi33524378.data.patients.Patient
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GenAIViewModel(context: Context) : ViewModel() {
    private val repository = NutriCoachTipRepository(context)

    private val _tipsUiState = MutableStateFlow<UiState>(UiState.Initial)
    val tipsUiState: StateFlow<UiState> = _tipsUiState.asStateFlow()

    private val _dataPatternUiState = MutableStateFlow<UiState>(UiState.Initial)
    val dataPatternUiState: StateFlow<UiState> = _dataPatternUiState.asStateFlow()

    /*
    I used Gemini-1.5-flash in NutriCoach and Clinician Dashboard.
    The tool was used to provide NutriCoach tips and 3 data patterns.
     */
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = "AIzaSyCj7nu5Wjqy5ij3a8WSubIujkgXXpN7eT4"
    )

    fun sendPrompt(
        prompt: String,
        patientId: String
    ) {
        _tipsUiState.value = UiState.Loading

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = generativeModel.generateContent(
                    content {
                        text(prompt)
                    }
                )
                val output = response.text ?: ""

                repository.saveTip(patientId, output)

                _tipsUiState.value = UiState.Success(output)

                response.text?.let { outputContent ->
                    _tipsUiState.value = UiState.Success(outputContent)
                }
            } catch (e: Exception) {
                _tipsUiState.value = UiState.Error(e.localizedMessage ?: "")
            }
        }
    }

    fun sendDataPrompt(
        prompt: String
    ) {
        _dataPatternUiState.value = UiState.Loading

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = generativeModel.generateContent(
                    content {
                        text(prompt)
                    }
                )
                val output = response.text ?: ""

                _dataPatternUiState.value = UiState.Success(output)

                response.text?.let { outputContent ->
                    _dataPatternUiState.value = UiState.Success(outputContent)
                }
            } catch (e: Exception) {
                _dataPatternUiState.value = UiState.Error(e.localizedMessage ?: "")
            }
        }
    }


    fun getTipsForPatient(patientId: String): Flow<List<NutriCoachTip>> {
        return repository.getTipsForPatient(patientId)
    }

    fun buildPatientDataPrompt(patients: List<Patient>): String {
        if (patients.isEmpty()) return "No patient data found."

        val builder = StringBuilder()
        builder.append("Analyze the following patient nutritional scores and find 3 interesting patterns:\n\n")

        patients.forEach{ p ->
            builder.append("UserId: ${p.userId}, Sex: ${p.sex}")
            builder.append("HEIFAtotalscore: ${p.totalScore}, ")
            builder.append("DiscretionaryScore: ${p.discretionaryScore}, ")
            builder.append("VegetableScore: ${p.vegetableScore}, ")
            builder.append("FruitScore: ${p.fruitScore}, ")
            builder.append("GrainsAndCerealScore: ${p.grainsAndCerealScore}, ")
            builder.append("WholeGrainsScore: ${p.wholeGrainsScore}, ")
            builder.append("MeatAndAlternativesScore: ${p.meatAndAlternativesScore}, ")
            builder.append("DairyAndAlternativesScore: ${p.dairyAndAlternativesScore}, ")
            builder.append("SodiumScore: ${p.sodiumScore}, ")
            builder.append("AlcoholScore: ${p.alcoholScore}, ")
            builder.append("WaterScore: ${p.waterScore}, ")
            builder.append("SugarScore: ${p.sugarScore}, ")
            builder.append("SaturatedFatScore: ${p.saturatedFatScore}, ")
            builder.append("UnsaturatedFatScore: ${p.unsaturatedFatScore}\n")
        }
        builder.append(
            "\nPlease provide exactly 3 numbered insights ONLY, in the following format:\n" +
                    "1. (Main idea): (Insight text consisting of exactly TWO complete sentences.)\n" +
                    "2. (Main idea): (Insight text consisting of exactly TWO complete sentences.)\n" +
                    "3. (Main idea): (Insight text consisting of exactly TWO complete sentences.)\n" +
                    "Do NOT include any other explanation or text."
        )
        return builder.toString()
    }

    class GenAIViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val appContext = context.applicationContext

        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GenAIViewModel(appContext) as T
        }
    }
}