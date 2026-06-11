package com.tecwindow.dabbirni.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * A list row with swipe gestures and matching TalkBack actions:
 *  - swipe end→start deletes (also exposed as the "Delete" accessibility action),
 *  - swipe start→end runs an optional [onSecondary] action (e.g. "Spin"); it does
 *    not remove the row.
 *
 * The screen-reader path uses [customActions] so TalkBack users get the same
 * options the iOS version exposes through VoiceOver swipe actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableRow(
    onDelete: () -> Unit,
    deleteLabel: String,
    onSecondary: (() -> Unit)?,
    secondaryLabel: String?,
    onClick: (() -> Unit)?,
    rowContentDescription: String,
    content: @Composable () -> Unit
) {

    @Suppress("DEPRECATION")
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> { onDelete(); true }
                SwipeToDismissBoxValue.StartToEnd -> { onSecondary?.invoke(); false }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    val rowActions = buildList {
        if (onSecondary != null && secondaryLabel != null) {
            add(CustomAccessibilityAction(secondaryLabel) { onSecondary(); true })
        }
        add(CustomAccessibilityAction(deleteLabel) { onDelete(); true })
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = onSecondary != null,
        enableDismissFromEndToStart = true,
        backgroundContent = {
            SwipeBackground(
                direction = dismissState.dismissDirection,
                deleteLabel = deleteLabel,
                secondaryLabel = secondaryLabel
            )
        }
    ) {
        val rowModifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .semantics(mergeDescendants = true) {
                contentDescription = rowContentDescription
                customActions = rowActions
            }
            .let { if (onClick != null) it.clickable { onClick() } else it }

        Box(rowModifier) { content() }
    }
    HorizontalDivider()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeBackground(
    direction: SwipeToDismissBoxValue,
    deleteLabel: String,
    secondaryLabel: String?
) {
    val (color, label, alignment) = when (direction) {
        SwipeToDismissBoxValue.EndToStart ->
            Triple(Color(0xFFE53935), deleteLabel, Alignment.CenterEnd)
        SwipeToDismissBoxValue.StartToEnd ->
            Triple(Color(0xFFFB8C00), secondaryLabel ?: "", Alignment.CenterStart)
        SwipeToDismissBoxValue.Settled ->
            Triple(Color.Transparent, "", Alignment.Center)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color)
            .padding(horizontal = 24.dp),
        contentAlignment = alignment
    ) {
        if (label.isNotEmpty()) {
            Text(label, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}
