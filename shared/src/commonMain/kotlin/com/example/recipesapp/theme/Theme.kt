package com.example.recipesapp.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import recipesapp.shared.generated.resources.Res
import recipesapp.shared.generated.resources.montserrat_bold
import recipesapp.shared.generated.resources.montserrat_regular

val PrimaryOrange = Color(0xFFFF6B35)
val SecondaryTeal = Color(0xFF2EC4B6)
val CreamBackground = Color(0xFFFFFBF7)
val SurfaceWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF1A1A1A)

private val AppColorScheme = lightColorScheme(
    primary = PrimaryOrange,
    secondary = SecondaryTeal,
    background = CreamBackground,
    surface = SurfaceWhite,
    onPrimary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val montserrat = FontFamily(
        Font(Res.font.montserrat_regular, FontWeight.Normal),
        Font(Res.font.montserrat_bold, FontWeight.Bold)
    )

    val defaultTypography = Typography()
    val customTypography = defaultTypography.copy(
        headlineMedium = defaultTypography.headlineMedium.copy(
            fontFamily = montserrat,
            fontWeight = FontWeight.Bold
        ),
        bodyLarge = defaultTypography.bodyLarge.copy(
            fontFamily = montserrat,
            fontWeight = FontWeight.Normal
        ),
        labelLarge = defaultTypography.labelLarge.copy(
            fontFamily = montserrat,
            fontWeight = FontWeight.Bold
        )
    )

    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = customTypography,
        content = content
    )
}