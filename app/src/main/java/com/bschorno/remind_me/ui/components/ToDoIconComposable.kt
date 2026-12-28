package com.bschorno.remind_me.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bschorno.remind_me.R
import com.bschorno.remind_me.data.model.ToDoIcon

/** The Lucide icon drawn for each task icon. */
@DrawableRes
fun ToDoIcon.drawableRes(): Int = when (this) {
    ToDoIcon.CHECK -> R.drawable.ic_lucide_circle_check
    ToDoIcon.ALARM -> R.drawable.ic_lucide_alarm_clock
    ToDoIcon.WORK -> R.drawable.ic_lucide_briefcase
    ToDoIcon.SHOPPING -> R.drawable.ic_lucide_shopping_cart
    ToDoIcon.FITNESS -> R.drawable.ic_lucide_dumbbell
    ToDoIcon.HEALTH -> R.drawable.ic_lucide_heart_pulse
    ToDoIcon.BOOK -> R.drawable.ic_lucide_book_open
    ToDoIcon.HOME -> R.drawable.ic_lucide_house
    ToDoIcon.STAR -> R.drawable.ic_lucide_star
    ToDoIcon.CALL -> R.drawable.ic_lucide_phone
    ToDoIcon.EVENT -> R.drawable.ic_lucide_calendar_days
    ToDoIcon.OTHER -> R.drawable.ic_lucide_clipboard_list
}

@Composable
fun ToDoIconImage(
    icon: ToDoIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    PsIcon(icon = icon.drawableRes(), contentDescription = contentDescription, size = size, modifier = modifier)
}
