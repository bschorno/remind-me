package com.bschorno.remind_me.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bschorno.remind_me.R
import com.bschorno.remind_me.ui.theme.PersonalStyle
import com.bschorno.remind_me.ui.theme.PsType
import com.bschorno.remind_me.ui.theme.Radius

// Kotlin versions of the Personal Style components. Screens build from these and the tokens;
// anything not here is composed from surface-1 + line containers, radius-md controls,
// text-label for clickable text and mono for numbers.

/** Disabled controls: 45% opacity. */
private const val DISABLED_ALPHA = 0.45f

// ---------------------------------------------------------------------------------------------
// Icons

/** A Lucide icon (res/drawable/ic_lucide_*). 20dp in buttons, inputs and lists; 24dp standalone. */
@Composable
fun PsIcon(
    @DrawableRes icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalContentColor.current
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size)
    )
}

/** An icon-only button: a label for accessibility and a tooltip on long-press. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PsIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = PersonalStyle.colors.ink
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip(shape = Radius.md) { Text(contentDescription, style = PsType.small) } },
        state = rememberTooltipState(),
        modifier = modifier
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            shape = Radius.md,
            colors = IconButtonDefaults.iconButtonColors(contentColor = tint, disabledContentColor = tint),
            modifier = Modifier.alpha(if (enabled) 1f else DISABLED_ALPHA)
        ) {
            PsIcon(icon, contentDescription)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons

enum class PsButtonVariant {
    /** Accent fill: the one main action. */
    Primary,

    /** Surface-1 with a line-strong border. */
    Secondary,

    /** No fill, for the quiet option next to a primary one. */
    Ghost,

    /** Danger fill: only for the final confirming step of a destructive action. */
    Danger,

    /** Secondary styling with danger text: starts a destructive flow that is confirmed later. */
    DangerQuiet
}

enum class PsButtonSize(val height: Dp, val horizontalPadding: Dp, val iconSize: Dp) {
    Small(32.dp, 12.dp, 16.dp),
    Medium(40.dp, 16.dp, 20.dp),
    Large(48.dp, 24.dp, 20.dp)
}

@Composable
fun PsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: PsButtonVariant = PsButtonVariant.Primary,
    size: PsButtonSize = PsButtonSize.Medium,
    @DrawableRes icon: Int? = null,
    enabled: Boolean = true
) {
    val c = PersonalStyle.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val container = when (variant) {
        PsButtonVariant.Primary -> if (pressed) c.accentHover else c.accent
        PsButtonVariant.Secondary, PsButtonVariant.DangerQuiet -> if (pressed) c.surface2 else c.surface1
        PsButtonVariant.Ghost -> if (pressed) c.surface2 else Color.Transparent
        PsButtonVariant.Danger -> c.danger
    }
    val content = when (variant) {
        PsButtonVariant.Primary -> c.onAccent
        PsButtonVariant.Secondary, PsButtonVariant.Ghost -> c.ink
        PsButtonVariant.Danger -> c.onDanger
        PsButtonVariant.DangerQuiet -> c.danger
    }
    val border = when (variant) {
        PsButtonVariant.Secondary, PsButtonVariant.DangerQuiet -> BorderStroke(1.dp, c.lineStrong)
        else -> null
    }
    val animatedContainer by animateColorAsState(
        container, tween(PersonalStyle.DURATION_PRESS, easing = PersonalStyle.Easing), label = "container"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = Radius.md,
        colors = ButtonDefaults.buttonColors(
            containerColor = animatedContainer,
            contentColor = content,
            disabledContainerColor = animatedContainer,
            disabledContentColor = content
        ),
        elevation = null,
        border = border,
        contentPadding = PaddingValues(horizontal = size.horizontalPadding),
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = size.height)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
    ) {
        if (icon != null) {
            PsIcon(icon, contentDescription = null, size = size.iconSize)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = PsType.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ---------------------------------------------------------------------------------------------
// Containers and labels

/** A flat surface-1 card with a 1px line border. [selected] fills it with accent-soft. */
@Composable
fun PsCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = PersonalStyle.colors
    val color = if (selected) c.accentSoft else c.surface1
    val border = BorderStroke(1.dp, if (selected) c.accent else c.line)
    if (onClick != null) {
        Surface(onClick = onClick, shape = Radius.lg, color = color, contentColor = c.ink, border = border, modifier = modifier) {
            Column(content = content)
        }
    } else {
        Surface(shape = Radius.lg, color = color, contentColor = c.ink, border = border, modifier = modifier) {
            Column(content = content)
        }
    }
}

/** A 1px line divider. */
@Composable
fun PsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(thickness = 1.dp, color = PersonalStyle.colors.line, modifier = modifier)
}

