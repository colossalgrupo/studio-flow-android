package com.colossalgrupo.studioflow.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.colossalgrupo.studioflow.R

val Jakarta = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_medium, FontWeight.Medium),
    Font(R.font.jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.jakarta_bold, FontWeight.Bold),
    Font(R.font.jakarta_extrabold, FontWeight.ExtraBold)
)

private fun style(size: Int, line: Int, weight: FontWeight) =
    TextStyle(fontFamily = Jakarta, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)

val StudioScheduleTypography = Typography(
    displaySmall = style(34, 40, FontWeight.ExtraBold),
    headlineMedium = style(28, 34, FontWeight.ExtraBold),
    headlineSmall = style(24, 30, FontWeight.ExtraBold),
    titleLarge = style(20, 26, FontWeight.ExtraBold),
    titleMedium = style(16, 22, FontWeight.ExtraBold),
    titleSmall = style(15, 20, FontWeight.Bold),
    bodyLarge = style(15, 23, FontWeight.Medium),
    bodyMedium = style(14, 21, FontWeight.Medium),
    bodySmall = style(12, 17, FontWeight.Medium),
    labelLarge = style(15, 20, FontWeight.Bold),
    labelMedium = style(13, 18, FontWeight.Bold),
    labelSmall = style(11, 15, FontWeight.Bold)
)
