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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.stateObjects.AuthActivityState
import io.github.asteriskdevv.bloodmap.enums.RegistrationResult
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayLogo
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.helpers.displayError
import io.github.asteriskdevv.bloodmap.helpers.textFieldEmail
import io.github.asteriskdevv.bloodmap.helpers.textFieldName
import io.github.asteriskdevv.bloodmap.helpers.textFieldPassword
import io.github.asteriskdevv.bloodmap.viewmodels.AuthViewModel

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val snackBarHostState = SnackbarHostState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        authViewModel.initializeUiState()

        setContent {
            Theme.GetTheme {
                RegisterView()
            }
        }

        authViewModel.uiState.observe(this@RegisterActivity, Observer { authActivityState ->
            val registerResult = authActivityState?.registerResult
            val registerError = authActivityState?.registerError ?: "An error occurred signing up with Email, Password and Name"
            val updateError = authActivityState?.updateError ?: "An error occurred updating name"
            val forceRefreshError = authActivityState?.forceRefreshError ?: "An error occurred during force-refreshing the authentication token"

            when(registerResult) {
                RegistrationResult.SUCCEED -> {
                    val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                    intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
                RegistrationResult.REGISTRATION_FAILED -> {
                    displayError(lifecycleScope, snackBarHostState, registerError)
                    authViewModel.resetResults()
                }
                RegistrationResult.FORCE_REFRESH_FAILED -> {
                    displayError(lifecycleScope, snackBarHostState, forceRefreshError) {
                        val intent = Intent(this@RegisterActivity, MainActivity::class.java)
                        intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                        finish()
                    }
                    authViewModel.resetResults()
                }
                RegistrationResult.UPDATE_FAILED -> {
                    displayError(lifecycleScope, snackBarHostState, updateError) {
                        val intent = Intent(this@RegisterActivity, UpdateNameActivity::class.java)
                        intent.flags = FLAG_ACTIVITY_CLEAR_TASK or FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                        finish()
                    }
                    authViewModel.resetResults()
                }
                null -> {}
            }
        })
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

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackBarHostState)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
            ) {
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
                if(state == ViewState.LOADING) DisplayLoading()
            }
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
            modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DisplayLogo()
            }

            Column(
                modifier = Modifier.padding(top = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val email = textFieldEmail(emailField, emailError)
                val password = textFieldPassword(passwordField, "Password", passwordError)
                val confirmPassword = textFieldPassword(confirmPasswordField, "Confirm Password", confirmPasswordError)
                val name = textFieldName(nameField, nameError)

                Row(modifier = Modifier.fillMaxWidth()) {
                    SubmitBtn() {
                        val validationResult = authViewModel.validateFields(
                            email = email,
                            password = password,
                            confirmPassword = confirmPassword,
                            name = name
                        )
                        if(validationResult) {
                            authViewModel.registerFirebase(email, password, name)
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun SubmitBtn(onClick: () -> Unit) {
        OutlinedButton(
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.primary)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .buttonModifiers(),
            onClick = { onClick() }
        ) {
            Text(
                text = "Submit",
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}