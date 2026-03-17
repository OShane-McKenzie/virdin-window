package pkg.virdin.window.models

import androidx.compose.ui.graphics.Color
import pkg.virdin.window.VirdinColors

data class VirdinWindowButtonColors(
    val closeButtonColor: Color = Color.Red,
    val closeButtonHintColor: Color = VirdinColors.SoftCharcoal,

    val maximizedButtonColor: Color = Color.White,
    val maximizedButtonHintColor: Color = VirdinColors.SoftCharcoal,

    val minimizedButtonColor: Color = Color.Black,
    val minimizedButtonHintColor: Color = VirdinColors.BrightFeatherYellow,
    val snapLeft: Color = Color.Black.copy(alpha = 0.0f)
)