/** Mono uppercase label above a group: groups settings instead of a big heading. */
@Composable
fun PsOverline(text: String, modifier: Modifier = Modifier, color: Color = PersonalStyle.colors.inkMuted) {
    Text(text = text.uppercase(), style = PsType.caption, color = color, modifier = modifier)
}

enum class PsTone { Neutral, Accent, Info, Success, Warning, Danger }

private data class ToneColors(val fill: Color, val content: Color)

@Composable
private fun PsTone.colors(): ToneColors {
    val c = PersonalStyle.colors
    return when (this) {
        PsTone.Neutral -> ToneColors(c.surface2, c.inkMuted)
        PsTone.Accent -> ToneColors(c.accent, c.onAccent)
        PsTone.Info -> ToneColors(c.glacierSoft, c.glacier)
        PsTone.Success -> ToneColors(c.successSoft, c.success)
        PsTone.Warning -> ToneColors(c.warningSoft, c.warning)
        PsTone.Danger -> ToneColors(c.dangerSoft, c.danger)
    }
}

/** A one- or two-word status shown beside what it describes. Mono, uppercase, radius-sm. */
@Composable
fun PsBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: PsTone = PsTone.Neutral,
    @DrawableRes icon: Int? = null
) {
    val colors = tone.colors()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .background(colors.fill, Radius.sm)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        if (icon != null) PsIcon(icon, contentDescription = null, size = 16.dp, tint = colors.content)
        Text(text = text.uppercase(), style = PsType.caption, color = colors.content, maxLines = 1)
    }
}

