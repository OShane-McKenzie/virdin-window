package pkg.virdin.window

import java.awt.*
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.util.concurrent.atomic.AtomicBoolean
import javax.swing.JPanel
import javax.swing.JWindow
import javax.swing.SwingUtilities

enum class SnapZone { NONE, LEFT, RIGHT, TOP, TOP_LEFT, TOP_RIGHT }

fun snapBounds(zone: SnapZone, screen: Dimension): Rectangle {
    val sw = screen.width
    val sh = screen.height
    return when (zone) {
        SnapZone.LEFT      -> Rectangle(0,      0, sw / 2, sh)
        SnapZone.RIGHT     -> Rectangle(sw / 2, 0, sw / 2, sh)
        SnapZone.TOP       -> Rectangle(0,      0, sw,     sh)
        SnapZone.TOP_LEFT  -> Rectangle(0,      0, sw / 2, sh / 2)
        SnapZone.TOP_RIGHT -> Rectangle(sw / 2, 0, sw / 2, sh / 2)
        SnapZone.NONE      -> Rectangle(0,      0, 0,      0)
    }
}