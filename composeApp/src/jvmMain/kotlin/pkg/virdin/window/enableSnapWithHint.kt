package pkg.virdin.window

fun ComposeWindow.enableSnapWithHint() {
    val screen = Toolkit.getDefaultToolkit().screenSize
    val threshold = 20
    val isDragging = AtomicBoolean(false)

    @Volatile var currentZone = SnapZone.NONE

    // build hint window
    val hintPanel = JPanel().apply {
        background = Color(100, 100, 255, 80) // semi-transparent blue
        border = javax.swing.BorderFactory.createLineBorder(Color(120, 120, 255, 160), 2)
    }
    val hintWindow = JWindow().apply {
        background = Color(0, 0, 0, 0)
        add(hintPanel)
        // place it behind the focused window
        isAlwaysOnTop = false
    }

    // track press/release via contentPane (these fire even through Compose)
    contentPane.addMouseListener(object : MouseAdapter() {
        override fun mousePressed(e: MouseEvent) {
            isDragging.set(true)
        }
        override fun mouseReleased(e: MouseEvent) {
            isDragging.set(false)
            val zone = currentZone
            SwingUtilities.invokeLater {
                hintWindow.isVisible = false
                if (zone != SnapZone.NONE) {
                    val b = snapBounds(zone, screen)
                    this@enableSnapWithHint.setLocation(b.x, b.y)
                    this@enableSnapWithHint.setSize(b.width, b.height)
                }
                currentZone = SnapZone.NONE
            }
        }
    })

    // polling thread — checks mouse position ~60fps while dragging
    Thread {
        while (true) {
            Thread.sleep(16)
            if (!isDragging.get()) continue

            val mouse = MouseInfo.getPointerInfo().location
            val sw = screen.width
            val sh = screen.height

            val newZone = when {
                mouse.x <= threshold && mouse.y <= threshold          -> SnapZone.TOP_LEFT
                mouse.x >= sw - threshold && mouse.y <= threshold     -> SnapZone.TOP_RIGHT
                mouse.y <= threshold                                   -> SnapZone.TOP
                mouse.x <= threshold                                   -> SnapZone.LEFT
                mouse.x >= sw - threshold                              -> SnapZone.RIGHT
                else                                                   -> SnapZone.NONE
            }

            if (newZone != currentZone) {
                currentZone = newZone
                SwingUtilities.invokeLater {
                    if (newZone == SnapZone.NONE) {
                        hintWindow.isVisible = false
                    } else {
                        val b = snapBounds(newZone, screen)
                        hintWindow.setBounds(b.x, b.y, b.width, b.height)
                        hintWindow.isVisible = true
                        // keep hint behind the focused window
                        hintWindow.toBack()
                        this@enableSnapWithHint.toFront()
                    }
                }
            }
        }
    }.also { it.isDaemon = true }.start()
}