package com.fit2081.yanyi33524378

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.fit2081.yanyi33524378.data.UiState
import com.fit2081.yanyi33524378.data.nutriCoachTip.GenAIViewModel
import com.fit2081.yanyi33524378.data.patients.Patient
import com.fit2081.yanyi33524378.data.patients.PatientViewModel
import kotlin.math.roundToInt

/**
 * ClinicianDashboard is the main screen composable that displays the clinician's dashboard.
 *
 * It shows average HEIFA scores for male and female patients across different categories,
 * a button to trigger AI data pattern detection, and a list of AI-generated insights.
 *
 * @param innerPadding Padding values applied to the screen content.
 * @param navController NavController used for navigation between screens.
 * @param patientViewModel ViewModel providing patient data including HEIFA scores.
 * @param genAIViewModel ViewModel responsible for AI data pattern detection and response handling.
 */
@Composable
fun ClinicianDashboard(
    innerPadding: PaddingValues,
    navController: NavHostController,
    patientViewModel: PatientViewModel,
    genAIViewModel: GenAIViewModel
)
{
    val patientList by patientViewModel.allPatients.collectAsState(initial = emptyList())

    val averageMaleHeifaScore = patientList
        .filter { it.sex == "Male" }
        .map { it.totalScore }
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?.let { (it * 10).roundToInt() / 10f } ?: 0f

    val averageFemaleHeifaScore = patientList
        .filter { it.sex == "Female" }
        .map { it.totalScore }
        .takeIf { it.isNotEmpty() }
        ?.average()
        ?.let { (it * 10).roundToInt() / 10f } ?: 0f

    val uiState by genAIViewModel.dataPatternUiState.collectAsState()


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Text(
                text = "Clinician Dashboard",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoText(
                label = "Average HEIFA (Male)",
                text = "$averageMaleHeifaScore",
                labelWidth = 200.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoText(
                label = "Average HEIFA (Female)",
                text = "$averageFemaleHeifaScore",
                labelWidth = 200.dp
            )


            HorizontalDivider(
                color = Color.Black.copy(alpha = 0.2f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (patientList.isNotEmpty()) {
                        val prompt = genAIViewModel.buildPatientDataPrompt(patientList)
                        genAIViewModel.sendDataPrompt(prompt)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Find Icon",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Find Data Pattern",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            when (uiState) {
                is UiState.Loading -> {
                    CircularProgressIndicator()
                }
                is UiState.Success -> {
                    val response = (uiState as UiState.Success).outputText

                    PatternCardList(patientViewModel,responseText = response)
                }
                is UiState.Error -> {
                    Text("Failed to load patterns. Please try again.", color = Color.Red)
                }
                else -> {}
            }
        }

        Button(
            onClick = { navController.navigate("Settings")},
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF800080),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Done")
        }
    }
}

/**
 * PatternCardList shows a vertically scrollable list of AI-generated insight texts.
 *
 * When the user taps an insight, a dialog opens displaying a simple bar chart
 * comparing average scores of male and female patients related to that insight keyword.
 *
 * @param patientViewModel ViewModel providing patient data for score calculations.
 * @param responseText The AI response containing generated insights as a single string.
 * @param modifier Modifier used to style the composable.
 */
@Composable
fun PatternCardList(patientViewModel: PatientViewModel, responseText: String, modifier: Modifier = Modifier) {

    val patientList by patientViewModel.allPatients.collectAsState(initial = emptyList())
    val scrollState = rememberScrollState()

    var nutritionKeyword by remember { mutableStateOf<String?>(null)}

    var showDialog by remember { mutableStateOf(false) }

    val insights = responseText.lines()
        .filter { it.trim().isNotEmpty() }
        .filter { it.matches(Regex("""\d+\.\s*\(.*?\):.*""")) }
        .map { line ->
            val match = Regex("""\d+\.\s*\((.*?)\):\s*(.*)""").find(line)
            if (match != null) {
                val (mainIdea, insightText) = match.destructured
                mainIdea to insightText
            } else {
                "" to line
            }
        }

    nutritionKeyword?.let { keyword ->
        val (maleAverage, femaleAverage) = getAverageScoreForKeyword(patientList, keyword)
        if (showDialog) {
            AlertDialog(
                onDismissRequest = {
                    nutritionKeyword = null
                    showDialog = false
                                   },
                title = { Text("Average ${keyword.replaceFirstChar { it.uppercase() }} Scores") },
                text = {
                    SimpleBarChart(maleAverage = maleAverage, femaleAverage = femaleAverage)
                },
                confirmButton = {
                    Button(
                        onClick = { showDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF800080),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Dismiss")
                    }
                },
                modifier = Modifier.heightIn(min = 300.dp)
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        insights.forEach { (mainIdea, insightText) ->
            val keyword = extractKeywordsFromAI("$mainIdea $insightText").firstOrNull()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .clickable(enabled = keyword != null) {
                        keyword?.let {nutritionKeyword = it
                        showDialog = true
                        }
                    },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                                append(mainIdea)
                                append(": ")
                            }
                            append(insightText)
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
                    )
                }
            }
        }
    }
}

