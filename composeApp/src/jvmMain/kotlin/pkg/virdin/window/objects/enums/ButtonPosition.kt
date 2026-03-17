package pkg.virdin.window.objects.enums

import kotlinx.serialization.Serializable

@Serializable
enum class ButtonPosition {
    GROUPED_START,
    GROUPED_CENTER,
    GROUPED_END,
    CLOSED_START,
    CLOSED_END
}