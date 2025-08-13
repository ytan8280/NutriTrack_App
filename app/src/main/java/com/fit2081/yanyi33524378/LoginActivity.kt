package com.fit2081.yanyi33524378

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.yanyi33524378.data.AuthManager
import com.fit2081.yanyi33524378.data.foodIntake.FoodIntakeViewModel
import com.fit2081.yanyi33524378.data.patients.Patient
import com.fit2081.yanyi33524378.data.patients.PatientViewModel
import com.fit2081.yanyi33524378.ui.theme.YanYi33524378Theme
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * The entry point for the login screen of the application.
 *
 * This activity allows users to select their user ID (provided by a clinician) and enter their password.
 * After successful authentication, users are directed either to the food intake questionnaire (if it's their first login)
 * or to the main activity.
 *
 * User credentials are verified using the [PatientViewModel], and login state is persisted using SharedPreferences.
 */
class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val patientViewModel: PatientViewModel = ViewModelProvider(
                this, PatientViewModel.PatientViewModelFactory(this@LoginActivity)
            )[PatientViewModel::class.java]

            val foodIntakeViewModel: FoodIntakeViewModel = ViewModelProvider(
                this, FoodIntakeViewModel.FoodIntakeViewModelFactory(this@LoginActivity)
            )[FoodIntakeViewModel::class.java]
            YanYi33524378Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    LoginScreen(modifier = Modifier.padding(paddingValues),
                                patientViewModel = patientViewModel,
                                foodIntakeViewModel = foodIntakeViewModel
                        )
                }
            }
        }
    }
}

/**
 * Composable function that displays the login screen UI.
 *
 * Allows users to:
 * - Select a pre-registered user ID from a dropdown list.
 * - Enter a password with optional visibility toggle.
 * - Attempt to log in and navigate to the appropriate activity based on existing food intake history.
 * - Register a new account via the Register button.
 *
 * @param modifier Modifier for UI customization.
 * @param patientViewModel ViewModel instance for accessing patient-related data.
 * @param foodIntakeViewModel ViewModel instance for accessing food intake history.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    patientViewModel: PatientViewModel,
    foodIntakeViewModel: FoodIntakeViewModel
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val patients by patientViewModel.allPatients.collectAsState(initial = emptyList())
    val userIdVerification by patientViewModel.userIDVerification.collectAsState()

    val editor = context.getSharedPreferences("app_prefs", MODE_PRIVATE).edit()

    var selectedId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var isLoggedIn = remember { mutableStateOf(false)}
    var idError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf("") }

    var passwordIsVisible by remember { mutableStateOf(false) }

    var patientIdList = patients.map { it.userId }

    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(userIdVerification) {
        idError = (userIdVerification == false)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Log in",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedId,
                    onValueChange = { },
                    label = { Text("My ID (Provided by your Clinician)") },
                    readOnly = true,
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    patientIdList.forEach { id ->
                        DropdownMenuItem(
                            text = { Text(text = id) },
                            onClick = {
                                selectedId = id
                                expanded = false
                                patientViewModel.verifyUserId(selectedId)
                            }
                        )
                    }
                }
            }

            if (idError) {
                Text(
                    text = "ID do not match",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = it.length < 6
                },
                label = { Text("Password") },
                isError = passwordError,
                visualTransformation = if (passwordIsVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if(passwordIsVisible)
                        Icons.Filled.Visibility
                    else Icons.Filled.VisibilityOff

                    IconButton(onClick = { passwordIsVisible = ! passwordIsVisible}) {
                        Icon(imageVector = image, contentDescription = if (passwordIsVisible) "Hide password" else "Show password")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (passwordError) {
                Text(
                    text = "Password must be at least 6 characters",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            val advice =
                "This app is only for pre-registered users. Please enter your ID and password or Register to claim your account on your first visit."

            Text(
                text = advice,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (idError == false && passwordError == false){
                        coroutineScope.launch {
                            isLoggedIn.value = patientViewModel.isAuthorized(selectedId, password, patientViewModel)

                            if (isLoggedIn.value) {
                                editor.putBoolean("isLoggedIn", true)
                                editor.apply()

                                AuthManager.login(context, selectedId)

                                Toast.makeText(context, "Login Successful ${selectedId}", Toast.LENGTH_SHORT)
                                    .show()

                                foodIntakeViewModel.getFoodHistory(selectedId).collect{ foodHistory ->
                                    if (foodHistory.isEmpty()) {
                                        context.startActivity(Intent(context, FoodIntakeQuestionnaire::class.java))
                                    } else {
                                        context.startActivity(Intent(context, MainActivity::class.java))
                                    }
                                }

                            } else {
                                loginError = "Invalid credentials."
                            }
                        }
                    } else {
                        loginError = "Please fix the highlighted errors."
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "Continue",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            if (loginError.isNotBlank()) {
                Text(
                    text = loginError,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val intent = Intent(context, RegisterScreen::class.java)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    "Register",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Parses a CSV file from the assets directory and returns a list of [Patient] objects.
 *
 * The file must be located in the `assets` folder and formatted with each line representing a patient.
 * This function is typically used during app initialization or when loading patient data for login.
 *
 * @param context The context from which the function is called.
 * @param fileName The name of the CSV file to be parsed.
 * @return A list of [Patient] entries extracted from the file.
 */

