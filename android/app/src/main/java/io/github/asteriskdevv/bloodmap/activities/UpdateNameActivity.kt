package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.stateObjects.AuthActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayLogo
import io.github.asteriskdevv.bloodmap.helpers.Theme
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.helpers.displayError
import io.github.asteriskdevv.bloodmap.helpers.textFieldName
import io.github.asteriskdevv.bloodmap.viewmodels.AuthViewModel

@AndroidEntryPoint
class UpdateNameActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val snackBarHostState = SnackbarHostState()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        authViewModel.initializeUiState()

        setContent {
            Theme.GetTheme {
                UpdateNameView()
            }
        }

        authViewModel.uiState.observe(this@UpdateNameActivity, Observer { authActivityState ->
            val updateResult = authActivityState?.updateResult
            val updateError = authActivityState?.updateError ?: "An error occurred updating name to the profile"
            val forceRefreshResult = authActivityState?.forceRefreshResult
            val forceRefreshError = authActivityState?.forceRefreshError ?: "An error occurred during force-refreshing the authentication token"

            if(updateResult == true) {
                authViewModel.clearAccountCache()
                val intent = Intent(this@UpdateNameActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else if(updateResult == false) {
                displayError(lifecycleScope, snackBarHostState, updateError)
                authViewModel.resetResults()
            }
            if(forceRefreshResult == false) {
                displayError(lifecycleScope, snackBarHostState, forceRefreshError)
                authViewModel.resetResults()
            }
        })
    }

    @Composable
    fun UpdateNameView() {
        val authActivityState: AuthActivityState? by authViewModel.uiState.observeAsState()
        val state = authActivityState?.state
        val nameError = authActivityState?.nameError
        val nameField = rememberTextFieldState("")

        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackBarHostState)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                DisplayField(nameField, nameError)
                if(state == ViewState.LOADING) DisplayLoading()
            }
        }
    }

    @Composable
    fun DisplayField(
        nameField: TextFieldState,
        nameError: String?
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 15.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Update profile name",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 25.sp,
                textAlign = TextAlign.Center
            )
            Card(
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(top = 30.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, SolidColor(MaterialTheme.colorScheme.outline))
            ) {
                Column(modifier = Modifier.padding(15.dp)) {
                    Text(
                        text = "It appears that updating profile failed during the registration." +
                                "\nPlease enter your name to continue to use the app.",
                        fontSize = 18.sp,
                    )
                }
            }
            Column(modifier = Modifier.padding(top = 15.dp)) {
                val name = textFieldName(nameField, nameError)
                SubmitBtn {
                    if(authViewModel.validateFields(name = name)) {
                        authViewModel.updateName(name)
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
                text = "Update",
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}