package io.github.asteriskdevv.bloodmap.helpers

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

fun Modifier.textFieldModifiers() : Modifier {
    return this
        .fillMaxWidth()
        .padding(horizontal = 15.dp, vertical = 5.dp)
}

fun Modifier.buttonModifiers() : Modifier {
    return this
        .requiredHeight(52.dp)
}

fun Modifier.bottomSheetButtonsModifiers() : Modifier {
    return this.requiredHeight(60.dp)
}

class ModifierExtensions {
}