package dev.starter.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.*
import dev.starter.app.R
import dev.starter.app.domain.Appearance

internal val actionShape = RoundedCornerShape(10.dp)

private val light = lightColorScheme(
    primary = Color(0xFF1552BA), onPrimary = Color.White,
    surface = Color(0xFFF6F8FD), onSurface = Color(0xFF182944),
    primaryContainer = Color(0xFFDCE8FF), onPrimaryContainer = Color(0xFF102E62),
)
private val dark = darkColorScheme(
    primary = Color(0xFF76E5CA), onPrimary = Color(0xFF00382D),
    surface = Color(0xFF10151F), onSurface = Color(0xFFE7EEFC),
    primaryContainer = Color(0xFF173D40), onPrimaryContainer = Color(0xFFAFFAE9),
)
private val vazir = FontFamily(Font(R.font.vazir))
private val type = Typography().let {
    it.copy(
        headlineMedium = it.headlineMedium.copy(fontFamily = vazir),
        displayLarge = it.displayLarge.copy(fontFamily = vazir),
        titleLarge = it.titleLarge.copy(fontFamily = vazir),
        bodyLarge = it.bodyLarge.copy(fontFamily = vazir),
        bodyMedium = it.bodyMedium.copy(fontFamily = vazir),
        labelLarge = it.labelLarge.copy(fontFamily = vazir),
    )
}

@Composable
fun StarterTheme(mode: Appearance, content: @Composable () -> Unit) {
    val night = when (mode) {
        Appearance.System -> isSystemInDarkTheme()
        Appearance.Light -> false
        Appearance.Dark -> true
    }
    MaterialTheme(colorScheme = if (night) dark else light, typography = type, content = content)
}