/** An inline message with a status icon, title, text and optional actions. */
@Composable
fun PsAlert(
    title: String,
    text: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    tone: PsTone = PsTone.Info,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String? = null,
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    val c = PersonalStyle.colors
    val colors = tone.colors()
    Row(
        verticalAlignment = Alignment.Top,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.fill, Radius.md)
            .padding(start = 16.dp, top = 12.dp, bottom = 16.dp, end = 4.dp)
    ) {
        PsIcon(icon, contentDescription = null, tint = colors.content, modifier = Modifier.padding(top = 2.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(top = 2.dp, end = 8.dp)) {
            Text(title, style = PsType.label, color = c.ink)
            Spacer(Modifier.height(4.dp))
            Text(text, style = PsType.small, color = c.ink)
            if (actions != null) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
            }
        }
        if (onDismiss != null && dismissLabel != null) {
            PsIconButton(
                icon = R.drawable.ic_lucide_x,
                contentDescription = dismissLabel,
                onClick = onDismiss,
                tint = c.inkMuted,
                modifier = Modifier.offset(y = (-8).dp)
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Inputs

@Composable
fun psTextFieldColors(): TextFieldColors {
    val c = PersonalStyle.colors
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = c.ink,
        unfocusedTextColor = c.ink,
        focusedContainerColor = c.surface1,
        unfocusedContainerColor = c.surface1,
        errorContainerColor = c.surface1,
        cursorColor = c.ink,
        errorCursorColor = c.danger,
        focusedBorderColor = c.focusRing,
        unfocusedBorderColor = c.lineStrong,
        errorBorderColor = c.danger,
        focusedLeadingIconColor = c.ink,
        unfocusedLeadingIconColor = c.inkMuted,
        focusedTrailingIconColor = c.ink,
        unfocusedTrailingIconColor = c.inkMuted,
        focusedPlaceholderColor = c.inkMuted,
        unfocusedPlaceholderColor = c.inkMuted,
        focusedLabelColor = c.ink,
        unfocusedLabelColor = c.inkMuted
    )
}

/**
 * A labelled text input: the label sits 8dp above the field, a hint or an error below it.
 * Errors get a danger border and a message with an icon that says how to fix it.
 */
@Composable
fun PsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    hint: String? = null,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    @DrawableRes leadingIcon: Int? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val c = PersonalStyle.colors
    Column(modifier = modifier) {
        if (label != null) {
            Text(label, style = PsType.label, color = c.ink)
            Spacer(Modifier.height(8.dp))
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder?.let { { Text(it, style = PsType.body) } },
            leadingIcon = leadingIcon?.let { { PsIcon(it, contentDescription = null) } },
            trailingIcon = trailingIcon,
            isError = error != null,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            textStyle = PsType.body,
            shape = Radius.md,
            colors = psTextFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        when {
            error != null -> {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PsIcon(R.drawable.ic_lucide_circle_alert, contentDescription = null, size = 16.dp, tint = c.danger)
                    Spacer(Modifier.width(4.dp))
                    Text(error, style = PsType.small, color = c.danger)
                }
            }

            hint != null -> {
                Spacer(Modifier.height(8.dp))
                Text(hint, style = PsType.small, color = c.inkMuted)
            }
        }
    }
}

@Composable
fun psCheckboxColors(): CheckboxColors {
    val c = PersonalStyle.colors
    return CheckboxDefaults.colors(
        checkedColor = c.accent,
        uncheckedColor = c.lineStrong,
        checkmarkColor = c.onAccent
    )
}

/** A squared, hardware-like switch for settings that apply at once. */
@Composable
fun PsSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val c = PersonalStyle.colors
    val motion = tween<Dp>(PersonalStyle.DURATION_PRESS, easing = PersonalStyle.Easing)
    val thumbOffset by animateDpAsState(if (checked) 16.dp else 0.dp, motion, label = "thumb")
    val track by animateColorAsState(
        if (checked) c.accent else c.lineStrong,
        tween(PersonalStyle.DURATION_PRESS, easing = PersonalStyle.Easing),
        label = "track"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 24.dp)
                .background(track, Radius.sm)
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                    .size(20.dp)
                    .shadow(1.dp, RoundedSm1)
                    .background(c.surface1, RoundedSm1)
            )
        }
    }
}

// Nested corners shrink: the thumb sits inside the 2dp track.
private val RoundedSm1 = RoundedCornerShape(1.dp)

/** 2 to 5 mutually exclusive views or modes, switched in place. */
@Composable
fun PsSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PersonalStyle.colors
    Row(
        modifier = modifier
            .height(44.dp) // the whole track is the tap target
            .background(c.surface2, Radius.md)
            .padding(4.dp)
            .selectableGroup()
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (selected) Modifier
                            .shadow(1.dp, Radius.sm)
                            .background(c.surface1, Radius.sm)
                        else Modifier
                    )
                    .clip(Radius.sm)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = option,
                    style = PsType.label,
                    color = if (selected) c.ink else c.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** A filter or choice chip: line-strong border, accent-soft when selected. */
@Composable
fun PsChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null
) {
    val c = PersonalStyle.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = PsType.label, maxLines = 1) },
        leadingIcon = icon?.let { { PsIcon(it, contentDescription = null, size = 16.dp) } },
        shape = Radius.md,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = c.surface1,
            labelColor = c.ink,
            iconColor = c.inkMuted,
            selectedContainerColor = c.accentSoft,
            selectedLabelColor = c.ink,
            selectedLeadingIconColor = c.accentText
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = c.lineStrong,
            selectedBorderColor = c.accent,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp
        ),
        modifier = modifier
    )
}

/** A square tile holding an icon (task icons): surface-2, radius-md. */
@Composable
fun PsIconTile(
    @DrawableRes icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tileSize: Dp = 40.dp,
    iconSize: Dp = 20.dp
) {
    val c = PersonalStyle.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(tileSize)
            .background(c.surface2, Radius.md)
            .border(1.dp, c.line, Radius.md)
    ) {
        PsIcon(icon, contentDescription, size = iconSize, tint = c.ink)
    }
}
