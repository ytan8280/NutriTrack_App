package com.fit2081.yanyi33524378

import android.content.Intent
import android.os.Bundle
import android.os.StrictMode
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.fit2081.yanyi33524378.data.AuthManager
import com.fit2081.yanyi33524378.data.foodIntake.FoodIntakeViewModel
import com.fit2081.yanyi33524378.data.fruit.FruitInfo
import com.fit2081.yanyi33524378.data.fruit.FruitRepository
import com.fit2081.yanyi33524378.data.nutriCoachTip.GenAIViewModel
import com.fit2081.yanyi33524378.data.patients.Patient
import com.fit2081.yanyi33524378.data.patients.PatientViewModel
import com.fit2081.yanyi33524378.data.UiState
import com.fit2081.yanyi33524378.ui.theme.YanYi33524378Theme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * The main activity and entry point of the application.
 *
 * This activity initializes core view models and sets up the app's UI using Jetpack Compose.
 * It applies the application theme and defines the structure using a [Scaffold], which includes
 * a custom bottom navigation bar ([MyBottomAppBar]) and a navigation host ([MyNavHost]) to manage
 * screen transitions.
 *
 * Navigation is handled by a [NavHostController], and each screen has access to shared view models:
 * [PatientViewModel], [FoodIntakeViewModel], and [GenAIViewModel].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val patientViewModel: PatientViewModel = ViewModelProvider(
                this, PatientViewModel.PatientViewModelFactory(this@MainActivity)
            )[PatientViewModel::class.java]

            val foodIntakeViewModel: FoodIntakeViewModel = ViewModelProvider(
                this, FoodIntakeViewModel.FoodIntakeViewModelFactory(this@MainActivity)
            )[FoodIntakeViewModel::class.java]

            val genAIViewModel: GenAIViewModel = ViewModelProvider(
                this, GenAIViewModel.GenAIViewModelFactory(this@MainActivity)
            )[GenAIViewModel::class.java]

            YanYi33524378Theme {
                val navController: NavHostController = rememberNavController()
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        MyBottomAppBar(navController)
                    }) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        MyNavHost(innerPadding, navController, patientViewModel, foodIntakeViewModel, genAIViewModel)
                    }
                }
            }
        }
    }
}

/**
 * Composable for the Home screen of the application.
 *
 * This screen presents a personalized greeting, the user's Food Quality Score, and provides
 * access to edit the food intake questionnaire. It also includes an explanation of what the score represents.
 *
 * The composable retrieves patient data from [PatientViewModel] based on the currently authenticated user,
 * and displays different UI elements based on the retrieved information, such as the user's name, sex,
 * and food quality score.
 *
 * Key Features:
 * - Displays the patient's name and score.
 * - Allows navigation to the questionnaire editing screen.
 * - Includes a visual and textual summary of the food score.
 * - Provides navigation to the Insights screen for more detailed score breakdown.
 *
 * @param innerPadding Padding values from the parent [Scaffold] layout.
 * @param navController A [NavHostController] for handling navigation events.
 * @param patientViewModel A [PatientViewModel] used to load and observe patient data.
 */

