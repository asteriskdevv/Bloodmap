package io.github.asteriskdevv.bloodmap

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

fun Modifier.TextFieldModifiers() : Modifier {
    return this
        .fillMaxWidth()
        .padding(horizontal = 15.dp, vertical = 12.dp)
}

class ModifierExtensions {
}