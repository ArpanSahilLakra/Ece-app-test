package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val IndigoPrimary = Color(0xFF4F46E5)
val IndigoDeep = Color(0xFF1E1B4B)
val IndigoContainerLight = Color(0xFFE0E7FF)
val IndigoContainerDark = Color(0xFF312E81)

val TealAccent = Color(0xFF0D9488)
val TealContainerLight = Color(0xFFCCFBF1)
val TealContainerDark = Color(0xFF134E4A)

val MathPurple = Color(0xFF7C3AED)
val PhysicsBlue = Color(0xFF0284C7)
val ChemistryOrange = Color(0xFFEA580C)
val EceTeal = Color(0xFF0D9488)

val VerifiedGreen = Color(0xFF059669)
val VerifiedGreenBg = Color(0xFFD1FAE5)
val AiBlue = Color(0xFF0284C7)
val AiBlueBg = Color(0xFFE0F2FE)
val PracticeAmber = Color(0xFFD97706)
val PracticeAmberBg = Color(0xFFFEF3C7)
val TypoRed = Color(0xFFDC2626)
val TypoRedBg = Color(0xFFFEE2E2)

val DarkBackground = Color(0xFF0B1120)
val DarkSurface = Color(0xFF172033)
val DarkSurfaceVariant = Color(0xFF23304A)

val LightBackground = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE2E8F0)

fun subjectColor(subjectCode: String): Color = when {
    subjectCode.startsWith("BSC101") -> MathPurple
    subjectCode.startsWith("BSC102") -> PhysicsBlue
    subjectCode.startsWith("BSC103") -> ChemistryOrange
    subjectCode.startsWith("ECE101") -> EceTeal
    else -> IndigoPrimary
}
