package io.github.asteriskdevv.bloodmap.helpers

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun displayError(
    scope: CoroutineScope,
    snackBar: SnackbarHostState,
    message: String,
    onComplete: (() -> Unit)? = null
) {
    scope.launch {
        snackBar.showSnackbar(
            message = message,
            duration = SnackbarDuration.Long,
            withDismissAction = true
        )
        if(onComplete != null) {
            onComplete()
        }
    }
}