fun parsePatientCsv(context: Context, fileName: String): List<Patient> {
    val patientList = mutableListOf<Patient>()

    try {
        val inputStream = context.assets.open(fileName)
        val reader = BufferedReader(InputStreamReader(inputStream))

        val lines = reader.readLines()
        if (lines.isEmpty()) return patientList

        val headers = lines.first().split(",").map { it.trim()}
        val headerMap = headers.withIndex().associate { it.value to it.index }

        fun getFloat(values: List<String>, column: String): Float =
            values.getOrNull(headerMap[column] ?: -1)?.trim()?.toFloatOrNull() ?:0f

        fun getString(values: List<String>, column: String): String =
            values.getOrNull(headerMap[column] ?: -1)?.trim() ?:""

        fun getFirstColumnValue(values: List<String>, headers: List<String>): String {
            val firstColumn = headers.firstOrNull() ?: return ""
            val index = headers.indexOf(firstColumn)
            return values.getOrNull(index)?.trim() ?: ""
        }

        lines.drop(1).forEach { line ->
            val values = line.split(",")
            if (values.size < headers.size) return@forEach
            val sex = getString(values,"Sex")
            val totalScore = if (sex == "Male") getFloat(values, "HEIFAtotalscoreMale") else getFloat(values, "HEIFAtotalscoreFemale")
            val discretionaryScore = if (sex == "Male") getFloat(values, "DiscretionaryHEIFAscoreMale") else getFloat(values, "DiscretionaryHEIFAscoreFemale")
            val vegetableScore = if (sex == "Male") getFloat(values, "VegetablesHEIFAscoreMale") else getFloat(values, "VegetablesHEIFAscoreFemale")
            val fruitScore = if (sex == "Male") getFloat(values, "FruitHEIFAscoreMale") else getFloat(values, "FruitHEIFAscoreFemale")
            val grainsScore = if (sex == "Male") getFloat(values, "GrainsandcerealsHEIFAscoreMale") else getFloat(values, "GrainsandcerealsHEIFAscoreFemale")
            val wholeGrainsScore = if (sex == "Male") getFloat(values, "WholegrainsHEIFAscoreMale") else getFloat(values, "WholegrainsHEIFAscoreFemale")
            val meatScore = if (sex == "Male") getFloat(values, "MeatandalternativesHEIFAscoreMale") else getFloat(values, "MeatandalternativesHEIFAscoreFemale")
            val dairyScore = if (sex == "Male") getFloat(values, "DairyandalternativesHEIFAscoreMale") else getFloat(values, "DairyandalternativesHEIFAscoreFemale")
            val sodiumScore = if (sex == "Male") getFloat(values, "SodiumHEIFAscoreMale") else getFloat(values, "SodiumHEIFAscoreFemale")
            val alcoholScore = if (sex == "Male") getFloat(values, "AlcoholHEIFAscoreMale") else getFloat(values, "AlcoholHEIFAscoreFemale")
            val waterScore = if (sex == "Male") getFloat(values, "WaterHEIFAscoreMale") else getFloat(values, "WaterHEIFAscoreFemale")
            val sugarScore = if (sex == "Male") getFloat(values, "SugarHEIFAscoreMale") else getFloat(values, "SugarHEIFAscoreFemale")
            val saturatedFatScore = if (sex == "Male") getFloat(values, "SaturatedFatHEIFAscoreMale") else getFloat(values, "SaturatedFatHEIFAscoreFemale")
            val unsaturatedFatScore = if (sex == "Male") getFloat(values, "UnsaturatedFatHEIFAscoreMale") else getFloat(values, "UnsaturatedFatHEIFAscoreFemale")

            val fruitServeSize = getFloat(values, "Fruitservesize")
            val fruitVariationScore = getFloat(values, "Fruitvariationsscore")

            patientList.add(
                Patient(
                    userId = getString(values,"User_ID"),
                    phoneNumber = getFirstColumnValue(values, headers),
                    sex = sex,
                    totalScore = totalScore,
                    discretionaryScore = discretionaryScore,
                    vegetableScore = vegetableScore,
                    fruitScore = fruitScore,
                    fruitServeSize = fruitServeSize,
                    fruitVariationScore = fruitVariationScore,
                    grainsAndCerealScore = grainsScore,
                    wholeGrainsScore = wholeGrainsScore,
                    meatAndAlternativesScore = meatScore,
                    dairyAndAlternativesScore = dairyScore,
                    sodiumScore = sodiumScore,
                    alcoholScore = alcoholScore,
                    waterScore = waterScore,
                    sugarScore = sugarScore,
                    saturatedFatScore = saturatedFatScore,
                    unsaturatedFatScore = unsaturatedFatScore,
                    name = null,
                    password = null
                )
            )
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return  patientList
}