package pkg.virdin.window

import androidx.compose.ui.awt.ComposeWindow
import java.awt.Color
import java.awt.MouseInfo
import java.awt.Rectangle
import java.awt.Toolkit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.swing.JPanel
import javax.swing.JWindow
import javax.swing.SwingUtilities

fun ComposeWindow.enableSnapWithHint(hintColor:Long = 0L): SnapState {

    val screen = Toolkit.getDefaultToolkit().screenSize
    val screenInsets = Toolkit.getDefaultToolkit().getScreenInsets(graphicsConfiguration)
    val workArea = Rectangle(
        screenInsets.left,
        screenInsets.top,
        screen.width - screenInsets.left - screenInsets.right,
        screen.height - screenInsets.top - screenInsets.bottom
    )
    val threshold = 70
    val isDragging = AtomicBoolean(false)
    val currentZone = AtomicReference(SnapZone.NONE)
    val preSnapBounds = AtomicReference<Rectangle?>(null)
    val snapCooldownUntil = AtomicReference(0L)

    val parsedHintColor: Color = if (hintColor == 0L) {
        Color(255, 200, 0, 220) // default
    } else {
        val a = ((hintColor shr 24) and 0xFF).toInt()
        val r = ((hintColor shr 16) and 0xFF).toInt()
        val g = ((hintColor shr  8) and 0xFF).toInt()
        val b = ((hintColor shr  0) and 0xFF).toInt()
        Color(r, g, b, a)
    }

    fun clampToWorkArea(b: Rectangle): Rectangle {
        val x = b.x.coerceAtLeast(workArea.x)
        val y = b.y.coerceAtLeast(workArea.y)
        val w = b.width.coerceAtMost(workArea.width)
        val h = b.height.coerceAtMost(workArea.height)
        return Rectangle(x, y, w, h)
    }

    val hintPanel = object : JPanel() {
        init { isOpaque = false }
        override fun paintComponent(g: java.awt.Graphics) {
            val g2 = g as java.awt.Graphics2D
            g2.setRenderingHint(
                java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON
            )
            g2.composite = java.awt.AlphaComposite.Clear
            g2.fillRect(0, 0, width, height)
            g2.composite = java.awt.AlphaComposite.SrcOver

            // outer shadow border
            g2.color = Color(0, 0, 0, 220)
            g2.stroke = java.awt.BasicStroke(6f)
            g2.drawRect(3, 3, width - 6, height - 6)

            // ✅ use the parsed hint color
            g2.color = parsedHintColor
            g2.stroke = java.awt.BasicStroke(3f)
            g2.drawRect(3, 3, width - 6, height - 6)
        }
    }
    val hintWindow = JWindow().apply {
        background = Color(0, 0, 0, 0)
        add(hintPanel)
        isAlwaysOnTop = false
        type = java.awt.Window.Type.POPUP
    }

    Thread {
        var wasDragging = false

        while (true) {
            Thread.sleep(8)
            val dragging = isDragging.get()

            if (wasDragging && !dragging) {
                val zone = currentZone.get()
                SwingUtilities.invokeAndWait {
                    hintWindow.isVisible = false
                    if (zone != SnapZone.NONE) {
                        preSnapBounds.set(Rectangle(location.x, location.y, width, height))
                        val b = clampToWorkArea(snapBounds(zone, screen))
                        this@enableSnapWithHint.setBounds(b.x, b.y, b.width, b.height)
                    }
                    currentZone.set(SnapZone.NONE)
                }
            }

            wasDragging = dragging
            if (!dragging) continue

            if (System.currentTimeMillis() < snapCooldownUntil.get()) {
                SwingUtilities.invokeLater { hintWindow.isVisible = false }
                currentZone.set(SnapZone.NONE)
                continue
            }

            val mouse = MouseInfo.getPointerInfo().location
            val sw = screen.width
            val sh = screen.height

            val newZone = when {
                mouse.x <= threshold && mouse.y <= threshold           -> SnapZone.TOP_LEFT
                mouse.x >= sw - threshold && mouse.y <= threshold      -> SnapZone.TOP_RIGHT
                mouse.x <= threshold && mouse.y >= sh - threshold      -> SnapZone.BOTTOM_LEFT
                mouse.x >= sw - threshold && mouse.y >= sh - threshold -> SnapZone.BOTTOM_RIGHT
                mouse.y <= threshold                                    -> SnapZone.TOP
                mouse.x <= threshold                                    -> SnapZone.LEFT
                mouse.x >= sw - threshold                               -> SnapZone.RIGHT
                else                                                    -> SnapZone.NONE
            }

            if (newZone != currentZone.get()) {
                currentZone.set(newZone)
                // run on EDT immediately without queuing
                SwingUtilities.invokeAndWait {
                    if (newZone == SnapZone.NONE) {
                        hintWindow.isVisible = false
                    } else {
                        val b = clampToWorkArea(snapBounds(newZone, screen))
                        hintWindow.setBounds(b.x, b.y, b.width, b.height)
                        hintWindow.isVisible = true
                        hintWindow.toBack()
                        this@enableSnapWithHint.toFront()
                    }
                }
            }
        }
    }.also { it.isDaemon = true }.start()

    return SnapState(isDragging, preSnapBounds, snapCooldownUntil)
}