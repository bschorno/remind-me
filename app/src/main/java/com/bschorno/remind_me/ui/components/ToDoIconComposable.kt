package com.bschorno.remind_me.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Task
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.bschorno.remind_me.data.model.ToDoIcon

fun ToDoIcon.toImageVector(): ImageVector {
    return when (this) {
        ToDoIcon.CHECK -> Icons.Rounded.CheckCircle
        ToDoIcon.ALARM -> Icons.Rounded.Alarm
        ToDoIcon.WORK -> Icons.Rounded.Work
        ToDoIcon.SHOPPING -> Icons.Rounded.ShoppingCart
        ToDoIcon.FITNESS -> Icons.Rounded.FitnessCenter
        ToDoIcon.HEALTH -> Icons.Rounded.MedicalServices
        ToDoIcon.BOOK -> Icons.Rounded.Book
        ToDoIcon.HOME -> Icons.Rounded.Home
        ToDoIcon.STAR -> Icons.Rounded.Star
        ToDoIcon.CALL -> Icons.Rounded.Phone
        ToDoIcon.EVENT -> Icons.Rounded.Event
        ToDoIcon.OTHER -> Icons.Rounded.Task
    }
}

@Composable
fun ToDoIconImage(
    icon: ToDoIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    Icon(
        imageVector = icon.toImageVector(),
        contentDescription = contentDescription,
        modifier = modifier
    )
}
