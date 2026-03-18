package pkg.virdin.window

import androidx.compose.ui.graphics.Color
import pkg.virdin.window.models.VirdinWindowButtonColors
import pkg.virdin.window.models.VirdinWindowConfig
import pkg.virdin.window.objects.enums.ButtonPosition
import pkg.virdin.window.objects.singletons.VirdinColors


fun virdinWindowConfigDefaults(): VirdinWindowConfig {
    return VirdinWindowConfig(

        titleBarColor = 0xFFFFD84A,
        titleBarTransparency = 0.8f,

        windowBackgroundColor = 0xFFE1E1E1,
        windowBackgroundTransparency = 0.98f,

        windowTopStartRoundness = 13,
        windowTopEndRoundness   = 13,
        windowBottomStartRoundness = 13,
        windowBottomEndRoundness   = 13,

        borderColor = 0xFFFFD84A,
        snapHintColor = 0xFFFFD84A,
        titleColor = 0xFF000000,
        buttonPosition = ButtonPosition.CLOSED_START
    )
}

fun virdinDefaultWindowButtonColors(): VirdinWindowButtonColors{
    return VirdinWindowButtonColors(
        closeButtonColor = Color.Red,
        closeButtonHintColor = VirdinColors.SoftCharcoal,

        maximizedButtonColor = Color.White,
        maximizedButtonHintColor = VirdinColors.SoftCharcoal,

        minimizedButtonColor = Color.Black,
        minimizedButtonHintColor = VirdinColors.BrightFeatherYellow,

        snapLeft = VirdinColors.InkBlack,
        snapRight = VirdinColors.InkBlack,
        snapLeftHint = Color.Blue,
        snapRightHint = Color.Blue
    )
}


