package com.bschorno.remind_me.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bschorno.remind_me.ui.toText
import com.bschorno.remind_me.ui.components.AddEditToDoDialog
import com.bschorno.remind_me.ui.viewmodel.ToDoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun MainAdaptiveContent(
    viewModel: ToDoViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val navigator = rememberListDetailPaneScaffoldNavigator<Long>()

    // Show user message in snackbar if set
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg.toText(context))
            viewModel.clearUserMessage()
        }
    }

    // Open a To-Do requested from outside the UI (e.g. tapping its notification)
    val pendingOpenToDoId by viewModel.pendingOpenToDoId.collectAsStateWithLifecycle()
    LaunchedEffect(pendingOpenToDoId) {
        pendingOpenToDoId?.let { id ->
            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
            viewModel.consumePendingOpenToDo()
        }
    }

    // Handle back button on single-pane phone layout
    BackHandler(enabled = navigator.canNavigateBack()) {
        coroutineScope.launch {
            navigator.navigateBack()
        }
    }

    // Is single pane active? (e.g. secondary pane is hidden when viewing list on phone)
    val isSinglePane = navigator.scaffoldValue[ThreePaneScaffoldRole.Primary] == PaneAdaptedValue.Hidden ||
            navigator.scaffoldValue[ThreePaneScaffoldRole.Secondary] == PaneAdaptedValue.Hidden

    // Selected item for detail pane
    val currentSelectedId = navigator.currentDestination?.contentKey ?: uiState.selectedToDoId
    val currentSelectedItem = uiState.toDos.find { it.id == currentSelectedId }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ListDetailPaneScaffold(
                directive = navigator.scaffoldDirective,
                value = navigator.scaffoldValue,
                listPane = {
                    AnimatedPane {
                        ToDoListPane(
                            uiState = uiState,
                            onSelectToDo = { id ->
                                viewModel.selectToDo(id)
                                coroutineScope.launch {
                                    navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                                }
                            },
                            onAddToDo = { viewModel.openAddToDo() },
                            onToggleComplete = { item -> viewModel.toggleComplete(item) },
                            onSearchQueryChange = { query -> viewModel.setSearchQuery(query) },
                            onCategoryChange = { category -> viewModel.setCategory(category) },
                            onFilterStatusChange = { status -> viewModel.setFilterStatus(status) },
                            onSortOrderChange = { sort -> viewModel.setSortOrder(sort) }
                        )
                    }
                },
                detailPane = {
                    AnimatedPane {
                        ToDoDetailPane(
                            item = currentSelectedItem,
                            onBack = {
                                if (navigator.canNavigateBack()) {
                                    coroutineScope.launch {
                                        navigator.navigateBack()
                                    }
                                }
                            },
                            onEdit = { item -> viewModel.openEditToDo(item) },
                            onDelete = { id ->
                                viewModel.deleteToDo(id)
                                if (navigator.canNavigateBack()) {
                                    coroutineScope.launch {
                                        navigator.navigateBack()
                                    }
                                }
                            },
                            onToggleComplete = { item -> viewModel.toggleComplete(item) },
                            isSinglePane = isSinglePane
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    // Add / Edit Dialog overlay
    if (uiState.isAddEditOpen) {
        AddEditToDoDialog(
            editingToDo = uiState.editingToDo,
            existingCategories = uiState.categories,
            onSave = { item -> viewModel.saveToDo(item) },
            onDismiss = { viewModel.closeAddEdit() }
        )
    }
}
