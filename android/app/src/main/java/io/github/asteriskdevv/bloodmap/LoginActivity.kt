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
        Column {
            DisplayLogo()
//            val loginDetails = displayLoginFields("")
            val email = textFieldEmail()
            val password = textFieldPassword()
            LoginBtn {
//                loginViewModel.login(email, password)
                Log.d("ComposeTest", "Validation Worked")
            }
            RegisterBtn {
                val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                startActivity(intent)
            }
        }
    }

    @Composable
    fun textFieldEmail() : String {
//        val email = rememberTextFieldState(initialText = "")
        var email by remember { mutableStateOf("") }
        TextField(
            value = email,
            onValueChange = { email = it }
        )
        if(email.isEmpty()) {
            Text(
                text = "Field is empty",
                color = Color.Red
            )
        }
        if(!email.isValidEmailFormat()) {
            Text(
                text = "Invalid email format",
                color = Color.Red
            )
        }
        return email
    }

    @Composable
    fun textFieldPassword() : String {
//        val password = rememberTextFieldState(initialText = "")
        var password by remember { mutableStateOf("") }
        TextField(
            value = password,
            onValueChange = { password = it }
        )
        if(password.isEmpty()) {
            Text(
                text = "Password should be longer than 6 characters",
                color = Color.Red
            )
        }
        if(!password.isLongerThanMinimumLength()) {
            Text(
                text = "Password should be longer than 6 characters",
                color = Color.Red
            )
        }
        return password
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