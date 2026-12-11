package io.github.asteriskdevv.bloodmap.helpers

import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

fun Modifier.buttonModifiers() : Modifier {
    return this.requiredHeight(52.dp)
}