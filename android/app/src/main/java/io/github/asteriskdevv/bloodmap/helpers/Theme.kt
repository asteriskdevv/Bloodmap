package io.github.asteriskdevv.bloodmap.helpers

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Theme {
    private object ThemeColor {
        // -- Light theme colors --
        val lightBackground = Color(0xFFF6F5FA)
        val lightCardBackground = Color(0xFFFFFFFF)
        val lightCardOutline = Color(0xFFE0E0E0)
        val lightPrimary = Color(0xFF6954A3)
        val lightFontColor = Color.Black
        val lightMenuBackground = Color(0xFFEEE9F7)
        val lightMenuBackgroundHighlight = Color(0xFF6954A3)

        // -- Dark theme colors --

    }

    private val lightTheme = lightColorScheme(
        primary = ThemeColor.lightPrimary,
        onPrimary = ThemeColor.lightCardBackground,
        background = ThemeColor.lightBackground,
        onBackground = ThemeColor.lightFontColor,
        surface = ThemeColor.lightCardBackground,
        onSurface = ThemeColor.lightFontColor,
        outline = ThemeColor.lightCardOutline,
        secondaryContainer = ThemeColor.lightMenuBackground,
        onSecondaryContainer = ThemeColor.lightMenuBackgroundHighlight
    )

    private val darkTheme = darkColorScheme(

    )

    @Composable
    fun GetTheme(
        isDarkTheme: Boolean = isSystemInDarkTheme(),
        content: @Composable () -> Unit
    ) {
        val colorScheme = if(!isDarkTheme) lightTheme else darkTheme
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}