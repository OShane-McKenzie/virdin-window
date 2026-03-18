package pkg.virdin.window

import java.awt.*
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

enum class SnapZone { NONE, LEFT, RIGHT, TOP, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

data class SnapState(
    val isDragging: AtomicBoolean,
    val preSnapBounds: AtomicReference<Rectangle?>,
    val snapCooldownUntil: AtomicReference<Long>
)
fun snapBounds(zone: SnapZone, screen: Dimension): Rectangle {
    val sw = screen.width
    val sh = screen.height
    return when (zone) {
        SnapZone.LEFT         -> Rectangle(0,      0,      sw / 2, sh)
        SnapZone.RIGHT        -> Rectangle(sw / 2, 0,      sw / 2, sh)
        SnapZone.TOP          -> Rectangle(0,      0,      sw,     sh)
        SnapZone.TOP_LEFT     -> Rectangle(0,      0,      sw / 2, sh / 2)
        SnapZone.TOP_RIGHT    -> Rectangle(sw / 2, 0,      sw / 2, sh / 2)
        SnapZone.BOTTOM_LEFT  -> Rectangle(0,      sh / 2, sw / 2, sh / 2)
        SnapZone.BOTTOM_RIGHT -> Rectangle(sw / 2, sh / 2, sw / 2, sh / 2)
        SnapZone.NONE         -> Rectangle(0,      0,      0,      0)
    }
}