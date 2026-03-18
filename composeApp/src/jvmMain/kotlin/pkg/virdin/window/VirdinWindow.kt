package pkg.virdin.window

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.outlined.BorderLeft
import androidx.compose.material.icons.outlined.BorderRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.rememberWindowState
import io.github.fletchmckee.liquid.liquefiable
import io.github.fletchmckee.liquid.liquid
import io.github.fletchmckee.liquid.rememberLiquidState
import pkg.virdin.window.models.VirdinWindowConfig
import pkg.virdin.window.objects.enums.ButtonPosition
import pkg.virdin.composelinuxutils.ScreenConfig
import pkg.virdin.window.models.VirdinWindowButtonColors
import java.awt.Rectangle
import java.awt.Toolkit
import javax.swing.SwingUtilities

@Composable
fun VirdinWindow(
    config: VirdinWindowConfig = virdinWindowConfigDefaults(),
    title: String = "Virdin Window",
    onCloseRequest: () -> Unit = {},
    state: WindowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
        size = DpSize(800.dp, 600.dp)
    ),
    windowButtonColors: VirdinWindowButtonColors = virdinDefaultWindowButtonColors(),
    alwaysOnTop: Boolean = false,
    resizable: Boolean = true,
    enabled: Boolean = true,
    focusable: Boolean = true,
    onPreviewKeyEvent: (KeyEvent) -> Boolean = { false },
    onKeyEvent: (KeyEvent) -> Boolean = { false },
    onScreenConfig: (ScreenConfig) -> Unit = {},
    titleBarContent: @Composable RowScope.()->Unit = {},
    content: @Composable BoxScope.() -> Unit = {}
) {
    Window(
        onCloseRequest = {
            onCloseRequest.invoke()
        },
        title = title,
        undecorated = true,
        transparent = true,
        resizable = resizable,
        enabled = enabled,
        focusable = focusable,
        state = state,
        onKeyEvent = onKeyEvent,
        onPreviewKeyEvent = onPreviewKeyEvent,
        alwaysOnTop = alwaysOnTop
    ) {
        val liquidState = rememberLiquidState()
        val snapState = remember { mutableStateOf<SnapState?>(null) }
        var isMaximized by remember { mutableStateOf(state.placement == WindowPlacement.Maximized) }
        val density = LocalDensity.current
        val screenConfig = remember { ScreenConfig }
        val windowShape = remember(isMaximized) {
            RoundedCornerShape(
                topStart = if (!isMaximized) config.windowTopStartRoundness.dp else 1.dp,
                topEnd = if (!isMaximized) config.windowTopEndRoundness.dp else 1.dp,
                bottomEnd = if (!isMaximized) config.windowBottomEndRoundness.dp else 1.dp,
                bottomStart = if (!isMaximized) config.windowBottomStartRoundness.dp else 1.dp
            )
        }

        LaunchedEffect(Unit) {
            snapState.value = window.enableSnapWithHint(config.snapHintColor)
            window.addComponentListener(object : java.awt.event.ComponentAdapter() {
                override fun componentResized(e: java.awt.event.ComponentEvent) {
                    val minWidth = 300
                    val minHeight = 500
                    val newWidth = window.width.coerceAtLeast(minWidth)
                    val newHeight = window.height.coerceAtLeast(minHeight)
                    if (newWidth != window.width || newHeight != window.height) {
                        window.setSize(newWidth, newHeight)
                    }
                }
            })
        }

        LaunchedEffect(state.placement, Unit) {
            if (state.placement == WindowPlacement.Maximized) {
                isMaximized = true
            }
        }

        Box(modifier = Modifier.fillMaxSize()){
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = Color(config.windowBackgroundColor).copy(alpha = config.windowBackgroundTransparency),
                        shape = windowShape
                    )
                    .liquefiable(liquidState)
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .liquid(liquidState) {
                        frost      = 30.dp
                        shape      = windowShape
                        refraction = 0.18f
                        curve      = 0.25f
                        edge       = 0.0f
                        //tint       = Color(config.windowBackgroundColor).copy(alpha = config.windowBackgroundTransparency)
                        saturation = 1.0f
                        dispersion = 0.0f
                        contrast = 1.0f
                    }
                    .border(width = 2.dp, color = Color(config.borderColor).copy(alpha = config.titleBarTransparency), shape = windowShape)
                    .onGloballyPositioned {
                        screenConfig.getSystemSize(it, density)
                        onScreenConfig.invoke(screenConfig)
                    },
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VirdinDraggableRegion(window, state, snapState = snapState, onMaximisedChange = {isMaximized = it}) {
                    VirdinTitleBar(
                        config = config,
                        liquidState = liquidState
                    ) {
                        VirdinWindowDecorations(
                            position = config.buttonPosition,
                            isMaximized = isMaximized,
                            state = state,
                            density = density,
                            snapState = snapState,
                            title = title,
                            titleColor = config.titleColor,
                            buttonColors = windowButtonColors,
                            onCloseRequest = { onCloseRequest.invoke() },
                            onMaximizeRequest = {
                                val saved = snapState.value?.preSnapBounds?.get()
                                SwingUtilities.invokeLater {
                                    if (saved != null) {
                                        with(density) {
                                            state.position = WindowPosition(saved.x.toDp(), saved.y.toDp())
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
                            },
                            onMinimizeRequest = {
                                state.isMinimized = true
                            }
                        ){
                            titleBarContent.invoke(this)
                        }

                    }
                }
                Box(
                    modifier = Modifier
                        .background(color = Color.White.copy(alpha = 0.0f))
                        .fillMaxSize()
                ) {
                    content.invoke(this)
                }
            }
        }
    }
}

@Composable
private fun VirdinWindowDecorations(
    position: ButtonPosition = ButtonPosition.GROUPED_END,
    state: WindowState,
    density: Density,
    snapState: MutableState<SnapState?>,
    isMaximized: Boolean = false,
    buttonColors: VirdinWindowButtonColors,
    title: String,
    titleColor: Long,
    onCloseRequest: () -> Unit = {},
    onMaximizeRequest: () -> Unit = {},
    onMinimizeRequest: () -> Unit = {},
    content: @Composable RowScope.() -> Unit = {}
) {

    @Composable
    fun CloseButton() {
        val interactionSource = remember { MutableInteractionSource() }
        val isHovered by interactionSource.collectIsHoveredAsState()

        Card(
            shape = CircleShape,
            interactionSource = interactionSource,
            colors = CardDefaults.cardColors().copy(
                containerColor = buttonColors.closeButtonColor,
                contentColor = buttonColors.closeButtonHintColor
            ),

            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
            modifier = Modifier.size(40.dp),
            onClick = onCloseRequest
        ) {
            if (isHovered) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Circle,
                        contentDescription = "Close",
                        tint = buttonColors.closeButtonHintColor
                    )
                }
            }
        }
    }

    @Composable
    fun MaxMinButtons() {
        val interactionSource = remember { MutableInteractionSource() }
        val isHovered by interactionSource.collectIsHoveredAsState()
        val interactionSource2 = remember { MutableInteractionSource() }
        val isHovered2 by interactionSource2.collectIsHoveredAsState()

        Row(
            horizontalArrangement = Arrangement.spacedBy(34.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // maximize/restore button
            Card(
                shape = CircleShape,
                interactionSource = interactionSource,
                colors = CardDefaults.cardColors().copy(
                    containerColor = buttonColors.maximizedButtonColor,
                    contentColor = buttonColors.maximizedButtonHintColor
                ),

                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                modifier = Modifier.size(40.dp),
                onClick = onMaximizeRequest
            ) {
                if (isHovered) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isMaximized) Icons.Filled.CloseFullscreen else Icons.Filled.OpenInFull,
                            contentDescription = if (isMaximized) "Restore" else "Maximize",
                            tint = buttonColors.maximizedButtonHintColor
                        )
                    }
                }
            }

            // minimize button
            Card(
                shape = CircleShape,
                interactionSource = interactionSource2,
                colors = CardDefaults.cardColors().copy(
                    containerColor = buttonColors.minimizedButtonColor,
                    contentColor = buttonColors.minimizedButtonHintColor
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                modifier = Modifier.size(40.dp),
                onClick = onMinimizeRequest
            ) {
                if (isHovered2) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.HorizontalRule,
                            contentDescription = "Minimize",
                            tint = buttonColors.minimizedButtonHintColor
                        )
                    }
                }
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        horizontalArrangement = Arrangement.spacedBy(34.dp, alignment = Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (position) {
            ButtonPosition.GROUPED_CENTER -> {

                Row(modifier = Modifier
                    .fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Text(title, color = Color(titleColor), fontSize = 30.sp)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(34.dp, alignment = Alignment.CenterHorizontally),
                    ) {
                        CloseButton()
                        MaxMinButtons()
                        SnapButtons(state, density, buttonColors, snapState)
                    }
                    Row(
                        modifier = Modifier.defaultMinSize(minWidth = 50.dp)
                    ) {
                        content.invoke(this)
                    }
                }
            }
            ButtonPosition.GROUPED_END -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Row(
                        modifier = Modifier.defaultMinSize(minWidth = 50.dp)
                    ) {
                        content.invoke(this)
                    }
                    Text(title, color = Color(titleColor), fontSize = 30.sp)
                    Row(
                        modifier = Modifier.wrapContentSize(),
                        horizontalArrangement = Arrangement.spacedBy(34.dp, alignment = Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CloseButton()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(34.dp)
                        ) {
                            MaxMinButtons()
                            SnapButtons(state, density, buttonColors, snapState)
                        }
                    }
                }
            }
            ButtonPosition.GROUPED_START -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Row(
                        modifier = Modifier.wrapContentSize(),
                        horizontalArrangement = Arrangement.spacedBy(34.dp, alignment = Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CloseButton()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(34.dp)
                        ) {
                            MaxMinButtons()
                            SnapButtons(state, density, buttonColors, snapState)
                        }
                    }
                    Text(title, color = Color(titleColor), fontSize = 30.sp)
                    Row(
                        modifier = Modifier.defaultMinSize(minWidth = 50.dp)
                    ) {
                        content.invoke(this)
                    }
                }
            }
            ButtonPosition.CLOSED_START -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        CloseButton()
                        Spacer(modifier = Modifier.width(34.dp))
                        content.invoke(this)
                    }
                    Text(title, color = Color(titleColor), fontSize = 30.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(34.dp)){
                        MaxMinButtons()
                        SnapButtons(state, density, buttonColors, snapState)
                    }
                }
            }
            ButtonPosition.CLOSED_END -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(34.dp)){
                        MaxMinButtons()
                        SnapButtons(state, density, buttonColors, snapState)
                    }
                    Text(title, color = Color(titleColor), fontSize = 30.sp)
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        content.invoke(this)
                        Spacer(modifier = Modifier.width(34.dp))
                        CloseButton()
                    }

                }
            }
        }
    }
}

