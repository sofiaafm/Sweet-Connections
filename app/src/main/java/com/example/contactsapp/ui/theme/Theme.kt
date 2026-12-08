
package com.example.contactsapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BurgundyColorScheme = lightColorScheme(
    primary = DustyPink,
    onPrimary = Burgundy,

    secondary = Berry,
    onSecondary = Cream,

    tertiary = Pink40,
    onTertiary = Burgundy,

    background = Burgundy,
    onBackground = Cream,

    surface = BlushPink,
    onSurface = Burgundy,

    surfaceVariant = Cream,
    onSurfaceVariant = Berry,

    error = Color(0xFFB3261E),
    onError = Color.White
)

private val BurgundyDarkColorScheme = darkColorScheme(
    primary = DustyPink,
    onPrimary = Burgundy,

    secondary = Berry,
    onSecondary = Cream,

    tertiary = Pink40,
    onTertiary = Burgundy,

    background = Burgundy,
    onBackground = Cream,

    surface = Berry,
    onSurface = Cream,

    surfaceVariant = Burgundy,
    onSurfaceVariant = BlushPink
)

@Composable
fun ContactsAppTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        BurgundyDarkColorScheme
    } else {
        BurgundyColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
