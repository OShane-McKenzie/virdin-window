package pkg.virdin.window

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pkg.virdin.window.objects.singletons.VirdinComponentColors


// ── Button ────────────────────────────────────────────────────────────────────

@Composable
fun VirdinButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = VirdinComponentColors.CrownGold,
    contentColor: Color = VirdinComponentColors.InkBlack,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val bgColor by animateColorAsState(
        when {
            !enabled -> VirdinComponentColors.FeatherGrayLight2
            isPressed -> VirdinComponentColors.DeepGoldenYellow
            isHovered -> VirdinComponentColors.DesertSkyBlue
            else -> containerColor
        },
        animationSpec = tween(120)
    )

    val elevation by animateDpAsState(
        if (isPressed) 1.dp else if (isHovered) 6.dp else 3.dp,
        animationSpec = tween(120)
    )

    Box(
        modifier = modifier
            .shadow(elevation, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val color = if (enabled) contentColor else VirdinComponentColors.WingGray
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides color
        ) {
            content()
        }
    }
}


// ── Text Button ───────────────────────────────────────────────────────────────

@Composable
fun VirdinTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = VirdinComponentColors.CrownGold,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val color by animateColorAsState(
        when {
            !enabled -> VirdinComponentColors.WingGray
            isPressed -> VirdinComponentColors.DeepGoldenYellow
            isHovered -> VirdinComponentColors.DesertSkyBlue
            else -> contentColor
        },
        animationSpec = tween(120)
    )

    val bgColor by animateColorAsState(
        if (isHovered && enabled) VirdinComponentColors.CrownGold.copy(alpha = 0.10f)
        else Color.Transparent,
        animationSpec = tween(120)
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides color
        ) {
            content()
        }
    }
}


// ── Floating Action Button ────────────────────────────────────────────────────

@Composable
fun VirdinFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.Add,
    contentDescription: String = "Action",
    containerColor: Color = VirdinComponentColors.CrownGold,
    contentColor: Color = VirdinComponentColors.InkBlack,
    size: Dp = 56.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()

    val bgColor by animateColorAsState(
        when {
            isPressed -> VirdinComponentColors.DeepGoldenYellow
            isHovered -> VirdinComponentColors.DesertSkyBlue
            else -> containerColor
        },
        animationSpec = tween(120)
    )

    val elevation by animateDpAsState(
        if (isPressed) 4.dp else if (isHovered) 12.dp else 8.dp,
        animationSpec = tween(120)
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation, CircleShape)
            .clip(CircleShape)
            .background(bgColor)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(size * 0.45f)
        )
    }
}


// ── TextField ─────────────────────────────────────────────────────────────────

@Composable
fun VirdinTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textColor: Color = VirdinComponentColors.InkBlack,
    placeholderColor: Color = VirdinComponentColors.WingGray,
    backgroundColor: Color = VirdinComponentColors.OffWhite,
    focusedIndicatorColor: Color = VirdinComponentColors.CrownGold,
    unfocusedIndicatorColor: Color = VirdinComponentColors.FeatherGrayDark
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val indicatorColor by animateColorAsState(
        if (isFocused) focusedIndicatorColor else unfocusedIndicatorColor,
        animationSpec = tween(150)
    )

    val indicatorHeight by animateDpAsState(
        if (isFocused) 2.dp else 1.dp,
        animationSpec = tween(150)
    )

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        textStyle = TextStyle(
            color = if (enabled) textColor else VirdinComponentColors.WingGray,
            fontSize = 15.sp
        ),
        cursorBrush = SolidColor(VirdinComponentColors.CrownGold),
        modifier = modifier
            .defaultMinSize(minWidth = 200.dp)
            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
            .background(
                if (enabled) backgroundColor else VirdinComponentColors.FeatherGrayLight2
            )
            .drawBehind {
                drawRect(
                    color = indicatorColor,
                    topLeft = Offset(0f, size.height - indicatorHeight.toPx()),
                    size = Size(size.width, indicatorHeight.toPx())
                )
            }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        decorationBox = { innerField ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = placeholderColor,
                        fontSize = 15.sp
                    )
                }
                innerField()
            }
        }
    )
}


