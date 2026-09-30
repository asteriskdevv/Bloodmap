package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.foundation.Image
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.viewmodels.LoginViewModel
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import io.github.asteriskdevv.bloodmap.enums.AuthResult
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayLogo
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.helpers.isLongerThanMinimumLength
import io.github.asteriskdevv.bloodmap.helpers.isValidEmailFormat
import io.github.asteriskdevv.bloodmap.helpers.textFieldEmail
import io.github.asteriskdevv.bloodmap.helpers.textFieldPassword
import io.github.asteriskdevv.bloodmap.viewmodels.AuthViewModel
import kotlinx.coroutines.launch
import java.security.SecureRandom

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()
//    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        authViewModel.initializeUiState()

        setContent {
            LoginView()
        }

        authViewModel.uiState.observe(this@LoginActivity, Observer { authActivityState ->
            val loginResult = authActivityState?.loginResult
            val loginError = authActivityState?.loginError

            if(loginResult == true) {
                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                if(loginError != null) {
                    Toast.makeText(this@LoginActivity, loginError, Toast.LENGTH_LONG).show()
                    authViewModel.resetLoginResult()
                }
            }
        })
//        loginViewModel.authActivityState.observe(this@LoginActivity, Observer { authState ->
//            val result = authState!!.authResult
//            val message = authState.message
//            when(result) {
//                AuthResult.AUTHORIZED -> {
//                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
//                    startActivity(intent)
//                    finish()
//                }
//                AuthResult.LOGIN_FAILED -> {
//                    Toast.makeText(this@LoginActivity, message, Toast.LENGTH_LONG).show()
//                }
//                else -> { } // When AuthResult is UPDATE_FAILED, or REGISTRATION FAILED. Since these are irrelevant with LoginActivity,
//                // no action will be taken.
//            }
//        })
    }

    @Composable
    private fun LoginView() {
        val authActivityState: AuthActivityState? by authViewModel.uiState.observeAsState()
        val state = authActivityState?.state
        val loginResult = authActivityState?.loginResult
        val loginError = authActivityState?.loginError
//        val authResult = authActivityState?.authResult
//        val authError = authActivityState?.authError
//        val emailValidationResult = authActivityState?.emailValidationResult
        val emailError = authActivityState?.emailError
//        val passwordValidationResult = authActivityState?.passwordValidationResult
        val passwordError = authActivityState?.passwordError

        val emailField = rememberTextFieldState("")
        val passwordField = rememberTextFieldState("")

        when(state) {
            ViewState.LOADING -> DisplayLoading()
            ViewState.IDLE -> {
                DisplayFields(
                    emailField = emailField,
                    passwordField = passwordField,
                    emailError = emailError,
                    passwordError = passwordError
                )
//                when(authResult) {
//                    AuthResult.AUTHORIZED -> {
//                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
//                        startActivity(intent)
//                        finish()
//                    }
//                    AuthResult.LOGIN_FAILED -> Toast.makeText(this@LoginActivity, authError, Toast.LENGTH_LONG).show()
//                    else -> {}
//                }
//                if(loginResult == true) {
//                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
//                    startActivity(intent)
//                    finish()
//                } else {
//                    if(loginError == null) {
//                        DisplayFields(
//                            emailField = emailField,
//                            passwordField = passwordField,
//                            emailError = emailError,
//                            passwordError = passwordError
//                        )
//                    } else {
//                        Toast.makeText(this@LoginActivity, loginError, Toast.LENGTH_LONG).show()
//                    }
//                }
            }
            null -> {}
        }
    }

    @Composable
    fun DisplayFields(
        emailField: TextFieldState,
        passwordField: TextFieldState,
        emailError: String?,
        passwordError: String?
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                LoginBtn(Modifier.weight(1f)) {
                    if(authViewModel.validateFields(email, password)) {
                        authViewModel.loginFirebase(email, password)
                    }
//                    if(emailValidationResult != null && passwordValidationResult != null) {
//                        if(emailValidationResult && passwordValidationResult) {
//                            authViewModel.loginFirebase(email, password)
//                        }
//                    }
                }
                RegisterBtn(Modifier.weight(1f)) {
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
                                authViewModel.loginGoogle(googleIdTokenCredential.idToken)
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
                .fillMaxWidth()
                .buttonModifiers()
                .padding(start = 15.dp, end = 7.5.dp),
            onClick = { onClick() }
        ) {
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
                .fillMaxWidth()
                .buttonModifiers()
                .padding(start = 7.5.dp, end = 15.dp),
            onClick = { onClick() }
        ) {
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

    fun generateRandomNonce(byteLength: Int = 32) : String {
        val randomBytes = ByteArray(byteLength)
        SecureRandom().nextBytes(randomBytes)
        return Base64.encodeToString(randomBytes, Base64.NO_WRAP or Base64.URL_SAFE or Base64.NO_PADDING)
    }
}