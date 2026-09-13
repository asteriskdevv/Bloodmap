package io.github.asteriskdevv.bloodmap

import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFrom
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.security.SecureRandom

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
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            var emailErrorMessage by remember { mutableStateOf("") }
            var passwordErrorMessage by remember { mutableStateOf("") }
            var emailError by remember { mutableStateOf(false) }
            var passwordError by remember { mutableStateOf(false) }
            val emailField = rememberTextFieldState("")
            val passwordField = rememberTextFieldState("")

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-80).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DisplayLogo()
            }
            val email = textFieldEmail(emailField, emailErrorMessage, emailError)
            val password = textFieldPassword(passwordField, passwordErrorMessage, passwordError)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                val modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                LoginBtn(modifier) {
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
                RegisterBtn(modifier) {
                    val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                    startActivity(intent)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(),
                horizontalArrangement = Arrangement.Center
            ) {
                GoogleLoginBtn() {
                    val credentialManager = CredentialManager.create(baseContext)
                    val loginOption = GetSignInWithGoogleOption.Builder(serverClientId = getString(R.string.default_web_client_id))
                        .setNonce(generateRandomNonce())
                        .build()
                    val request = GetCredentialRequest.Builder()
                        .addCredentialOption(loginOption)
                        .build()

                    lifecycleScope.launch {
                        try {
                            val result = credentialManager.getCredential(
                                context = baseContext,
                                request = request
                            )
                            
                            val credential = result.credential

                            if(credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                loginViewModel.loginGoogle(googleIdTokenCredential.idToken)
                            }
                        } catch(e: GetCredentialException) {
                            Toast.makeText(this@LoginActivity, "Login failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun textFieldEmail(field: TextFieldState, errorMessage: String, hadError: Boolean) : String {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedTextField(
                state = field,
                placeholder = { Text(text = "Email address") },
                modifier = Modifier.textFieldModifiers()
            )
        }
        Text(
            text = errorMessage,
            color = Color.Red,
            modifier = Modifier
                .visible(hadError)
                .padding(horizontal = 15.dp)
        )
        return field.text.toString()
    }

    @Composable
    fun textFieldPassword(field: TextFieldState, errorMessage: String, hadError: Boolean) : String{
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OutlinedTextField(
                state = field,
                placeholder = { Text(text = "Password") },
                modifier = Modifier.textFieldModifiers()
            )
        }
        Text(
            text = errorMessage,
            color = Color.Red,
            modifier = Modifier
                .visible(hadError)
                .padding(horizontal = 15.dp)
        )
        return field.text.toString()
    }

    @Composable
    fun LoginBtn(modifier: Modifier, onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFF3F51B5),
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(5.dp),
            modifier = modifier
                .buttonModifiers()
                .padding(start = 15.dp, end = 7.5.dp),
            onClick = { onClick() }) {
            Text(
                text = "Login",
                fontSize = 20.sp
            )
        }
    }

    @Composable
    fun RegisterBtn(modifier: Modifier, onClick: () -> Unit) {
        Button(
            colors = ButtonColors(
                containerColor = Color(0xFF3F51B5),
                contentColor = Color.White,
                disabledContainerColor = Color.Gray,
                disabledContentColor = Color.White
            ),
            shape = RoundedCornerShape(5.dp),
            modifier = modifier
                .buttonModifiers()
                .padding(start = 7.5.dp, end = 15.dp),
            onClick = { onClick() }) {
            Text(
                text = "Register",
                fontSize = 20.sp
            )
        }
    }

    @Composable
    fun GoogleLoginBtn(onClick: () -> Unit) {
        IconButton(
            shape = RoundedCornerShape(5.dp),
            modifier = Modifier
                .fillMaxWidth()
                .buttonModifiers()
                .padding(start = 15.dp, end = 15.dp),
            onClick = { onClick() }
        ) {
            Image(
                painter = painterResource(id = R.drawable.google_login_image),
                contentDescription = "Google Login"
            )
        }
    }

    @Composable
    fun DisplayLogo() {
        Text(
            text = "Bloodmap",
            modifier = Modifier,
            color = Color.DarkGray,
            fontSize = 32.sp,
            fontWeight = FontWeight(500)
            )
    }

    fun generateRandomNonce(byteLength: Int = 32) : String {
        val randomBytes = ByteArray(byteLength)
        SecureRandom().nextBytes(randomBytes)
        return Base64.encodeToString(randomBytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }
}