package com.bschorno.remind_me.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Personal Style radii. Small and precise; round shapes only for avatars and status dots. */
object Radius {
    /** Badges, checkboxes, switches, the selected segment. */
    val sm = RoundedCornerShape(2.dp)

    /** Buttons, inputs, alerts, menus, segmented-control track. */
    val md = RoundedCornerShape(4.dp)

    /** Cards and panels. */
    val lg = RoundedCornerShape(6.dp)

    /** Dialogs and sheets. */
    val xl = RoundedCornerShape(8.dp)
}

// Material reads these for its own components: text fields and menus (extraSmall), chips and
// snackbars (small), cards (medium), FABs and sheets (large), dialogs and pickers (extraLarge).
val Shapes = Shapes(
    extraSmall = Radius.md,
    small = Radius.md,
    medium = Radius.lg,
    large = Radius.xl,
    extraLarge = Radius.xl
)
