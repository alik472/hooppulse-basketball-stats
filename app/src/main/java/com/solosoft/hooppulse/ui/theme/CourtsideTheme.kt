package com.solosoft.hooppulse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.solosoft.hooppulse.R

object CourtsideColors {
    val Obsidian = Color(0xFF0B0F17)
    val SlateCard = Color(0xFF131B2A)
    val ElevatedSlate = Color(0xFF1B263B)
    val InsetPanel = Color(0xFF0F1623)
    val ChalkBorder = Color(0xFF2B3B58)
    val SubtleBorder = Color(0xFF1E2B42)

    val BlazeOrange = Color(0xFFFF6B1A)
    val BlazeOrangeDark = Color(0xFFD44E07)
    val ScoreboardGold = Color(0xFFFFB800)
    val SwishEmerald = Color(0xFF10B981)
    val RimCrimson = Color(0xFFEF4444)
    val BroadcastCyan = Color(0xFF38BDF8)
    val HardwoodLight = Color(0xFFD69A55)
    val HardwoodMid = Color(0xFFC28540)
    val HardwoodPaint = Color(0xFF9F3E18)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

val DisplayFont = FontFamily(
    Font(R.font.barlow_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_bold, FontWeight.Bold),
    Font(R.font.barlow_extrabold, FontWeight.ExtraBold),
)

val UiFont = FontFamily(
    Font(R.font.barlow_ui_regular, FontWeight.Normal),
    Font(R.font.barlow_ui_medium, FontWeight.Medium),
    Font(R.font.barlow_ui_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_ui_bold, FontWeight.Bold),
)

private val CourtsideScheme = darkColorScheme(
    primary = CourtsideColors.BlazeOrange,
    onPrimary = Color.White,
    secondary = CourtsideColors.ScoreboardGold,
    onSecondary = CourtsideColors.Obsidian,
    tertiary = CourtsideColors.SwishEmerald,
    background = CourtsideColors.Obsidian,
    onBackground = CourtsideColors.TextPrimary,
    surface = CourtsideColors.SlateCard,
    onSurface = CourtsideColors.TextPrimary,
    surfaceVariant = CourtsideColors.ElevatedSlate,
    onSurfaceVariant = CourtsideColors.TextSecondary,
    outline = CourtsideColors.ChalkBorder,
    error = CourtsideColors.RimCrimson,
)

private val CourtsideTypography = Typography(
    displayLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 44.sp, letterSpacing = 0.5.sp),
    headlineLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, letterSpacing = 0.4.sp),
    headlineMedium = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = 0.4.sp),
    titleLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, letterSpacing = 0.3.sp),
    titleMedium = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 15.sp),
    bodyLarge = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = UiFont, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.6.sp),
)

@Composable
fun HoopPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CourtsideScheme,
        typography = CourtsideTypography,
        content = content,
    )
}
