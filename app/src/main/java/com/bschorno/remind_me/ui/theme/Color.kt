package com.bschorno.remind_me.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The Personal Style color tokens (design system "Personal Style", tokens.json). The hex values
 * are the source of truth; copy changes from there instead of editing them here. Every screen
 * reads these through [PersonalStyle.colors] or the Material scheme built from them in Theme.kt,
 * so dark mode is a token swap. Never hard-code a hex value in a screen.
 */
@Immutable
data class PersonalStyleColors(
    /** Page and app background. */
    val surface0: Color,
    /** Cards, inputs, menus, sheets, the selected segment. */
    val surface1: Color,
    /** Hover fills, segmented-control track, icon tiles. */
    val surface2: Color,
    /** Hairline dividers and card borders; never the only edge of a control. */
    val line: Color,
    /** Control borders and the off-state switch track (3:1 on every surface). */
    val lineStrong: Color,
    val ink: Color,
    val inkMuted: Color,
    /** Alpenglow copper: the one action color. A fill, never text. */
    val accent: Color,
    val accentHover: Color,
    /** Selected rows and other quiet accent fills. */
    val accentSoft: Color,
    /** Text and icons on [accent]: gneiss, never white. */
    val onAccent: Color,
    /** Copper as text. */
    val accentText: Color,
    /** Glacier slate: links, info, focus. Never a primary action. */
    val glacier: Color,
    val glacierSoft: Color,
    val focusRing: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val onDanger: Color,
    /** Scrim behind dialogs and sheets. */
    val overlay: Color,
)

val PersonalStyleLight = PersonalStyleColors(
    surface0 = Color(0xFFF1ECE6),
    surface1 = Color(0xFFFBF8F4),
    surface2 = Color(0xFFE6DFD6),
    line = Color(0xFFD9D0C5),
    lineStrong = Color(0xFF7F756A),
    ink = Color(0xFF1D1B17),
    inkMuted = Color(0xFF5E564C),
    accent = Color(0xFFC47D3E),
    accentHover = Color(0xFFD18F55),
    accentSoft = Color(0xFFF6E3CD),
    onAccent = Color(0xFF1D1B17),
    accentText = Color(0xFF8C4F1E),
    glacier = Color(0xFF4A6180),
    glacierSoft = Color(0xFFE1E7EE),
    focusRing = Color(0xFF4A6180),
    success = Color(0xFF47612A),
    successSoft = Color(0xFFE5EBD8),
    warning = Color(0xFF7A5A00),
    warningSoft = Color(0xFFF5EBC8),
    danger = Color(0xFFB0263B),
    dangerSoft = Color(0xFFF9E1E3),
    onDanger = Color(0xFFFFFFFF),
    overlay = Color(0x731D1B17), // rgba(29, 27, 23, 0.45)
)

val PersonalStyleDark = PersonalStyleColors(
    surface0 = Color(0xFF12110F),
    surface1 = Color(0xFF1B1A17),
    surface2 = Color(0xFF26241F),
    line = Color(0xFF36322C),
    lineStrong = Color(0xFF81786D),
    ink = Color(0xFFF1EBE3),
    inkMuted = Color(0xFFACA397),
    accent = Color(0xFFDD9A5E),
    accentHover = Color(0xFFE8AD77),
    accentSoft = Color(0xFF3A2817),
    onAccent = Color(0xFF1A1008),
    accentText = Color(0xFFEAA96D),
    glacier = Color(0xFFA3B8CF),
    glacierSoft = Color(0xFF1E2833),
    focusRing = Color(0xFFA3B8CF),
    success = Color(0xFFA7C47E),
    successSoft = Color(0xFF212A16),
    warning = Color(0xFFE9C560),
    warningSoft = Color(0xFF33290C),
    danger = Color(0xFFFF7D8C),
    dangerSoft = Color(0xFF3C141B),
    onDanger = Color(0xFF2A050B),
    overlay = Color(0x9E000000), // rgba(0, 0, 0, 0.62)
)
