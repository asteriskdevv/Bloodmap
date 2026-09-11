package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFrom
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
import androidx.compose.ui.graphics.Color
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        setContent {
            LoginView()
        }

        loginViewModel.authState.observe(this@LoginActivity, Observer { authState ->
            val result = authState!!.authResult
            val message = authState.message
            when(result) {
                AuthResult.AUTHORIZED -> {
                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                AuthResult.LOGIN_FAILED -> {
                    Toast.makeText(this@LoginActivity, message, Toast.LENGTH_LONG).show()
                }
                else -> { } // When AuthResult is UPDATE_FAILED, or REGISTRATION FAILED. Since these are irrelevant with LoginActivity,
                // no action will be taken.
            }
        })
    }

    @Preview
    @Composable
    private fun LoginView() {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            var emailErrorMessage by remember { mutableStateOf("") }
            var passwordErrorMessage by remember { mutableStateOf("") }
            var emailError by remember { mutableStateOf(false) }
            var passwordError by remember { mutableStateOf(false) }
            var emailField = rememberTextFieldState("")
            var passwordField = rememberTextFieldState("")

            DisplayLogo()
            val email = textFieldEmail(emailField, emailErrorMessage, emailError)
            val password = textFieldPassword(passwordField, passwordErrorMessage, passwordError)
            LoginBtn {
                emailErrorMessage = ""; passwordErrorMessage = ""
                emailError = false; passwordError = false
                if(!email.isValidEmailFormat()) {
                    emailErrorMessage = "Email is not valid"
                    emailError = true
                }
                if(email.isEmpty()) {
                    emailErrorMessage = "Email is empty"
                    emailError = true
                }
                if(!password.isLongerThanMinimumLength()) {
                    passwordErrorMessage = "Password should be at least 6 characters long"
                    passwordError = true
                }
                if(password.isEmpty()) {
                    passwordErrorMessage = "Password is empty"
                    passwordError = true
                }

                if(emailError || passwordError) return@LoginBtn
                else {
                    loginViewModel.login(email, password)
                }
            }
            RegisterBtn {
                val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                startActivity(intent)
            }
        }
    }

    @Composable
    fun textFieldEmail(field: TextFieldState, errorMessage: String, hadError: Boolean) : String {
        TextField(
            state = field,
            placeholder = { Text(text = "Email address") },
            modifier = Modifier.TextFieldModifiers()
        )
        if(hadError) {
            Text(
                text = errorMessage,
                color = Color.Red
            )
        }
        return field.text.toString()
    }

    @Composable
    fun textFieldPassword(field: TextFieldState, errorMessage: String, hadError: Boolean) : String{
        TextField(
            state = field,
            placeholder = { Text(text = "Password") },
            modifier = Modifier.TextFieldModifiers()
        )
        if(hadError) {
            Text(
                text = errorMessage,
                color = Color.Red
            )
        }
        return field.text.toString()
    }

    @Composable
    fun LoginBtn(onClick: () -> Unit) {
        Button(onClick = { onClick() }) {
            Text("Login")
        }
    }

    @Composable
    fun RegisterBtn(onClick: () -> Unit) {
        Button(onClick = { onClick() }) {
            Text("Register")
        }
    }

//    @Preview
    @Composable
    fun DisplayLogo() {
        Text("Bloodmap")
    }
}