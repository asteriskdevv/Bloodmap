package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.os.Bundle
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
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

//        val login = findViewById<Button>(R.id.loginBtn)
//        login.setOnClickListener(object : View.OnClickListener {
//            override fun onClick(view: View?) {
//                val email = findViewById<EditText>(R.id.email).text.toString().trim()
//                val pw = findViewById<EditText>(R.id.password).text.toString().trim()
//                if (email.isEmpty() || pw.isEmpty()) {
//                    Toast.makeText(this@LoginActivity, "Field is empty.", Toast.LENGTH_SHORT).show()
//                    return
//                } else {
//                    loginViewModel.login(email, pw)
//                }
//            }
//        })
    }

    @Preview
    @Composable
    private fun LoginView() {
        Column {
            DisplayLogo()
            val loginDetails = displayLoginFields("")
            LoginBtn {
                val email = loginDetails.email
                val password = loginDetails.password
                if(email.isEmpty()) { displayLoginFields(errorMessage = "Email is empty", hadError = true); return@LoginBtn }
                if(password.isEmpty()) { displayLoginFields(errorMessage = "Password is empty", hadError = true); return@LoginBtn }
                if(!email.isValidEmailFormat()) { return@LoginBtn }
                if(!password.isLongerThanMinimumLength()) { return@LoginBtn }
                loginViewModel.login(loginDetails)
            }
            RegisterBtn {
                val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                startActivity(intent)
            }
        }
    }


    @Composable
    fun displayLoginFields(errorMessage: String, hadError: Boolean = false) : LoginDetails {
        val email = rememberTextFieldState(initialText = "")
        val password = rememberTextFieldState(initialText = "")

        TextField(
            state = email,
            placeholder = { Text("Email address") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        )
        Text(text = errorMessage,
            modifier = Modifier.visible(hadError))
        TextField(
            state = password,
            placeholder = { Text("Password") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        )
        Text(text = errorMessage,
            modifier = Modifier.visible(hadError))
        return LoginDetails(email.text.toString(), password.text.toString())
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