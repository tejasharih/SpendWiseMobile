package com.tejas.spendwise.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SpendWiseColors = lightColorScheme(
    primary = Color(0xFF126A5B),
    onPrimary = Color.White,
    secondary = Color(0xFF3E5C76),
    tertiary = Color(0xFFE09F3E),
    background = Color(0xFFF7F8F4),
    surface = Color.White,
    surfaceVariant = Color(0xFFE9EFE9),
    error = Color(0xFFB3261E),
)

@Composable
fun SpendWiseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpendWiseColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
