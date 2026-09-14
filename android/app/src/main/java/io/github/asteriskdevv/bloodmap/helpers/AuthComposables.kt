package io.github.asteriskdevv.bloodmap.helpers

import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.asteriskdevv.bloodmap.R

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
fun textFieldPassword(field: TextFieldState, placeholder: String, errorMessage: String, hadError: Boolean) : String {
    var showPassword by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        BasicSecureTextField(
            state = field,
            textObfuscationMode =
                if(showPassword) TextObfuscationMode.Visible
                else TextObfuscationMode.RevealLastTyped,
            interactionSource = interactionSource,
            decorator = { innerTextField ->
                OutlinedTextFieldDefaults.DecorationBox(
                    value = field.text.toString(),
                    innerTextField = innerTextField,
                    enabled = true,
                    singleLine = true,
                    visualTransformation = VisualTransformation.None,
                    interactionSource = interactionSource,
                    placeholder = { Text(text = placeholder) },
                    trailingIcon = { VisibilityBtn(showPassword) { showPassword = !showPassword } }
                )
            },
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

@Composable
fun VisibilityBtn(visibility: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = { onClick() },
        content = { Image(painter =
            if(visibility) painterResource(R.drawable.password_visibility_on)
            else painterResource(R.drawable.password_visibility_off),
            contentDescription = "password visibility button"
        ) }
    )
}

class AuthComposableFunctions {
}