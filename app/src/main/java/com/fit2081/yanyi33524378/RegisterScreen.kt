package com.fit2081.yanyi33524378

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
import com.fit2081.yanyi33524378.data.patients.PatientViewModel
import com.fit2081.yanyi33524378.ui.theme.YanYi33524378Theme

/**
 * `LoginActivity` is the entry point for the login screen of the app.
 * It displays a form where users can select their ID and enter their phone number.
 * After validation, users are redirected to the next screen based on shared preferences.
 */
class RegisterScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: PatientViewModel = ViewModelProvider(
                this, PatientViewModel.PatientViewModelFactory(this@RegisterScreen)
            )[PatientViewModel::class.java]
            YanYi33524378Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { paddingValues ->
                    RegisterActivity(modifier = Modifier.padding(paddingValues),
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

/**
 * Composable function for rendering the login screen UI.
 *
 * @param modifier Optional [Modifier] for applying layout changes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterActivity(
    modifier: Modifier = Modifier,
    viewModel: PatientViewModel
) {
    val context = LocalContext.current
    val patients by viewModel.allPatients.collectAsState(initial = emptyList())

    val idVerified by viewModel.userIDVerification.collectAsState(initial = false)
    val phoneVerified by viewModel.phoneNumberVerification.collectAsState(initial = false)
    val firstLoginPatient by viewModel.firstLoginPatient.collectAsState(initial = null)

    var selectedId by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmpassword by remember { mutableStateOf("") }

    var idError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var confirmpasswordError by remember { mutableStateOf(false) }
    var registrationError by remember { mutableStateOf(false) }

    var passwordIsVisible by remember { mutableStateOf(false) }
    var confirmPasswordIsVisible by remember { mutableStateOf(false) }

    var patientIdList = patients.map { it.userId }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(firstLoginPatient) {
        val patient = firstLoginPatient
        if (patient != null) {
            if (patient.name.isNullOrEmpty() && patient.password.isNullOrEmpty()) {
                if (name.isNotEmpty() && password.isNotEmpty() && confirmpassword.isNotEmpty() && password == confirmpassword) {
                    viewModel.claimAccount(patient, name, password)
                    Toast.makeText(context, "Register Successful ${selectedId}", Toast.LENGTH_SHORT).show()
                    context.startActivity(Intent(context, LoginActivity::class.java))
                } else {
                    Toast.makeText(context, "Passwords do not match or name is empty", Toast.LENGTH_SHORT).show()
                }
            }
            else {
                Toast.makeText(context, "User has already registered", Toast.LENGTH_SHORT).show()
            }
        } else {
        }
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
                text = "Register",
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
                                viewModel.verifyUserId(selectedId)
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
                value = phone,
                onValueChange = {
                    phone = it
                    phoneError = !it.matches(Regex("^\\d{8,15}$"))
                    if (!phoneError){
                        viewModel.verifyPhoneNumber(selectedId, phone)
                    }
                },
                label = { Text("Phone number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = phoneError,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (phoneError) {
                Text(
                    text = if (!phone.matches(Regex("^\\d{8,15}$"))) {
                        "Phone number must have only digits (8-15 characters)."
                    } else {
                        "Phone number does not match your ID."
                    },
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                },
                label = { Text("Name") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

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

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = confirmpassword,
                onValueChange = {
                    confirmpassword = it
                    confirmpasswordError = confirmpassword != password
                },
                label = { Text("Confirm Password") },
                isError = confirmpasswordError,
                visualTransformation = if (confirmPasswordIsVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if(confirmPasswordIsVisible)
                        Icons.Filled.Visibility
                    else Icons.Filled.VisibilityOff

                    IconButton(onClick = { confirmPasswordIsVisible = ! confirmPasswordIsVisible}) {
                        Icon(imageVector = image, contentDescription = if (confirmPasswordIsVisible) "Hide password" else "Show password")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (confirmpasswordError) {
                Text(
                    text = "Passwords do not match.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            val advice =
                "This app is only for pre-registered users. Please enter your ID, phone number and password to claim your account."

            Text(
                text = advice,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )


            Button(
                onClick = {
                    idError = !(idVerified ?: false)
                    phoneError = !phone.matches(Regex("^\\d{8,15}$")) || !(phoneVerified ?: false)
                    passwordError = password.length < 6
                    confirmpasswordError = confirmpassword != password

                    if (!idError && !phoneError && !passwordError &&!confirmpasswordError){
                        viewModel.verifyFirstLogin(selectedId, phone)
                    } else {
                        registrationError = true
                        Toast.makeText(context, "Please fix the errors before registering.", Toast.LENGTH_SHORT).show()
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
                    "Register",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    context.startActivity(Intent(context, LoginActivity::class.java))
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
                    "Login",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
