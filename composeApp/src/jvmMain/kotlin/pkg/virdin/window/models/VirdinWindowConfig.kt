package pkg.virdin.window.models

import kotlinx.serialization.Serializable
import pkg.virdin.window.objects.enums.ButtonPosition

@Serializable
data class VirdinWindowConfig(
    val titleBarColor:Long,
    val titleBarTransparency: Float,
    val windowBackgroundColor: Long,
    val windowBackgroundTransparency: Float,
    val windowTopStartRoundness: Int,
    val windowTopEndRoundness: Int,
    val windowBottomStartRoundness: Int,
    val windowBottomEndRoundness: Int,
    val borderColor: Long,
    val buttonPosition: ButtonPosition,
    val snapHintColor: Long,
    val titleColor:Long,
)
