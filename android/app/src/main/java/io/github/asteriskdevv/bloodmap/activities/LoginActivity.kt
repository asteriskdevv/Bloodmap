package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Observer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.stateObjects.AuthActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayLogo
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.helpers.displayError
import io.github.asteriskdevv.bloodmap.helpers.textFieldEmail
import io.github.asteriskdevv.bloodmap.helpers.textFieldPassword
import io.github.asteriskdevv.bloodmap.viewmodels.AuthViewModel
import kotlinx.coroutines.launch
import java.security.SecureRandom

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val snackBarHostState = SnackbarHostState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()

        authViewModel.initializeUiState()

        setContent {
            Theme.GetTheme {
                LoginView()
            }
        }

        authViewModel.uiState.observe(this@LoginActivity, Observer { authActivityState ->
            val loginResult = authActivityState?.loginResult
            val loginError = authActivityState?.loginError ?: "An error occurred logging in to the server"

            if(loginResult == true) {
                val intent = Intent(this@LoginActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else if(loginResult == false) {
                displayError(lifecycleScope, snackBarHostState, loginError)
                authViewModel.resetResults()
            }
        })
    }

    @Composable
    private fun LoginView() {
        val authActivityState: AuthActivityState? by authViewModel.uiState.observeAsState()
        val state = authActivityState?.state
        val emailError = authActivityState?.emailError
        val passwordError = authActivityState?.passwordError

        val emailField = rememberTextFieldState("")
        val passwordField = rememberTextFieldState("")

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackBarHostState)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                DisplayFields(
                    emailField = emailField,
                    passwordField = passwordField,
                    emailError = emailError,
                    passwordError = passwordError
                )
                if(state == ViewState.LOADING) DisplayLoading()
            }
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
            modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DisplayLogo()
            }
            Column(modifier = Modifier.padding(top = 100.dp)) {
                val email = textFieldEmail(emailField, emailError)
                val password = textFieldPassword(passwordField, "Password", passwordError)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 15.dp),
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    LoginBtn(Modifier.weight(1f)) {
                        if(authViewModel.validateFields(email, password)) {
                            authViewModel.loginFirebase(email, password)
                        }
                    }
                    RegisterBtn(Modifier.weight(1f)) {
                        val intent = Intent(this@LoginActivity, RegisterActivity::class.java)
                        startActivity(intent)
                    }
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
                            displayError(lifecycleScope, snackBarHostState, "Login failed: ${e.localizedMessage}")
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun LoginBtn(modifier: Modifier, onClick: () -> Unit) {
        OutlinedButton(
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.primary)),
            shape = RoundedCornerShape(10.dp),
            modifier = modifier
                .fillMaxWidth()
                .buttonModifiers(),
            onClick = { onClick() }
        ) {
            Text(
                text = "Login",
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    @Composable
    fun RegisterBtn(modifier: Modifier, onClick: () -> Unit) {
        OutlinedButton(
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.primary)),
            shape = RoundedCornerShape(10.dp),
            modifier = modifier
                .fillMaxWidth()
                .buttonModifiers(),
            onClick = { onClick() }
        ) {
            Text(
                text = "Register",
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    @Composable
    fun GoogleLoginBtn(onClick: () -> Unit) {
        OutlinedIconButton(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.primary)),
            modifier = Modifier
                .fillMaxWidth()
                .buttonModifiers(),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color(0xFFF2F2F2)
            ),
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