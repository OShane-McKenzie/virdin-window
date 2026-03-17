package pkg.virdin.window

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import java.awt.MouseInfo
import java.awt.Rectangle
import java.awt.Toolkit
import javax.swing.SwingUtilities
import kotlin.math.hypot

@Composable
fun VirdinDraggableRegion(){
    Box(
        modifier = Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                var lastClickTime = 0L
                val doubleClickThreshold = 300L

                while (true) {
                    val event = awaitPointerEvent()
                    val pressed = event.changes.any { it.pressed }
                    val wasPressed = snapState.value?.isDragging?.get() == true

                    if (pressed && !wasPressed) {
                        val now = System.currentTimeMillis()
                        val pressPos = MouseInfo.getPointerInfo().location

                        // ── double click ──────────────────────────────
                        if ((now - lastClickTime) < doubleClickThreshold) {
                            lastClickTime = 0L
                            val saved = snapState.value?.preSnapBounds?.get()
                            SwingUtilities.invokeLater {
                                if (saved != null) {
                                    with(density) {
                                        state.position = WindowPosition(
                                            (pressPos.x - saved.width / 2).toDp(),
                                            (pressPos.y - 40).toDp()
                                        )
                                        state.size = DpSize(saved.width.toDp(), saved.height.toDp())
                                    }
                                    snapState.value?.preSnapBounds?.set(null)
                                    snapState.value?.snapCooldownUntil?.set(System.currentTimeMillis() + 1000L)
                                    isMaximized = false
                                } else {
                                    snapState.value?.preSnapBounds?.set(
                                        Rectangle(window.location.x, window.location.y, window.width, window.height)
                                    )
                                    val screen = Toolkit.getDefaultToolkit().screenSize
                                    with(density) {
                                        state.position = WindowPosition(0.dp, 0.dp)
                                        state.size = DpSize(screen.width.toDp(), screen.height.toDp())
                                    }
                                    isMaximized = true
                                }
                            }
                            snapState.value?.isDragging?.set(false)
                            continue
                        }

                        lastClickTime = now

                        // wait for double click or drag intent
                        lastClickTime = now

                        // wait briefly to see if this is a drag or just a click
                        var movedEnough = false
                        var secondPress = false
                        val guardStart = System.currentTimeMillis()
                        while (System.currentTimeMillis() - guardStart < 150) {
                            val peek = awaitPointerEvent()
                            if (!peek.changes.any { it.pressed }) break // released without moving — single click
                            val current = MouseInfo.getPointerInfo().location
                            val dist = hypot(
                                (current.x - pressPos.x).toDouble(),
                                (current.y - pressPos.y).toDouble()
                            )
                            if (dist > 8) {
                                movedEnough = true
                                break
                            }
                        }

                        if (!movedEnough) {
                            snapState.value?.isDragging?.set(false)
                            continue // single click — do nothing, double click handled at top of loop
                        }

                        // check if a second press arrived — treat as double click

                        // ── drag ──────────────────────────────────────
                        val saved = snapState.value?.preSnapBounds?.get()
                        if (saved != null) {

                            // drag from maximized/snapped
                            val clickOffsetX = pressPos.x - window.location.x  // relative to window, not screen
                            val clickRatioX = clickOffsetX.toFloat() / window.width.toFloat()
                            val restoredOffsetX = (clickRatioX * saved.width).toInt()
                            var triggered = false
                            snapState.value?.isDragging?.set(true)
                            while (true) {
                                val next = awaitPointerEvent()
                                if (!next.changes.any { it.pressed }) break
                                val current = MouseInfo.getPointerInfo().location
                                if (!triggered && hypot(
                                        (current.x - pressPos.x).toDouble(),
                                        (current.y - pressPos.y).toDouble()
                                    ) > 30
                                ) {
                                    triggered = true
                                    SwingUtilities.invokeLater {
                                        val m = MouseInfo.getPointerInfo().location
                                        window.setBounds(m.x - restoredOffsetX, m.y - 40, saved.width, saved.height)
                                    }
                                    snapState.value?.preSnapBounds?.set(null)
                                    snapState.value?.snapCooldownUntil?.set(System.currentTimeMillis() + 1000L)
                                    isMaximized = false
                                }
                                if (triggered) {
                                    val m = MouseInfo.getPointerInfo().location
                                    SwingUtilities.invokeLater {
                                        window.setLocation(m.x - restoredOffsetX, m.y - 40)
                                    }
                                }
                            }
                            snapState.value?.isDragging?.set(false)
                        } else {
                            // normal drag
                            val winStart = window.location
                            val offsetX = pressPos.x - winStart.x
                            val offsetY = pressPos.y - winStart.y
                            snapState.value?.isDragging?.set(true)
                            while (true) {
                                val next = awaitPointerEvent()
                                if (!next.changes.any { it.pressed }) break
                                val m = MouseInfo.getPointerInfo().location
                                SwingUtilities.invokeLater {
                                    window.setLocation(m.x - offsetX, m.y - offsetY)
                                }
                            }
                            snapState.value?.isDragging?.set(false)
                        }
                    }

                    snapState.value?.isDragging?.set(pressed)
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.99f)
                .height(80.dp)
                .background(
                    color = Color(config.titleBarColor).copy(alpha = config.titleBarTransparency),
                    shape = RoundedCornerShape(50)
                )
                .border(
                    width = 2.dp,
                    color = Color(config.titleBarColor).copy(alpha = config.titleBarTransparency),
                    shape = RoundedCornerShape(50)
                )
        ) {}
    }
}