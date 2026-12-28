package com.bschorno.remind_me.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bschorno.remind_me.R
import com.bschorno.remind_me.data.model.Priority
import com.bschorno.remind_me.data.model.RecurrenceInterval
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.ui.formatDateTime
import com.bschorno.remind_me.ui.recurrenceLabel
import com.bschorno.remind_me.ui.theme.PersonalStyle
import com.bschorno.remind_me.ui.theme.PsType

/** Priority as a status: high is danger, medium warning, low stays neutral. */
fun Priority.tone(): PsTone = when (this) {
    Priority.HIGH -> PsTone.Danger
    Priority.MEDIUM -> PsTone.Warning
    Priority.LOW -> PsTone.Neutral
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToDoItemCard(
    item: ToDoItem,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PersonalStyle.colors
    val now = System.currentTimeMillis()
    val isOverdue = !item.isCompleted && item.dueDateMillis != null && item.dueDateMillis < now
    val doneDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None

    PsCard(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, top = 4.dp, end = 16.dp, bottom = 16.dp)
        ) {
            // The checkbox keeps its 48dp tap target; the padding above lines its box up
            // with the 16dp content inset.
            Checkbox(
                checked = item.isCompleted,
                onCheckedChange = { onToggleComplete() },
                colors = psCheckboxColors()
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = item.title,
                        style = PsType.body.copy(fontWeight = PsType.label.fontWeight),
                        color = if (item.isCompleted) c.inkMuted else c.ink,
                        textDecoration = doneDecoration,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(12.dp))
                    PsIconTile(
                        icon = item.icon.drawableRes(),
                        contentDescription = stringResource(item.icon.labelRes),
                        tileSize = 32.dp,
                        iconSize = 16.dp
                    )
                }

                if (item.description.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        style = PsType.small,
                        color = c.inkMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textDecoration = doneDecoration
                    )
                }

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (item.dueDateMillis != null) {
                        val date = formatDateTime(R.string.date_time_pattern_short, item.dueDateMillis)
                        if (isOverdue) {
                            PsBadge(
                                text = stringResource(R.string.card_overdue, date),
                                tone = PsTone.Danger,
                                icon = R.drawable.ic_lucide_circle_alert
                            )
                        } else {
                            PsBadge(text = date, icon = R.drawable.ic_lucide_calendar)
                        }
                    }

                    if (item.recurrenceInterval != RecurrenceInterval.NONE) {
                        PsBadge(
                            text = recurrenceLabel(item.recurrenceInterval, item.recurrenceEvery),
                            tone = PsTone.Info,
                            icon = R.drawable.ic_lucide_repeat
                        )
                    }

                    PsBadge(
                        text = stringResource(R.string.priority_label, stringResource(item.priority.labelRes)),
                        tone = item.priority.tone()
                    )

                    PsBadge(text = item.category)
                }
            }
        }
    }
}