@Composable
fun HomeScreen(
    innerPadding: PaddingValues,
    navController: NavHostController,
    patientViewModel: PatientViewModel
) {
    val context = LocalContext.current

    val userId = AuthManager.getPatientId()
    if (userId == null) {
        return
    }

    val aPatient = remember { mutableStateOf<Patient?>(null) }

    LaunchedEffect(userId) {
        val isValidId = patientViewModel.getPatient(userId)
        aPatient.value = isValidId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Hello,",
            textAlign = TextAlign.Left,
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 32.dp)
        )

        val name = aPatient.value?.name ?: "No name entered"

        Text(
            text = "$name",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "You've already filled in your Food intake Questionnaire, but you can change details here:",
                textAlign = TextAlign.Start,
                fontSize = 12.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
            )
            Button(
                onClick = {
                    context.startActivity(Intent(context, FoodIntakeQuestionnaire::class.java))
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ),
                shape = RectangleShape,
                modifier = Modifier
                    .width(100.dp)
                    .height(36.dp)
            ) {
                Text(text = "✍️ Edit")
            }
        }

        Image(
            painter = painterResource(id = R.drawable.food_plate),
            contentDescription = "Food Plate",
            modifier = Modifier.fillMaxWidth()
        )


        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                text = "My Score",
                textAlign = TextAlign.Left,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.weight(1f))

            Text(
                text = "See all scores >",
                fontSize = 16.sp,
                color = Color.Gray,
                modifier = Modifier.clickable {
                    navController.navigate("Insights")
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "⬆\uFE0F Your Food Quality score",
                textAlign = TextAlign.Left,
                fontSize = 20.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            val foodQualityScore = aPatient.value?.totalScore ?: "No total score entered"

            Text(
                text = "$foodQualityScore/100",
                textAlign = TextAlign.Left,
                fontSize = 20.sp,
                color = Color(0xFF388E3C),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        HorizontalDivider(
            color = Color.Black.copy(alpha = 0.2f),
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Text(
            text = "What is the Food Quality Score?",
            textAlign = TextAlign.Left,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = "Your Food Quality Score provides a snapshot of how well your eating patterns " +
                    "align with established food guidelines, helping you identify both strengths and " +
                    "opportunities for improvement in your diet.\n\n" +
                    "The personalized measurement considers various food groups including vegetables, " +
                    "fruits, whole grains, and proteins to give you practical insights for making healthier food choices.",
            textAlign = TextAlign.Start,
            fontSize = 16.sp,
            modifier = Modifier
                .weight(1f)
        )
    }
}

/**
 * Composable for the Insights screen that presents detailed food quality scores to the user.
 *
 * Retrieves the user's dietary scores and personal information via `PatientViewModel` and displays
 * breakdowns for various food categories, such as vegetables, fruits, grains, proteins, fats, and more.
 * The UI includes interactive sliders for each category, an overall food quality score progress bar,
 * and buttons to share the results or navigate to diet improvement tips.
 *
 * Data is dynamically loaded based on the authenticated user's ID.
 *
 * @param innerPadding Padding values from the parent Scaffold layout.
 * @param navController NavHostController used to navigate between app screens.
 * @param patientViewModel ViewModel to fetch patient data and scores.
 */

@Composable
fun InsightsScreen(
    innerPadding: PaddingValues,
    navController: NavHostController,
    patientViewModel: PatientViewModel
) {
    val context = LocalContext.current

    val userId = AuthManager.getPatientId()
    if (userId == null) {
        return
    }

    val aPatient = remember { mutableStateOf<Patient?>(null) }

    LaunchedEffect(userId) {
        val isValidId = patientViewModel.getPatient(userId)
        aPatient.value = isValidId
    }

    val vegetableScore = aPatient.value?.vegetableScore ?: 0f

    val fruitScore = aPatient.value?.fruitScore ?: 0f

    val grainsAndCerealScore = aPatient.value?.grainsAndCerealScore ?: 0f

    val wholeGrainsScore = aPatient.value?.wholeGrainsScore ?: 0f

    val meatAndAlternativesScore = aPatient.value?.meatAndAlternativesScore ?: 0f

    val dairyAndAlternativesScore = aPatient.value?.dairyAndAlternativesScore ?: 0f

    val waterScore = aPatient.value?.waterScore ?: 0f

    val saturatedFatScore = aPatient.value?.saturatedFatScore ?: 0f

    val unsaturatedFatScore = aPatient.value?.unsaturatedFatScore ?: 0f

    val sodiumScore = aPatient.value?.sodiumScore ?: 0f

    val sugarScore = aPatient.value?.sugarScore ?: 0f

    val alcoholScore = aPatient.value?.alcoholScore ?: 0f

    val discretionaryScore = aPatient.value?.discretionaryScore ?: 0f

    val foodQualityScore = aPatient.value?.totalScore ?: 0f

    val totalgrainsAndCerealScore = grainsAndCerealScore + wholeGrainsScore

    val fatScore = unsaturatedFatScore + saturatedFatScore

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Insights: Food Score",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        FoodScoreSlider(
            score = vegetableScore,
            maxScore = 10.0f,
            category = "Vegetables"
        )

        FoodScoreSlider(
            score = fruitScore,
            maxScore = 10.0f,
            category = "Fruits"
        )

        FoodScoreSlider(
            score = totalgrainsAndCerealScore,
            maxScore = 10.0f,
            category = "Grains & Cereals"
        )

        FoodScoreSlider(
            score = meatAndAlternativesScore,
            maxScore = 10.0f,
            category = "Meat & Alternatives"
        )

        FoodScoreSlider(
            score = dairyAndAlternativesScore,
            maxScore = 10.0f,
            category = "Dairy"
        )

        FoodScoreSlider(
            score = waterScore,
            maxScore = 5.0f,
            category = "Water"
        )

        FoodScoreSlider(
            score = fatScore,
            maxScore = 10.0f,
            category = "Fats"
        )

        FoodScoreSlider(
            score = sodiumScore,
            maxScore = 10.0f,
            category = "Sodium"
        )

        FoodScoreSlider(
            score = sugarScore,
            maxScore = 10.0f,
            category = "Sugar"
        )

        FoodScoreSlider(
            score = alcoholScore,
            maxScore = 5.0f,
            category = "Alcohol"
        )

        FoodScoreSlider(
            score = discretionaryScore,
            maxScore = 10.0f,
            category = "Discretionary Foods"
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Total Food Quality Score",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LinearProgressIndicator(
                progress = { foodQualityScore / 100f },
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = Color(0xFF800080),
                trackColor = Color.LightGray.copy(alpha = 0.3f)
            )

            Text(
                text = "${foodQualityScore}/100",
                color = Color(0xFF800080),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val shareText = "My Food Quality Score is $foodQualityScore/100 !\n\n" +
                "Here's my breakdown:\n" +
                "• Vegetables: $vegetableScore/10\n" +
                "• Fruits: $fruitScore/10\n" +
                "• Grains & Cereals: $totalgrainsAndCerealScore/10\n" +
                "• Meat & Alternatives: $meatAndAlternativesScore/10\n" +
                "• Dairy: $dairyAndAlternativesScore/10\n" +
                "• Water: $waterScore/5\n" +
                "• Fats: $fatScore/10\n" +
                "• Sodium: $sodiumScore/10\n" +
                "• Sugar: $sugarScore/10\n" +
                "• Alcohol: $alcoholScore/5\n" +
                "• Discretionary Foods: $discretionaryScore/10\n"

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share your score"))
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ),
                shape = RectangleShape,
                border = BorderStroke(1.dp, Color(0xFF800080)),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    "\uD83D\uDD17 Share with someone",
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = {
                    navController.navigate("Nutricoach")
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ),
                shape = RectangleShape,
                border = BorderStroke(1.dp, Color(0xFF800080)),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "\uD83D\uDE80 Improve my diet!",
                    fontSize = 12.sp
                )
            }
        }
    }
}

