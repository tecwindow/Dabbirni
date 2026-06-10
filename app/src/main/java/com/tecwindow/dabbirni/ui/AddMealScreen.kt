package com.tecwindow.dabbirni.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tecwindow.dabbirni.R
import com.tecwindow.dabbirni.model.TabCategory
import com.tecwindow.dabbirni.ui.components.CategoryToggleRow

/**
 * Add a meal. When [restaurantName] is non-null the meal is attached to that
 * restaurant and its categories are preselected; otherwise it is standalone.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealScreen(
    restaurantName: String?,
    restaurantCategories: Set<TabCategory>,
    onCancel: () -> Unit,
    onSave: (name: String, categories: Set<TabCategory>) -> Unit
) {
    val isStandalone = restaurantName == null
    var name by rememberSaveable { mutableStateOf("") }
    val selected = remember { mutableStateOf(if (isStandalone) emptySet() else restaurantCategories) }
    val nameFieldLabel = stringResource(R.string.meal_name)

    val canSave = name.trim().isNotEmpty() && selected.value.isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isStandalone) stringResource(R.string.add_standalone_meal)
                        else stringResource(R.string.add_meal)
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
                },
                actions = {
                    TextButton(
                        onClick = { onSave(name.trim(), selected.value) },
                        enabled = canSave
                    ) {
                        Text(stringResource(R.string.save), fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SectionHeader(stringResource(R.string.meal_name_section))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text(stringResource(R.string.meal_name_placeholder)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .semantics { contentDescription = nameFieldLabel }
            )

            if (restaurantName != null) {
                SectionHeader(stringResource(R.string.restaurant_section))
                Text(
                    text = restaurantName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            SectionHeader(stringResource(R.string.show_in))
            TabCategory.entries.forEach { category ->
                CategoryToggleRow(
                    category = category,
                    selected = selected.value.contains(category),
                    onToggle = { isOn ->
                        selected.value = if (isOn) selected.value + category
                        else selected.value - category
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
