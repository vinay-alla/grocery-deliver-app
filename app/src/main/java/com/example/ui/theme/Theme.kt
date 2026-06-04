package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = BrandOrange,
    secondary = SoftSelectedGray,
    tertiary = GreenAccent,
    background = SlateBlack,
    surface = DarkJetCard,
    onPrimary = Color.Black,
    onSecondary = LightText,
    onTertiary = Color.Black,
    onBackground = LightText,
    onSurface = LightText,
    error = GoldAccent
  )

private val LightColorScheme = DarkColorScheme // Both screens should enjoy the luxurious dark theme

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false, // Set to false to preserve designer palette exactly
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
