package com.gymtracker.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun GymTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(),
        content = content
    )
}