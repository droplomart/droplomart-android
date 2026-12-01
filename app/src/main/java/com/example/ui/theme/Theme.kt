package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
  primary = DroploPrimaryDark,
  onPrimary = DroploOnPrimaryDark,
  primaryContainer = DroploPrimaryContainerDark,
  onPrimaryContainer = DroploOnPrimaryContainerDark,
  secondary = DroploSecondaryDark,
  onSecondary = DroploOnSecondaryDark,
  secondaryContainer = DroploSecondaryContainerDark,
  onSecondaryContainer = DroploOnSecondaryContainerDark,
  tertiary = DroploTertiary,
  onTertiary = DroploOnTertiary,
  background = DroploBackgroundDark,
  onBackground = DroploOnBackgroundDark,
  surface = DroploSurfaceDark,
  onSurface = DroploOnSurfaceDark,
  surfaceVariant = DroploSurfaceVariantDark,
  onSurfaceVariant = DroploOnSurfaceVariantDark
)

private val LightColorScheme = lightColorScheme(
  primary = DroploPrimary,
  onPrimary = DroploOnPrimary,
  primaryContainer = DroploPrimaryContainer,
  onPrimaryContainer = DroploOnPrimaryContainer,
  secondary = DroploSecondary,
  onSecondary = DroploOnSecondary,
  secondaryContainer = DroploSecondaryContainer,
  onSecondaryContainer = DroploOnSecondaryContainer,
  tertiary = DroploTertiary,
  onTertiary = DroploOnTertiary,
  tertiaryContainer = DroploTertiaryContainer,
  onTertiaryContainer = DroploOnTertiaryContainer,
  background = DroploBackground,
  onBackground = DroploOnBackground,
  surface = DroploSurface,
  onSurface = DroploOnSurface,
  surfaceVariant = DroploSurfaceVariant,
  onSurfaceVariant = DroploOnSurfaceVariant,
  outline = DroploOutline
)

@Composable
fun DroplomartTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) = DroplomartTheme(darkTheme, dynamicColor, content)