// ── Outlined TextField ────────────────────────────────────────────────────────

@Composable
fun VirdinOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textColor: Color = VirdinComponentColors.InkBlack,
    placeholderColor: Color = VirdinComponentColors.WingGray,
    backgroundColor: Color = VirdinComponentColors.OffWhite,
    focusedBorderColor: Color = VirdinComponentColors.CrownGold,
    unfocusedBorderColor: Color = VirdinComponentColors.FeatherGrayDark
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        if (isFocused) focusedBorderColor else unfocusedBorderColor,
        animationSpec = tween(150)
    )

    val borderWidth by animateDpAsState(
        if (isFocused) 2.dp else 1.dp,
        animationSpec = tween(150)
    )

    val shape = RoundedCornerShape(6.dp)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        textStyle = TextStyle(
            color = if (enabled) textColor else VirdinComponentColors.WingGray,
            fontSize = 15.sp
        ),
        cursorBrush = SolidColor(VirdinComponentColors.CrownGold),
        modifier = modifier
            .defaultMinSize(minWidth = 200.dp)
            .clip(shape)
            .background(if (enabled) backgroundColor else VirdinComponentColors.FeatherGrayLight2)
            .border(borderWidth, borderColor, shape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        decorationBox = { innerField ->
            Box {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = placeholderColor,
                        fontSize = 15.sp
                    )
                }
                innerField()
            }
        }
    )
}


// ── Checkbox ──────────────────────────────────────────────────────────────────

@Composable
fun VirdinCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedColor: Color = VirdinComponentColors.CrownGold,
    uncheckedBorderColor: Color = VirdinComponentColors.WingGray,
    checkmarkColor: Color = VirdinComponentColors.InkBlack,
    label: String = "",
    labelColor: Color = VirdinComponentColors.InkBlack
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val boxColor by animateColorAsState(
        when {
            !enabled -> VirdinComponentColors.FeatherGrayLight2
            checked -> checkedColor
            isHovered -> checkedColor.copy(alpha = 0.15f)
            else -> Color.Transparent
        },
        animationSpec = tween(150)
    )

    val borderColor by animateColorAsState(
        when {
            !enabled -> VirdinComponentColors.FeatherGrayLight
            checked -> checkedColor
            isHovered -> checkedColor.copy(alpha = 0.6f)
            else -> uncheckedBorderColor
        },
        animationSpec = tween(150)
    )

    Row(
        modifier = modifier
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled
            ) { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(boxColor)
                .border(1.5.dp, borderColor, RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = checkmarkColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        if (label.isNotEmpty()) {
            Text(
                text = label,
                color = if (enabled) labelColor else VirdinComponentColors.WingGray,
                fontSize = 14.sp
            )
        }
    }
}


// ── Radio Button ──────────────────────────────────────────────────────────────

@Composable
fun VirdinRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selectedColor: Color = VirdinComponentColors.CrownGold,
    unselectedBorderColor: Color = VirdinComponentColors.WingGray,
    label: String = "",
    labelColor: Color = VirdinComponentColors.InkBlack
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val ringColor by animateColorAsState(
        when {
            !enabled -> VirdinComponentColors.FeatherGrayLight
            selected -> selectedColor
            isHovered -> selectedColor.copy(alpha = 0.6f)
            else -> unselectedBorderColor
        },
        animationSpec = tween(150)
    )

    val dotColor by animateColorAsState(
        if (selected && enabled) selectedColor else Color.Transparent,
        animationSpec = tween(150)
    )

    Row(
        modifier = modifier
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(1.5.dp, ringColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        if (label.isNotEmpty()) {
            Text(
                text = label,
                color = if (enabled) labelColor else VirdinComponentColors.WingGray,
                fontSize = 14.sp
            )
        }
    }
}