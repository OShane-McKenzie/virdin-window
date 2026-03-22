package pkg.virdin.window

import androidx.compose.ui.window.application

fun main() = application {
    VirdinWindow(
        onCloseRequest = ::exitApplication
    ) {  }
}
