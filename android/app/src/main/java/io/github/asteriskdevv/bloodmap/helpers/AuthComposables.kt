package io.github.asteriskdevv.bloodmap.helpers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
fun textFieldPassword(field: TextFieldState, errorMessage: String, hadError: Boolean) : String {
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
fun textFieldConfirmPassword(field: TextFieldState, errorMessage: String, hadError: Boolean) : String {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            state = field,
            placeholder = { Text(text = "Confirm Password") },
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
fun textFieldName(field: TextFieldState, errorMessage: String, hadError: Boolean) : String {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            state = field,
            placeholder = { Text(text = "Name") },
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

class AuthComposableFunctions {
}