package com.fit2081.yanyi33524378

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.fit2081.yanyi33524378.data.AuthManager
import com.fit2081.yanyi33524378.data.UiState
import com.fit2081.yanyi33524378.data.foodIntake.FoodIntakeViewModel
import com.fit2081.yanyi33524378.data.fruit.FruitInfo
import com.fit2081.yanyi33524378.data.fruit.FruitRepository
import com.fit2081.yanyi33524378.data.nutriCoachTip.GenAIViewModel
import com.fit2081.yanyi33524378.data.patients.Patient
import com.fit2081.yanyi33524378.data.patients.PatientViewModel
import kotlinx.coroutines.launch

/**
 * Displays the NutriCoach screen UI.
 *
 * This screen acts as the main interface for the NutriCoach feature,
 * providing personalized nutrition-related tips and insights based on
 * patient data and AI-generated motivational messages.
 *
 * Features include:
 * - Displaying the screen title.
 * - Allowing users to search for fruit nutritional details.
 * - Showing personalized nutrition scores and food intake summaries.
 * - Generating AI-based motivational messages with health tips.
 * - Displaying progress indicators during loading states.
 * - Showing error messages or results from the AI prompt.
 *
 * @param innerPadding Padding applied by the parent layout (e.g., Scaffold).
 * @param foodIntakeViewModel ViewModel providing food intake data for the patient.
 * @param genAIViewModel ViewModel handling AI-generated nutrition tips and messages.
 */
