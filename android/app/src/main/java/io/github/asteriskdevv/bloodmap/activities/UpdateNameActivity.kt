package io.github.asteriskdevv.bloodmap.activities

import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.R
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import io.github.asteriskdevv.bloodmap.enums.ViewState
import io.github.asteriskdevv.bloodmap.helpers.DisplayLoading
import io.github.asteriskdevv.bloodmap.helpers.DisplayLogo
import io.github.asteriskdevv.bloodmap.helpers.buttonModifiers
import io.github.asteriskdevv.bloodmap.helpers.textFieldName
import io.github.asteriskdevv.bloodmap.viewmodels.AuthViewModel

@AndroidEntryPoint
class UpdateNameActivity : AppCompatActivity() {
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        authViewModel.initializeUiState()

        setContent {
            UpdateNameView()
        }

        authViewModel.uiState.observe(this@UpdateNameActivity, Observer { authActivityState ->
            val updateResult = authActivityState?.updateResult
            val updateError = authActivityState?.updateError
            val forceRefreshError = authActivityState?.forceRefreshError

            if(updateResult == true) {
                val intent = Intent(this@UpdateNameActivity, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                if(updateError != null) {
                    Toast.makeText(this@UpdateNameActivity, updateError, Toast.LENGTH_LONG).show()
                    authViewModel.resetAuthResults()
                } else if(forceRefreshError != null) {
                    Toast.makeText(this@UpdateNameActivity, forceRefreshError, Toast.LENGTH_LONG).show()
                    authViewModel.resetAuthResults()
                }
            }
        })
    }

    @Composable
    fun UpdateNameView() {
        val authActivityState: AuthActivityState? by authViewModel.uiState.observeAsState()
        val state = authActivityState?.state
        val nameError = authActivityState?.nameError

        val nameField = rememberTextFieldState("")

        when(state) {
            ViewState.LOADING -> DisplayLoading()
            ViewState.IDLE -> {
                DisplayField(nameField, nameError)
            }
            null -> {}
        }
    }

    @Composable
    fun DisplayField(
        nameField: TextFieldState,
        nameError: String?
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().offset(y = (-80).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DisplayLogo()
            }
            val name = textFieldName(nameField, nameError)
            SubmitBtn {
                if(authViewModel.validateFields(name = name)) {
                    authViewModel.updateName(name)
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
                .fillMaxWidth()
                .buttonModifiers()
                .padding(horizontal = 15.dp),
            onClick = { onClick() }
        ) {
            Text(
                text = "Update",
                fontSize = 20.sp
            )
        }
    }
}