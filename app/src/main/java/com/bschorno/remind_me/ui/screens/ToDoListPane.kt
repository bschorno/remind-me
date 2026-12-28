package com.bschorno.remind_me.ui.screens

import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bschorno.remind_me.R
import com.bschorno.remind_me.data.model.ToDoItem
import com.bschorno.remind_me.ui.components.ExactAlarmPermissionBanner
import com.bschorno.remind_me.ui.components.NotificationPermissionBanner
import com.bschorno.remind_me.ui.components.PsButton
import com.bschorno.remind_me.ui.components.PsButtonSize
import com.bschorno.remind_me.ui.components.PsButtonVariant
import com.bschorno.remind_me.ui.components.PsChip
import com.bschorno.remind_me.ui.components.PsIcon
import com.bschorno.remind_me.ui.components.PsIconButton
import com.bschorno.remind_me.ui.components.PsOverline
import com.bschorno.remind_me.ui.components.PsSegmentedControl
import com.bschorno.remind_me.ui.components.PsTextField
import com.bschorno.remind_me.ui.components.ToDoItemCard
import com.bschorno.remind_me.ui.theme.PersonalStyle
import com.bschorno.remind_me.ui.theme.PsType
import com.bschorno.remind_me.ui.theme.Radius
import com.bschorno.remind_me.ui.viewmodel.ToDoFilterStatus
import com.bschorno.remind_me.ui.viewmodel.ToDoSortOrder
import com.bschorno.remind_me.ui.viewmodel.ToDoUiState

@Composable
fun ToDoListPane(
    uiState: ToDoUiState,
    onSelectToDo: (Long) -> Unit,
    onAddToDo: () -> Unit,
    onToggleComplete: (ToDoItem) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onFilterStatusChange: (ToDoFilterStatus) -> Unit,
    onSortOrderChange: (ToDoSortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PersonalStyle.colors
    var showSortMenu by remember { mutableStateOf(false) }

    val hasTasks = uiState.toDos.isNotEmpty()

    Scaffold(
        containerColor = c.surface0,
        floatingActionButton = {
            // Hidden on an empty list: the empty state offers the same action.
            if (hasTasks) {
                ExtendedFloatingActionButton(
                    onClick = onAddToDo,
                    icon = { PsIcon(R.drawable.ic_lucide_plus, contentDescription = null) },
                    text = { Text(stringResource(R.string.list_create_task), style = PsType.label) },
                    shape = Radius.md,
                    containerColor = c.accent,
                    contentColor = c.onAccent,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 3.dp, pressedElevation = 3.dp,
                        focusedElevation = 3.dp, hoveredElevation = 3.dp
                    )
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header: a mono overline with the count above the page title.
            // Focusable so that it, not the search field, takes the initial focus when the
            // window starts outside touch mode (hardware keyboard): focusing the field would
            // open the IME on launch. Tab and the D-pad move on to the field as usual.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusable()
                    .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 16.dp)
            ) {
                val pending = uiState.toDos.count { !it.isCompleted }
                PsOverline(pluralStringResource(R.plurals.list_pending_count, pending, pending))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.list_title),
                    style = PsType.title1,
                    color = c.ink
                )
            }

            NotificationPermissionBanner()
            ExactAlarmPermissionBanner()

            PsTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = stringResource(R.string.list_search_placeholder),
                leadingIcon = R.drawable.ic_lucide_search,
                trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                    {
                        PsIconButton(
                            icon = R.drawable.ic_lucide_x,
                            contentDescription = stringResource(R.string.list_clear_search),
                            onClick = { onSearchQueryChange("") },
                            tint = c.inkMuted
                        )
                    }
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(12.dp))

            PsSegmentedControl(
                options = ToDoFilterStatus.entries.map { stringResource(it.labelRes) },
                selectedIndex = uiState.filterStatus.ordinal,
                onSelect = { onFilterStatusChange(ToDoFilterStatus.entries[it]) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(8.dp))

            // Category chips and the sort menu
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState())
                ) {
                    PsChip(
                        label = stringResource(R.string.list_all_categories),
                        selected = uiState.selectedCategory == null,
                        onClick = { onCategoryChange(null) }
                    )
                    uiState.categories.forEach { category ->
                        PsChip(
                            label = category,
                            selected = uiState.selectedCategory.equals(category, ignoreCase = true),
                            onClick = { onCategoryChange(category) }
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Box {
                    PsButton(
                        text = stringResource(uiState.sortOrder.labelRes),
                        onClick = { showSortMenu = true },
                        variant = PsButtonVariant.Ghost,
                        size = PsButtonSize.Small,
                        icon = R.drawable.ic_lucide_arrow_down_up
                    )
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        containerColor = c.surface1
                    ) {
                        PsOverline(
                            stringResource(R.string.list_sort_options),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        ToDoSortOrder.entries.forEach { order ->
                            val selected = order == uiState.sortOrder
                            DropdownMenuItem(
                                text = { Text(stringResource(order.labelRes), style = PsType.label, color = c.ink) },
                                trailingIcon = if (selected) {
                                    { PsIcon(R.drawable.ic_lucide_check, contentDescription = null, tint = c.accentText) }
                                } else null,
                                onClick = {
                                    onSortOrderChange(order)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (uiState.filteredToDos.isEmpty()) {
                EmptyState(
                    hasTasks = hasTasks,
                    onAddToDo = onAddToDo,
                    onClearFilters = {
                        onSearchQueryChange("")
                        onCategoryChange(null)
                        onFilterStatusChange(ToDoFilterStatus.ALL)
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items = uiState.filteredToDos, key = { it.id }) { item ->
                        ToDoItemCard(
                            item = item,
                            isSelected = item.id == uiState.selectedToDoId,
                            onClick = { onSelectToDo(item.id) },
                            onToggleComplete = { onToggleComplete(item) }
                        )
                    }
                }
            }
        }
    }
}

/** Says what goes here and offers the action. */
@Composable
private fun EmptyState(
    hasTasks: Boolean,
    onAddToDo: () -> Unit,
    onClearFilters: () -> Unit
) {
    val c = PersonalStyle.colors
    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 64.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 480.dp)
        ) {
            PsIcon(
                icon = if (hasTasks) R.drawable.ic_lucide_search else R.drawable.ic_lucide_list_checks,
                contentDescription = null,
                size = 24.dp,
                tint = c.inkMuted
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(if (hasTasks) R.string.list_no_match_title else R.string.list_empty_title),
                style = PsType.title2,
                color = c.ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(if (hasTasks) R.string.list_no_match_body else R.string.list_empty_body),
                style = PsType.body,
                color = c.inkMuted,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            if (hasTasks) {
                PsButton(
                    text = stringResource(R.string.list_clear_filters),
                    onClick = onClearFilters,
                    variant = PsButtonVariant.Secondary
                )
            } else {
                PsButton(
                    text = stringResource(R.string.list_create_task),
                    onClick = onAddToDo,
                    size = PsButtonSize.Large,
                    icon = R.drawable.ic_lucide_plus
                )
            }
        }
    }
}