@Composable
fun NutriCoachScreen(
    innerPadding: PaddingValues,
    patientViewModel: PatientViewModel,
    foodIntakeViewModel: FoodIntakeViewModel,
    genAIViewModel: GenAIViewModel
)
{
    val placeholderResult = stringResource(R.string.results_placeholder)
    var result by rememberSaveable { mutableStateOf(placeholderResult) }
    val uiState by genAIViewModel.tipsUiState.collectAsState()

    var fruitName by remember { mutableStateOf("") }
    var fruitInfo by remember { mutableStateOf<FruitInfo?>(null) }
    var detailsAttempted by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    val repository = FruitRepository()
    val coroutineScope = rememberCoroutineScope()

    val patientId = AuthManager.getPatientId()
    if (patientId == null) {
        return
    }

    val allTips by genAIViewModel.getTipsForPatient(patientId).collectAsState(initial = emptyList())

    val aPatient = remember { mutableStateOf<Patient?>(null) }
    val patientValue = aPatient.value

    LaunchedEffect(patientId) {
        val fetchedPatient = patientViewModel.getPatient(patientId)
        aPatient.value = fetchedPatient
    }

    val foodHistory by foodIntakeViewModel
        .getFoodHistory(patientId)
        .collectAsState(initial = emptyList())

    val foodIntake = foodHistory.firstOrNull()

    val patientNutritionDetails = """
        Patient Nutrition Details:
        - Sex: ${patientValue?.sex ?: "Unknown"}
        - Fruit Score: ${patientValue?.fruitScore ?: 0f}
        - Fruit Serving Size: ${patientValue?.fruitServeSize ?: 0f}
        - Fruit Variation Score: ${patientValue?.fruitVariationScore ?: 0f}
        - Vegetable Score: ${patientValue?.vegetableScore ?: 0f}
        - Grains and Cereal Score: ${patientValue?.grainsAndCerealScore ?: 0f}
        - Whole Grains Score: ${patientValue?.wholeGrainsScore ?: 0f}
        - Meat and Alternatives Score: ${patientValue?.meatAndAlternativesScore ?: 0f}
        - Dairy and Alternatives Score: ${patientValue?.dairyAndAlternativesScore ?: 0f}
        - Water Score: ${patientValue?.waterScore ?: 0f}
        - Saturated Fat Score: ${patientValue?.saturatedFatScore ?: 0f}
        - Unsaturated Fat Score: ${patientValue?.unsaturatedFatScore ?: 0f}
        - Sodium Score: ${patientValue?.sodiumScore ?: 0f}
        - Sugar Score: ${patientValue?.sugarScore ?: 0f}
        - Alcohol Score: ${patientValue?.alcoholScore ?: 0f}
        - Discretionary Score: ${patientValue?.discretionaryScore ?: 0f}
        - Total HEIFA Score: ${patientValue?.totalScore ?: 0f}
        
    """.trimIndent()

    val foodIntakeDetails = buildString {
        append("Food Intake Summary:\n")
        foodIntake?.let {
            append("Patient can eat Fruits: ${it.fruits}\n")
            append("Patient can eat Vegetables: ${it.vegetables}\n")
            append("Patient can eat Grains: ${it.grains}\n")
            append("Patient can eat Red Meat: ${it.redMeat}\n")
            append("Patient can eat Seafood: ${it.seafood}\n")
            append("Patient can eat Poultry: ${it.poultry}\n")
            append("Patient can eat Fish: ${it.fish}\n")
            append("Patient can eat Eggs: ${it.eggs}\n")
            append("Patient can eat Nuts: ${it.nuts}\n")

            append("Best fit persona: ${it.selectedPersona}\n")
            append("Meal Time: ${it.mealTime}\n")
            append("Sleep Time: ${it.sleepTime}\n")
            append("Wake Time: ${it.wakeTime}\n")
        } ?: append("No food intake recorded.")
    }

    val fullFixedPrompt = """
        $patientNutritionDetails
        $foodIntakeDetails
        
        Using the full nutrition profile above, write a short, engaging health message for this person.
    
        • Highlight what they're doing well  
        • Gently point out what could be improved  
        • Suggest 1-2 actionable tips based on their scores  
        • Keep it positive and friendly  
        • Give different message every time 
        • Include 2-3 relevant food or health emojis  
        • Message should be under 60 words
        • Give some emoji
    """.trimIndent()

    var imageUrl by remember { mutableStateOf("")}

    val fruitServeSize = aPatient.value?.fruitServeSize ?: 0f
    val fruitVariationScore = aPatient.value?.fruitVariationScore ?: 0f
    val isFruitScoreOptimal = fruitServeSize >= 2 && fruitVariationScore >= 2

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NutriCoach",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 25.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (!isFruitScoreOptimal) {
                    Text(
                        text = "Fruit Name",
                        textAlign = TextAlign.Left,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = fruitName,
                            onValueChange = {
                                fruitName = it
                                detailsAttempted = false
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = "Type a fruit name...",
                                    color = Color.Gray
                                )
                            }
                        )

                        Button(
                            onClick = {
                                detailsAttempted = true
                                coroutineScope.launch {
                                    fruitInfo = repository.getFruitInfo(fruitName)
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
                                contentDescription = "Details Icon",
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Details",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (detailsAttempted && fruitInfo == null) {
                        Text(
                            text = "Please insert a valid fruit name",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfoText("family", fruitInfo?.family ?: "")
                            InfoText("calories", "${fruitInfo?.nutritions?.calories ?: ""}")
                            InfoText("fat", "${fruitInfo?.nutritions?.fat ?: ""}")
                            InfoText("sugar", "${fruitInfo?.nutritions?.sugar ?: ""}")
                            InfoText("carbohydrates", "${fruitInfo?.nutritions?.carbohydrates ?: ""}")
                            InfoText("protein", "${fruitInfo?.nutritions?.protein ?: ""}")
                        }
                    }
                }
                else {
                    imageUrl = "https://picsum.photos/600/400"
                    if (imageUrl.isNotEmpty()) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Random Image",
                            modifier = Modifier.size(200.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            genAIViewModel.sendPrompt(fullFixedPrompt, patientId)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF800080),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Message Icon",
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Motivational Message (AI)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                if (uiState is UiState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    var textColor = MaterialTheme.colorScheme.onSurface
                    if (uiState is UiState.Error) {
                        textColor = MaterialTheme.colorScheme.error
                        result = (uiState as UiState.Error).errorMessage
                    } else if (uiState is UiState.Success) {
                        textColor = MaterialTheme.colorScheme.onSurface
                        result = (uiState as UiState.Success).outputText
                    }
                    Text(
                        text = result,
                        textAlign = TextAlign.Start,
                        color = textColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))


                if (showDialog) {
                    AlertDialog(
                        onDismissRequest = { showDialog = false },
                        confirmButton = {
                            Button(onClick = { showDialog = false },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF800080),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Dismiss")
                            }
                        },
                        title = { Text("AI Tips") },
                        text = {
                            if (allTips.isEmpty()) {
                                Text("No tips found.")
                            } else {
                                Box(
                                    modifier = Modifier
                                        .width(400.dp)
                                        .height(500.dp)
                                ) {
                                    LazyColumn {
                                        items(allTips.size) { index ->
                                            val tip = allTips[index]
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                elevation = CardDefaults.cardElevation(
                                                    defaultElevation = 4.dp
                                                )
                                            ) {
                                                Text(
                                                    text = tip.savedTipText,
                                                    modifier = Modifier
                                                        .padding(12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
            }
            Button(
                onClick = {showDialog = true},
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            ) {
                Text("Show All Tips")
            }
        }
    }
}

/**
 * A composable function that displays a labeled piece of information inside a bordered surface.
 *
 * The layout consists of a label on the left in bold, followed by a colon, then the associated text on the right.
 * The entire row is placed inside a surface with a rounded border and subtle shadow.
 *
 * @param label The label text to display on the left side (e.g., "Name", "Email").
 * @param text The main text content corresponding to the label.
 * @param modifier Modifier to be applied to the outer Surface composable (optional).
 * @param borderColor The color of the border around the surface. Default is LightGray.
 * @param padding The inner padding around the Row content inside the surface. Default is 4.dp.
 * @param labelWidth The fixed width allocated to the label text. Default is 180.dp.
 */
@Composable
fun InfoText(
    label: String,
    text: String,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.LightGray,
    padding: Dp = 4.dp,
    labelWidth: Dp = 180.dp
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(4.dp)),
        color = Color.White,
        shape = RoundedCornerShape(4.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(padding),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = label,
                modifier = Modifier.width(labelWidth),
                fontWeight = FontWeight.Bold
            )
            Text(text = ": ", modifier = Modifier.width(12.dp))
            Text(text = text)
        }
    }
}