package com.fit2081.yanyi33524378

import androidx.compose.material3.AlertDialog
import android.app.TimePickerDialog
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.yanyi33524378.data.AuthManager
import com.fit2081.yanyi33524378.data.foodIntake.FoodIntake
import com.fit2081.yanyi33524378.data.foodIntake.FoodIntakeViewModel
import com.fit2081.yanyi33524378.ui.theme.YanYi33524378Theme

/**
 * The [FoodIntakeQuestionnaire] activity is the entry point for the food intake questionnaire screen.
 *
 * This activity initializes the [FoodIntakeViewModel] and sets up the UI using Jetpack Compose.
 * It uses a [Scaffold] layout to host the [FoodQuestionnaire] composable, which renders the questionnaire content.
 */
class FoodIntakeQuestionnaire : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val foodIntakeViewModel: FoodIntakeViewModel = ViewModelProvider(
                this, FoodIntakeViewModel.FoodIntakeViewModelFactory(this@FoodIntakeQuestionnaire)
            )[FoodIntakeViewModel::class.java]

            YanYi33524378Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    FoodQuestionnaire(
                        modifier = Modifier.padding(paddingValues),
                        foodIntakeViewModel
                    )
                }
            }
        }
    }
}

/**
 * FoodQuestionnaire displays the main content for the user's food intake survey.
 *
 * It includes:
 * - Checkboxes for selecting consumed food categories
 * - A dropdown and buttons to select a user persona
 * - Time pickers for meal, sleep, and wake times
 * - State management using Compose and Database for persistent storage
 *
 * @param modifier Modifier used for layout customization from parent composables.
 * @param foodIntakeViewModel ViewModel instance for accessing food intake history.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodQuestionnaire(
    modifier: Modifier = Modifier,
    foodIntakeViewModel: FoodIntakeViewModel
){
    val context = LocalContext.current

    val patientId = AuthManager.getPatientId()
    if (patientId == null) {
        return
    }
    val foodHistory by foodIntakeViewModel.getFoodHistory(patientId).collectAsState(initial = emptyList())

    val latestIntake = foodHistory.lastOrNull()

    val editor = context.getSharedPreferences("app_prefs", MODE_PRIVATE).edit()

    var fruits by remember { mutableStateOf(false) }
    var vegetables by remember { mutableStateOf(false) }
    var grains by remember { mutableStateOf(false) }
    var redmeat by remember { mutableStateOf(false) }
    var seafood by remember { mutableStateOf(false) }
    var poultry by remember { mutableStateOf(false) }
    var fish by remember { mutableStateOf(false) }
    var eggs by remember { mutableStateOf(false) }
    var nuts by remember { mutableStateOf(false) }

    val personaList = listOf(
        "Health Devotee",
        "Mindful Eater",
        "Wellness Striver",
        "Balance Seeker",
        "Health Procrastinator",
        "Food Carefree"
    )

    var selectedPersona by remember { mutableStateOf("") }
    var selectedPersonaMessage by remember { mutableStateOf("") }
    var selectedPersonaImage by remember { mutableStateOf(0) }

    var bestPersona by remember {
        mutableStateOf("")
    }

    var expanded by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    val mealTime = remember { mutableStateOf("⏰ 0:00") }
    val sleepTime = remember { mutableStateOf("⏰ 0:00") }
    val wakeTime = remember { mutableStateOf("⏰ 0:00") }

    val validateForm = {
        val anyFoodFilled = fruits || vegetables || grains || redmeat ||
                            seafood || poultry || fish || eggs || nuts

        anyFoodFilled &&
                bestPersona.isNotBlank() &&
                mealTime.value.isNotBlank() &&
                sleepTime.value.isNotBlank() &&
                wakeTime.value.isNotBlank()
    }

    LaunchedEffect(latestIntake) {
        latestIntake?.let {
            fruits = it.fruits
            vegetables = it.vegetables
            grains = it.grains
            redmeat = it.redMeat
            seafood = it.seafood
            poultry = it.poultry
            fish = it.fish
            eggs = it.eggs
            nuts = it.nuts
            bestPersona = it.selectedPersona
            mealTime.value = it.mealTime.ifEmpty { "⏰ 0:00" }
            sleepTime.value = it.sleepTime.ifEmpty { "⏰ 0:00" }
            wakeTime.value = it.wakeTime.ifEmpty { "⏰ 0:00" }
        }
    }

    var mealTimePickerDialog = TimePickerFun(mealTime, listOf(sleepTime.value, wakeTime.value))
    var sleepTimePickerDialog = TimePickerFun(sleepTime, listOf(mealTime.value, wakeTime.value))
    var wakeTimePickerDialog = TimePickerFun(wakeTime, listOf(mealTime.value, sleepTime.value))

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Text(
                text = "Food Intake Questionnaire",
                fontSize = 25.sp,
                modifier = Modifier.padding(top = 25.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Tick all the food categories you can eat",
                textAlign = TextAlign.Left,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            )
            {
                Checkbox(
                    checked = fruits,
                    onCheckedChange = { fruits = it }
                )
                Text(
                    text = "Fruits",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )


                Checkbox(
                    checked = vegetables,
                    onCheckedChange = { vegetables = it },
                )
                Text(
                    text = "Vegetables",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )


                Checkbox(
                    checked = grains,
                    onCheckedChange = { grains = it },
                )
                Text(
                    text = "Grains",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            )
            {
                Checkbox(
                    checked = redmeat,
                    onCheckedChange = { redmeat = it },
                )
                Text(
                    text = "Red Meat",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )


                Checkbox(
                    checked = seafood,
                    onCheckedChange = { seafood = it },
                )
                Text(
                    text = "Seafood",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )


                Checkbox(
                    checked = poultry,
                    onCheckedChange = { poultry = it },
                )
                Text(
                    text = "Poultry",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = fish,
                    onCheckedChange = { fish = it },
                )
                Text(
                    text = "Fish",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

                Checkbox(checked = eggs,
                    onCheckedChange = { eggs = it },
                )
                Text(
                    text = "Eggs",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

                Checkbox(
                    checked = nuts,
                    onCheckedChange = { nuts = it },
                )
                Text(
                    text = "Nuts/Seeds",
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )

            }


            Text(
                text = "Your Persona",
                textAlign = TextAlign.Left,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "People can be broadly classified into 6 different types based on " +
                        "their eating preferences. Click on each button below to find out " +
                        "the different types, and select the type that best fits you!",
                textAlign = TextAlign.Left,
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = {
                    selectedPersona = "Health Devotee"
                    selectedPersonaMessage = "I’m passionate about healthy eating & health plays a big part in my life. " +
                            "I use social media to follow active lifestyle personalities or get new recipes/exercise ideas. " +
                            "I may even buy superfoods or follow a particular type of diet. I like to think I am super healthy."
                    selectedPersonaImage = R.drawable.health_devotee
                    bestPersona = "Health Devotee"
                    showDialog = true
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF800080),
                        contentColor = Color.White
                    ),
                    shape = RectangleShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = "Health Devotee", fontSize = 14.sp)
                }

                Button(onClick = {
                    selectedPersona = "Mindful Eater"
                    selectedPersonaMessage = "I’m health-conscious and being healthy and eating healthy is important to me. " +
                            "Although health means different things to different people, I make conscious lifestyle decisions " +
                            "about eating based on what I believe healthy means. I look for new recipes and healthy eating information on social media."
                    selectedPersonaImage = R.drawable.mindful_eater
                    bestPersona = "Mindful Eater"
                    showDialog = true
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF800080),
                        contentColor = Color.White
                    ),
                    shape = RectangleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ){
                    Text(text = "Mindful Eater", fontSize = 14.sp)
                }

                Button(onClick = {
                    selectedPersona = "Wellness Striver"
                    selectedPersonaMessage = "I aspire to be healthy (but struggle sometimes). Healthy eating is hard work! " +
                            "I’ve tried to improve my diet, but always find things that make it difficult to stick with the changes. " +
                            "Sometimes I notice recipe ideas or healthy eating hacks, and if it seems easy enough, I’ll give it a go."
                    selectedPersonaImage = R.drawable.wellness_striver
                    bestPersona = "Wellness Striver"
                    showDialog = true
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF800080),
                        contentColor = Color.White
                    ),
                    shape = RectangleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = "Wellness Striver", fontSize = 14.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = {
                    selectedPersona = "Balance Seeker"
                    selectedPersonaMessage = "I try and live a balanced lifestyle, and I think that all foods are okay in moderation. " +
                            "I shouldn’t have to feel guilty about eating a piece of cake now and again. I get all sorts of inspiration " +
                            "from social media like finding out about new restaurants, fun recipes and sometimes healthy eating tips."
                    selectedPersonaImage = R.drawable.balance_seeker
                    bestPersona = "Balance Seeker"
                    showDialog = true
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF800080),
                        contentColor = Color.White
                    ),
                    shape = RectangleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = "Balance Seeker", fontSize = 14.sp)
                }
                Button(onClick = {
                    selectedPersona = "Health Procrastinator"
                    selectedPersonaMessage = "I’m contemplating healthy eating but it’s not a priority for me right now. I know the " +
                            "basics about what it means to be healthy, but it doesn’t seem relevant to me right now. I have taken a " +
                            "few steps to be healthier but I am not motivated to make it a high priority because I have too many other things " +
                            "going on in my life."
                    selectedPersonaImage = R.drawable.health_procrastinator
                    bestPersona = "Health Procrastinator"
                    showDialog = true
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF800080),
                        contentColor = Color.White
                    ),
                    shape = RectangleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = "Health Procrastinator", fontSize = 14.sp)
                }

                Button(onClick = {
                    selectedPersona = "Food Carefree"
                    selectedPersonaMessage = "I’m not bothered about healthy eating. I don’t really see the point and I don’t think about it. " +
                            "I don’t really notice healthy eating tips or recipes and I don’t care what I eat."
                    selectedPersonaImage = R.drawable.food_carefree
                    bestPersona = "Food Carefree"
                    showDialog = true
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF800080),
                        contentColor = Color.White
                    ),
                    shape = RectangleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text(text = "Food Carefree", fontSize = 14.sp)
                }
            }

            if (showDialog) {
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = {
                        Image(
                            painter = painterResource(selectedPersonaImage),
                            contentDescription = "Persona Image",
                        )
                    },
                    text = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = selectedPersona,
                                textAlign = TextAlign.Center,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = selectedPersonaMessage,
                                textAlign = TextAlign.Center
                            )
                        }
                    },
                    confirmButton = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Button(
                                onClick = { showDialog = false },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6200EE),
                                    contentColor = Color.White
                                ),
                                shape = RectangleShape,
                                modifier = Modifier.width(120.dp)
                            ) {
                                Text(text = "Dismiss")
                            }
                        }
                    }
                )
            }

            Text(
                text = "Which persona best fits you?",
                textAlign = TextAlign.Left,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = bestPersona,
                    onValueChange = { },
                    label = { Text("Select option") },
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
                    personaList.forEach { id ->
                        DropdownMenuItem(
                            text = { Text(text = id) },
                            onClick = {
                                bestPersona = id
                                expanded = false
                            }
                        )
                    }
                }


            }
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Timings",
                textAlign = TextAlign.Left,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "What time of day approx. do you normally eat your biggest meal?",
                    textAlign = TextAlign.Left,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { mealTimePickerDialog.show() },
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text(
                        text = mealTime.value,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "What time of day approx. do you go to sleep at night?",
                    textAlign = TextAlign.Left,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { sleepTimePickerDialog.show() },
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text(
                        text = sleepTime.value,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "What time of day approx. do you wake up in the morning?",
                    textAlign = TextAlign.Left,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { wakeTimePickerDialog.show() },
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text(
                        text = wakeTime.value,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(onClick = {
                if (!validateForm()) {
                    Toast.makeText(context, "Please complete all required fields.", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                editor.putBoolean("hasFilledQuestionnaire", true)
                editor.apply()

                val newFoodIntake = FoodIntake(
                    patientId = patientId,
                    fruits = fruits,
                    vegetables = vegetables,
                    grains = grains,
                    redMeat = redmeat,
                    seafood = seafood,
                    poultry = poultry,
                    fish = fish,
                    eggs = eggs,
                    nuts = nuts,
                    selectedPersona = bestPersona,
                    mealTime = mealTime.value,
                    sleepTime = sleepTime.value,
                    wakeTime = wakeTime.value
                )

                foodIntakeViewModel.saveFoodIntake(newFoodIntake)

                Toast.makeText(context, "Your data is saved!", Toast.LENGTH_SHORT).show()

                context.startActivity(Intent(context, MainActivity::class.java))
            },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF800080),
                    contentColor = Color.White
                ))
            {
                Text(text = "💾 Save")
            }
        }
    }
}

/**
 * Creates and returns a [TimePickerDialog] with the current time pre-selected.
 *
 * This composable function initializes a [TimePickerDialog] using the current context and time,
 * allowing the user to pick a time. Once a time is selected, the provided [mTime] state is updated
 * with the selected hour and minute in the format "⏰ HH:MM".
 *
 * @param mTime A [MutableState] of [String] that will be updated when a time is selected.
 *              The value is formatted as "⏰ HH:MM".
 *
 * @return A [TimePickerDialog] initialized with the current hour and minute.
 *
 * @sample
 * val selectedTime = remember { mutableStateOf("") }
 * val timePicker = TimePickerFun(selectedTime)
 * timePicker.show() // Trigger showing the dialog
 */
@Composable
fun TimePickerFun(
    mTime: MutableState<String>,
    otherTimes: List<String>
): TimePickerDialog {
    val mContext = LocalContext.current
    val mCalendar = Calendar.getInstance()

    val mHour = mCalendar.get(Calendar.HOUR_OF_DAY)
    val mMinute = mCalendar.get(Calendar.MINUTE)

    mCalendar.time = Calendar.getInstance().time

    return TimePickerDialog(
        mContext,
        {_, mHour: Int, mMinute: Int ->
            val newTime = "⏰ $mHour:$mMinute"
            if (newTime in otherTimes) {
                Toast.makeText(mContext, "There should be no same time for any of these activities. Please choose a different time.", Toast.LENGTH_SHORT).show()
            } else {
                mTime.value = newTime
            }
        }, mHour, mMinute, false
    )
}

