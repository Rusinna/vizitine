@file:OptIn(ExperimentalTextApi::class)

package lt.vilniustech.gsk.mkdfs_23.rusne.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import lt.vilniustech.gsk.mkdfs_23.rusne.R

val Red = Color(0xFFBF300F)
val Teal = Color(0xFF9CC1D9)
val Dark = Color(0xFF131026)
val MonitorBg = Color(0xFF1A1F38)
val MonitorBorder = Color(0xFF2A3060)
val TextMuted = Color(0xFFB8CDD8)
val GradStart = Color(0xFF260801)
val GradEnd = Color(0xFF59220E)

val BarlowCondensed = FontFamily(
    Font(R.font.barlow_condensed_light, FontWeight.Light),
    Font(R.font.barlow_condensed_regular, FontWeight.Normal),
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_condensed_black, FontWeight.Black),
)

val BebasNeue = FontFamily(Font(R.font.bebas_neue))

private fun bricolage(weight: Int) = Font(
    R.font.bricolage_grotesque,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Bricolage = FontFamily(bricolage(200), bricolage(300), bricolage(400), bricolage(500), bricolage(600))

private val Colors = darkColorScheme(
    primary = Red,
    onPrimary = Color.White,
    secondary = Teal,
    onSecondary = Dark,
    background = Dark,
    onBackground = Color.White,
    surface = Dark,
    onSurface = Color.White,
    surfaceVariant = MonitorBg,
    onSurfaceVariant = TextMuted,
    surfaceContainer = MonitorBg,
    surfaceContainerHigh = MonitorBg,
    surfaceContainerHighest = MonitorBorder,
    outline = MonitorBorder,
    error = Color(0xFFFF6B4A),
)

private fun head(size: Int, weight: FontWeight = FontWeight.Black) = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (size * 0.92f).sp,
    letterSpacing = 0.02.em,
)

private fun body(size: Int, weight: Int, lineHeight: Float) = TextStyle(
    fontFamily = Bricolage,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = (size * lineHeight).sp,
)

private fun mono(size: Int, spacing: Double = 0.06) = TextStyle(
    fontFamily = BebasNeue,
    fontSize = size.sp,
    letterSpacing = spacing.em,
)

private val AppTypography = Typography(
    displayLarge = head(84).copy(lineHeight = 74.sp),
    displayMedium = head(64).copy(lineHeight = 57.sp),
    displaySmall = head(48, FontWeight.SemiBold),
    headlineLarge = head(44),
    headlineMedium = head(34),
    headlineSmall = head(28),
    titleLarge = mono(26),
    titleMedium = body(17, 400, 1.4f),
    titleSmall = body(15, 400, 1.4f),
    bodyLarge = body(17, 200, 1.6f),
    bodyMedium = body(15, 200, 1.6f),
    bodySmall = body(13, 300, 1.5f),
    labelLarge = mono(19),
    labelMedium = body(13, 400, 1.4f).copy(letterSpacing = 0.04.em),
    labelSmall = body(12, 400, 1.4f).copy(letterSpacing = 0.04.em),
)

@Composable
fun VizitineTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = AppTypography) {
        CompositionLocalProvider(LocalContentColor provides Colors.onBackground, content = content)
    }
}