/**
 * A composable slider that visually represents a score with a linear progress bar.
 *
 * This component allows you to display a score for a specific food category with a visual representation
 * using a linear progress bar. It also shows the score in a text format alongside the progress bar.
 * The slider's appearance can be customized with colors and text size, while the score is calculated
 * based on the `score` and `maxScore` values provided.
 *
 * @param score The current score for the food category (e.g., score for vegetables, fruits, etc.).
 * @param maxScore The maximum possible score (default value is 100).
 * @param category The name of the food category (e.g., "Vegetables", "Fruits", etc.).
 * @param modifier Modifier to be applied to the `Row` that wraps the content.
 * @param activeColor The color used for the progress bar when it is active (default is purple).
 * @param inactiveColor The color used for the inactive portion of the progress bar (default is light gray).
 * @param fontSize The font size for the category label and score text (default is 14sp).
 */
@Composable
fun FoodScoreSlider(
    score: Float,
    maxScore: Float = 100f,
    category: String,
    modifier: Modifier = Modifier,
    activeColor: Color = Color(0xFF800080),
    inactiveColor: Color = Color.LightGray.copy(alpha = 0.3f),
    fontSize: TextUnit = 14.sp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = category,
            modifier = Modifier.weight(0.3f),
            fontWeight = FontWeight.Medium,
            fontSize = fontSize
        )

        LinearProgressIndicator(
            progress = { score / maxScore },
            modifier = Modifier
                .weight(0.6f)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = activeColor,
            trackColor = inactiveColor,
        )

        Text(
            text = "${score}/${maxScore}",
            color = activeColor,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            modifier = Modifier.weight(0.2f),
            textAlign = TextAlign.End
        )
    }
}