@Composable
private fun SnapButtons(
    state: WindowState,
    density: Density,
    buttonColors: VirdinWindowButtonColors,
    snapState: MutableState<SnapState?>
) {
    val screen = Toolkit.getDefaultToolkit().screenSize

    @Composable
    fun SnapButton(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        description: String,
        color: Color,
        hintColor:Color,
        onClick: () -> Unit
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        val isHovered by interactionSource.collectIsHoveredAsState()

        Card (
            shape = CircleShape,
            modifier = Modifier
                .wrapContentSize()
                .hoverable(interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null, // 👈 removes default ripple
                    onClick = onClick
                ),
            colors = CardDefaults.cardColors().copy(
                containerColor = Color.Black.copy(alpha = 0.0f),
                contentColor = if (isHovered) hintColor else color
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (isHovered) hintColor else color,
                modifier = Modifier.height(40.dp)
                    .width(40.dp)
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SnapButton(
            icon = Icons.Outlined.BorderLeft,
            description = "Snap left",
            color = buttonColors.snapLeft,
            hintColor = buttonColors.snapLeftHint
        ) {
            if (snapState.value?.preSnapBounds?.get() == null) {
                snapState.value?.preSnapBounds?.set(
                    Rectangle(
                        (state.position as? WindowPosition.Absolute)?.x?.value?.toInt() ?: 0,
                        (state.position as? WindowPosition.Absolute)?.y?.value?.toInt() ?: 0,
                        state.size.width.value.toInt(),
                        state.size.height.value.toInt()
                    )
                )
            }
            with(density) {
                state.position = WindowPosition(0.dp, 0.dp)
                state.size = DpSize(screen.width.toDp() / 2, screen.height.toDp())
            }
        }
        SnapButton(
            icon = Icons.Outlined.BorderRight,
            description = "Snap right",
            color = buttonColors.snapRight,
            hintColor = buttonColors.snapRightHint
        ) {
            if (snapState.value?.preSnapBounds?.get() == null) {
                snapState.value?.preSnapBounds?.set(
                    Rectangle(
                        (state.position as? WindowPosition.Absolute)?.x?.value?.toInt() ?: 0,
                        (state.position as? WindowPosition.Absolute)?.y?.value?.toInt() ?: 0,
                        state.size.width.value.toInt(),
                        state.size.height.value.toInt()
                    )
                )
            }
            with(density) {
                state.position = WindowPosition(screen.width.toDp() / 2, 0.dp)
                state.size = DpSize(screen.width.toDp() / 2, screen.height.toDp())
            }
        }
    }
}