/**
 * extractAIKeywords parses a given AI insight text to extract one or more keywords
 * that are used to filter patient scores for analysis.
 *
 * Keywords are matched against predefined categories such as "cognitive", "affective", etc.
 *
 * @param mainIdea The AI insight text to analyze.
 * @return A list of keywords found in the insight text for further processing.
 */
fun extractKeywordsFromAI(mainIdea: String): List<String> {
    val keywords = listOf("discretionary","fruit", "vegetable", "grains and cereal", "whole grains", "meat", "dairy", "sodium", "alcohol", "water", "sugar", "saturated fat", "unsaturated fat", "heifatotalscoremale", "heifatotalscorefemale")
    val lowerCaseMainIdea = mainIdea.lowercase()

    return keywords.filter { lowerCaseMainIdea.contains(it)}
}


/**
 * getScore retrieves the HEIFA score of a patient for a given category keyword.
 *
 * It maps the keyword to the corresponding HEIFA score property in the patient data.
 *
 * @param patient The patient object containing HEIFA scores.
 * @param keyword The category keyword to look up.
 * @return The score value as a Float; returns 0.0 if keyword not recognized.
 */
fun getPatientScore(patient: Patient, keyword: String): Float {
    return when (keyword) {
        "discretionary" -> patient.discretionaryScore
        "fruit" -> patient.fruitScore
        "vegetable" -> patient.vegetableScore
        "grains and cereal" -> patient.grainsAndCerealScore
        "whole grains" -> patient.wholeGrainsScore
        "meat" -> patient.meatAndAlternativesScore
        "diary" -> patient.dairyAndAlternativesScore
        "sodium" -> patient.sodiumScore
        "alcohol" -> patient.alcoholScore
        "water" -> patient.waterScore
        "sugar" -> patient.sugarScore
        "saturated fat" -> patient.saturatedFatScore
        "unsaturated fat" -> patient.unsaturatedFatScore
        "heifatotalscore" -> patient.totalScore
        else -> 0f
    }
}

/**
 * getAverageScoreForKeyword calculates the average HEIFA scores for male and female patients
 * filtered by a specific keyword.
 *
 * It processes the patient list to compute separate averages for male and female groups.
 *
 * @param patients The list of patients to analyze.
 * @param keyword The category keyword used to filter scores.
 * @return A Pair containing the average male score and average female score respectively.
 */
fun getAverageScoreForKeyword(patients: List<Patient>, keyword: String): Pair<Float, Float> {
    val maleScores = patients.map {getPatientScore(it, keyword)}
    val femaleScores = patients.map {getPatientScore(it, keyword)}

    val maleAvg = if (maleScores.isNotEmpty()) maleScores.average().toFloat() else 0f
    val femaleAvg = if (femaleScores.isNotEmpty()) femaleScores.average().toFloat() else 0f

    return Pair(maleAvg, femaleAvg)
}

/**
 * SimpleBarChart displays a minimal bar chart showing two values:
 * average score for males and average score for females.
 *
 * The chart uses colored bars and displays numeric values on top.
 *
 * @param maleAverage The average score for male patients.
 * @param femaleAverage The average score for female patients.
 * @param modifier Modifier for layout and styling.
 */
@Composable
fun SimpleBarChart(
    maleAverage: Float,
    femaleAverage: Float,
    modifier: Modifier = Modifier
) {
    val maxScore = maxOf(maleAverage, femaleAverage, 1f)
    val barWidth = 30.dp
    val barMaxHeight = 120.dp
    val totalHeight = 200.dp

    Box(
        modifier = modifier
            .width(200.dp)
            .height(totalHeight)
            .border(1.dp, Color.Gray)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barMaxHeight),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                listOf("Male" to maleAverage, "Female" to femaleAverage).forEach { (label, value) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Box(
                            modifier = Modifier
                                .width(barWidth)
                                .fillMaxHeight(value / maxScore)
                                .background(if (label == "Male") Color.Red else Color.Blue)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("Male" to maleAverage, "Female" to femaleAverage).forEach { (label, value) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("%.1f".format(value), style = MaterialTheme.typography.bodySmall)
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}