/**
 * Main navigation host composable for the app.
 *
 * Defines the navigation graph and manages screen transitions using a [NavHost].
 * It sets up routes for all major app screens, including Home, Insights, NutriCoach, Settings,
 * Clinician Login, and Clinician Dashboard.
 * Navigation is handled via the provided [navController], and padding from the parent layout
 * is applied to each screen.
 *
 * @param innerPadding Padding values from the enclosing layout (e.g., Scaffold) to ensure consistent UI spacing.
 * @param navController Controller that manages navigation state and screen transitions.
 * @param patientViewModel ViewModel for accessing patient-related data.
 * @param foodIntakeViewModel ViewModel for managing food intake information.
 * @param genAIViewModel ViewModel for handling AI-generated content and logic.
 */
@Composable
fun MyNavHost(innerPadding: PaddingValues, navController: NavHostController, patientViewModel: PatientViewModel, foodIntakeViewModel: FoodIntakeViewModel, genAIViewModel: GenAIViewModel) {
    NavHost(
        navController = navController,
        startDestination = "Home"
    ) {
        composable("Home") {
            HomeScreen(innerPadding, navController, patientViewModel)
        }
        composable("Insights") {
            InsightsScreen(innerPadding, navController, patientViewModel)
        }
        composable("Nutricoach") {
            NutriCoachScreen(innerPadding, patientViewModel, foodIntakeViewModel, genAIViewModel)
        }
        composable("Settings") {
            SettingsScreen(innerPadding, navController, patientViewModel)
        }
        composable("ClinicianLogin") {
            ClinicianLoginScreen(innerPadding, navController)
        }
        composable("ClinicianDashboard") {
            ClinicianDashboard(innerPadding, navController, patientViewModel, genAIViewModel)
        }
    }
}

/**
 * Composable that defines the bottom navigation bar of the app.
 *
 * This bottom navigation bar allows users to navigate between key screens of the app: Home, Insights,
 * NutriCoach, and Settings. The active item is visually highlighted, and the navigation actions are
 * triggered when users tap on an item.
 *
 * @param navController The NavHostController used to navigate between the screens.
 */
@Composable
fun MyBottomAppBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items = listOf("Home", "Insights", "Nutricoach", "Settings")

    val selectedItem = items.indexOfFirst { it == currentRoute }.takeIf { it >= 0 } ?: 0

    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(Color.Red),
        tonalElevation = 0.dp,
        containerColor = Color.White.copy(alpha = 0.95f)
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                icon = {
                        when (item) {
                            "Home" -> Icon(Icons.Filled.Home, contentDescription = "Home", modifier = Modifier.size(28.dp))
                            "Insights" -> Icon(painter = painterResource(R.drawable.insights), contentDescription = "Insights", modifier = Modifier.size(28.dp))
                            "Nutricoach" -> Icon(painter = painterResource(R.drawable.nutricoach), contentDescription = "NutriCoach", modifier = Modifier.size(28.dp))
                            "Settings" -> Icon(Icons.Filled.Settings, contentDescription = "Settings", modifier = Modifier.size(28.dp))
                        }
                },
                label = {
                    Text(item, fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
                },
                selected = selectedItem == index,
                onClick = {
                    navController.navigate(item) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF800080),
                    unselectedIconColor = Color.Gray,
                    selectedTextColor = Color(0xFF800080),
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color.Transparent
                ) ,
                modifier = Modifier.padding(vertical = 0.dp)
            )
        }
    }
}
