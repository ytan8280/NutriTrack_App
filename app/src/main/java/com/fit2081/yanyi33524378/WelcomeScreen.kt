package com.fit2081.yanyi33524378

import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.fit2081.yanyi33524378.data.AuthManager
import com.fit2081.yanyi33524378.data.patients.PatientViewModel
import com.fit2081.yanyi33524378.initializer.DatabaseInitializer
import com.fit2081.yanyi33524378.ui.theme.YanYi33524378Theme
import kotlinx.coroutines.launch

/**
 * WelcomeScreen is the entry point of the NutriTrack app.
 *
 * This activity initializes the authentication system and patient data model,
 * sets up the application theme, and displays the welcome UI using Jetpack Compose.
 *
 * On the first launch, the app initializes the database with default content.
 * The screen presents the app branding, a health disclaimer, and a navigation button
 * that routes users to the appropriate activity based on login and questionnaire status:
 * - Logged in & completed questionnaire → MainActivity
 * - Logged in only → FoodIntakeQuestionnaire
 * - Not logged in → LoginActivity
 */
class WelcomeScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AuthManager.init(applicationContext)
        enableEdgeToEdge()
        val patientViewModel: PatientViewModel = ViewModelProvider(
            this, PatientViewModel.PatientViewModelFactory(this@WelcomeScreen)
        )[PatientViewModel::class.java]

        lifecycleScope.launch {
            DatabaseInitializer(this@WelcomeScreen).initializeFirstLaunch(patientViewModel)
        }
        setContent {
            YanYi33524378Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WelcomingScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/**
 * WelcomingScreen defines the UI of the welcome page using Jetpack Compose.
 *
 * The screen includes:
 * - App title ("NutriTrack")
 * - App logo
 * - Health and nutrition disclaimer
 * - Login button that navigates to a different screen based on the user’s authentication status
 * - Footer crediting the app designer
 *
 * Navigation Logic:
 * - If the user is logged in and has completed the questionnaire, navigate to [MainActivity]
 * - If logged in but questionnaire not completed, navigate to [FoodIntakeQuestionnaire]
 * - If not logged in, navigate to [LoginActivity]
 *
 * @param modifier A [Modifier] for styling the root container
 */
@Preview(showBackground = true)
@Composable
fun WelcomingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("app_prefs", MODE_PRIVATE) }

    val userId = AuthManager._userId.value
    val isLoggedIn = userId != null
    val hasFilledQuestionnaire = sharedPrefs.getBoolean("hasFilledQuestionnaire", false)

    val intent = when {
        isLoggedIn && hasFilledQuestionnaire -> Intent(context, MainActivity::class.java)
        isLoggedIn -> Intent(context, FoodIntakeQuestionnaire::class.java)
        else -> Intent(context, LoginActivity::class.java)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "NutriTrack",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(top = 32.dp)
            )

            androidx.compose.foundation.Image(
                painter = painterResource(id = R.drawable.nutritrack),
                contentDescription = "Fit Logo",
                modifier = Modifier.size(200.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            val disclaimer =
                "This app provides general health and nutrition information for " +
                        "educational purposes only. It is not intended as medical advice, " +
                        "diagnosis, or treatment. Always consult a qualified healthcare " +
                        "professional before making any changes to your diet, exercise, or " +
                        "health regimen. " +
                        "Use this app at your own risk. " +
                        "If you’d like to an Accredited Practicing Dietitian (APD), please " +
                        "visit the Monash Nutrition/Dietetics Clinic (discounted rates for students):\n" +
                        "https://www.monash.edu/medicine/scs/nutrition/clinics/nutrition"

            Text(
                text = disclaimer,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF800080))
            ) {
                Text("Login")
            }

            Spacer(modifier = Modifier.height(96.dp))

            val design =
                "Designed with ❤\uFE0F by Tan Yan Yi (33524378)"
            Text(
                text = design
            )

        }

    }

}
