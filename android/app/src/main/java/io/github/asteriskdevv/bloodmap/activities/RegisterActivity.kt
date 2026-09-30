package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import io.github.asteriskdevv.bloodmap.viewmodels.RegisterViewModel
import io.github.asteriskdevv.bloodmap.enums.AuthResult
import io.github.asteriskdevv.bloodmap.enums.RegistrationResult
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayLogo
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.helpers.isLongerThanMinimumLength
import io.github.asteriskdevv.bloodmap.helpers.isValidEmailFormat
import io.github.asteriskdevv.bloodmap.helpers.textFieldEmail
import io.github.asteriskdevv.bloodmap.helpers.textFieldName
import io.github.asteriskdevv.bloodmap.helpers.textFieldPassword
import io.github.asteriskdevv.bloodmap.viewmodels.AuthViewModel

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {
//    private val registerViewModel: RegisterViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        authViewModel.initializeUiState()

        setContent {
            RegisterView()
        }

        authViewModel.uiState.observe(this@RegisterActivity, Observer { authActivityState ->
            val registerResult = authActivityState?.registerResult
            val registerError = authActivityState?.registerError
            val updateError = authActivityState?.updateError
            val forceRefreshError = authActivityState?.forceRefreshError

            when(registerResult) {
                RegistrationResult.SUCCEED -> {
                    val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                    intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
                RegistrationResult.REGISTRATION_FAILED -> {
                    if(registerError != null) {
                        Toast.makeText(this@RegisterActivity, registerError, Toast.LENGTH_LONG).show()
                        authViewModel.resetAuthResults()
                    }
                }
                RegistrationResult.FORCE_REFRESH_FAILED -> {
                    if(forceRefreshError != null) {
                        Toast.makeText(this@RegisterActivity, forceRefreshError, Toast.LENGTH_LONG).show()
                        val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                        intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                        finish()
                    }
                }
                RegistrationResult.UPDATE_FAILED -> {
                    if(updateError != null) {
                        val intent = Intent(this@RegisterActivity, UpdateNameActivity::class.java)
                        intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                        finish()
                    }
                }
                null -> {}
            }
//            if(registerResult == true) {
//                val intent = Intent(this@RegisterActivity, MainActivity::class.java)
//                startActivity(intent)
//                finish()
//            } else {
//                if(registerError != null) {
//                    Toast.makeText(this@RegisterActivity, registerError, Toast.LENGTH_LONG).show()
//                    authViewModel.resetAuthResults()
//                }
//            }
        })

//        registerViewModel.authActivityState.observe(this, Observer { authState ->
//            val result = authState!!.authResult
//            val message = authState.message
//            when(result) {
//                AuthResult.AUTHORIZED -> {
//                    val intent = Intent(this@RegisterActivity, MainActivity::class.java)
//                    intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
//                    startActivity(intent)
//                    finish()
//                }
//                AuthResult.UPDATE_FAILED -> {
//                    Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_LONG).show()
//                    val intent = Intent(this@RegisterActivity, UpdateNameActivity::class.java)
//                    intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
//                    startActivity(intent)
//                    finish()
//                }
//                AuthResult.REGISTRATION_FAILED -> {
//                    Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_LONG).show()
//                }
//                else -> {  } // When AuthResult is LOGIN_FAILED. However, it's irrelevant with RegisterActivity, and therefore no action will be taken.
//            }
//        })
    }


    @Composable
    private fun RegisterView() {
        val authActivityState: AuthActivityState? by authViewModel.uiState.observeAsState()
        val state = authActivityState?.state
        val emailError = authActivityState?.emailError
        val passwordError = authActivityState?.passwordError
        val confirmPasswordError = authActivityState?.confirmPasswordError
        val nameError = authActivityState?.nameError

        val emailField = rememberTextFieldState("")
        val passwordField = rememberTextFieldState("")
        val confirmPasswordField = rememberTextFieldState("")
        val nameField = rememberTextFieldState("")

        when(state) {
            ViewState.LOADING -> DisplayLoading()
            ViewState.IDLE -> {
                DisplayFields(
                    emailField = emailField,
                    passwordField = passwordField,
                    confirmPasswordField = confirmPasswordField,
                    nameField = nameField,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    nameError = nameError
                )
            }
            null -> {}
        }
    }

    @Composable
    fun DisplayFields(
        emailField: TextFieldState,
        passwordField: TextFieldState,
        confirmPasswordField: TextFieldState,
        nameField: TextFieldState,
        emailError: String?,
        passwordError: String?,
        confirmPasswordError: String?,
        nameError: String?
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
//            var emailErrorMessage by remember { mutableStateOf("") }
//            var passwordErrorMessage by remember { mutableStateOf("") }
//            var confirmPasswordErrorMessage by remember { mutableStateOf("") }
//            var nameErrorMessage by remember { mutableStateOf("") }
//            var emailError by remember { mutableStateOf(false) }
//            var passwordError by remember { mutableStateOf(false) }
//            var confirmPasswordError by remember { mutableStateOf(false) }
//            var nameError by remember { mutableStateOf(false) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-80).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DisplayLogo()
            }
            val email = textFieldEmail(emailField, emailError)
            val password = textFieldPassword(passwordField, "Password", passwordError)
            val confirmPassword = textFieldPassword(confirmPasswordField, "Confirm Password", confirmPasswordError)
            val name = textFieldName(nameField, nameError)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp)
            ) {
                SubmitBtn() {
                    if(authViewModel.validateFields(
                        email = email,
                        password = password,
                        confirmPassword = confirmPassword,
                        name = name
                    )) {
                        authViewModel.registerFirebase(email, password, name)
                    }
//                    emailErrorMessage = ""; passwordErrorMessage = ""; nameErrorMessage = ""; confirmPasswordErrorMessage = ""
//                    emailError = false; passwordError = false; nameError = false; confirmPasswordError = false
//                    if(!email.isValidEmailFormat()) {
//                        emailErrorMessage = "Email is not valid"
//                        emailError = true
//                    }
//                    if(email.isEmpty()) {
//                        emailErrorMessage = "Email is empty"
//                        emailError = true
//                    }
//                    if(!password.isLongerThanMinimumLength()) {
//                        passwordErrorMessage = "Password should be at least 6 characters long"
//                        passwordError = true
//                    }
//                    if(password.isEmpty()) {
//                        passwordErrorMessage = "Password is empty"
//                        passwordError = true
//                    }
//                    if(password != confirmPassword) {
//                        confirmPasswordErrorMessage = "Password does not match"
//                        confirmPasswordError = true
//                    }
//                    if(name.isEmpty()) {
//                        nameErrorMessage = "Name is empty"
//                        nameError = true
//                    }
//
//                    if(emailError || passwordError || confirmPasswordError || nameError) return@SubmitBtn
//                    else {
//                        registerViewModel.register(email, password, name)
//                    }
                }
            }
        }
    }

    @Composable
    fun SubmitBtn(onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFF3F51B5),
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(5.dp),
            modifier = Modifier
                .buttonModifiers()
                .fillMaxWidth()
                .padding(horizontal = 15.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Submit",
                fontSize = 20.sp
            )
        }
    }
}