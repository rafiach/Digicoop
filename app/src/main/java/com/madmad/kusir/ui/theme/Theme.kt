package com.madmad.kusir.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

//private val DarkColorScheme = darkColorScheme(
//    primary = Purple80,
//    secondary = PurpleGrey80,
//    tertiary = Pink80
//)
//
//private val LightColorScheme = lightColorScheme(
//    primary = Purple40,
//    secondary = PurpleGrey40,
//    tertiary = Pink40
//
//    /* Other default colors to override
//    background = Color(0xFFFFFBFE),
//    surface = Color(0xFFFFFBFE),
//    onPrimary = Color.White,
//    onSecondary = Color.White,
//    onTertiary = Color.White,
//    onBackground = Color(0xFF1C1B1F),
//    onSurface = Color(0xFF1C1B1F),
//    */
//)
val MidnightNavy = Color(0xFF1C223A)
val BeigeCream = Color(0xFFE5D4B6)
val VividOrange = Color(0xFFF44E1C)
val BeigeVariant = Color(0xFFF4F1E8)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceDark = Color(0xFF2E344E)

private val LightColorScheme = lightColorScheme(
    primary = BeigeCream,
    secondary = VividOrange,
    background = BeigeCream,
    surface = SurfaceLight,
    onPrimary = MidnightNavy,
    onSecondary = Color.White,
    onBackground = MidnightNavy,
    onSurface = MidnightNavy,
)

private val DarkColorScheme = darkColorScheme(
    primary = MidnightNavy,
    secondary = VividOrange,
    background = MidnightNavy,
    surface = SurfaceDark,
    onPrimary = BeigeCream,
    onSecondary = Color.Black,
    onBackground = BeigeCream,
    onSurface = BeigeCream,
)


@Composable
fun KusirTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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