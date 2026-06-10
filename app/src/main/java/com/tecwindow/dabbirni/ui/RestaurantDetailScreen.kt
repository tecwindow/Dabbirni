package com.tecwindow.dabbirni.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tecwindow.dabbirni.R
import com.tecwindow.dabbirni.model.Meal
import com.tecwindow.dabbirni.model.RestaurantWithMeals
import com.tecwindow.dabbirni.model.TabCategory
import com.tecwindow.dabbirni.spin.SpinResult
import com.tecwindow.dabbirni.ui.components.SwipeableRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailScreen(
    restaurant: RestaurantWithMeals,
    category: TabCategory,
    onBack: () -> Unit,
    onAddMeal: () -> Unit,
    onDeleteMeal: (Meal) -> Unit
) {
    val controller = rememberSpinController()
    val scope = rememberCoroutineScope()
    val mealFromRestaurant = stringResource(R.string.meal_from_restaurant)

    val meals = restaurant.mealsFor(category).sortedBy { it.name.lowercase() }

    fun spin() {
        val items = SpinResult.from(
            meals = meals,
            restaurantName = restaurant.restaurant.name,
            formatMealFromRestaurant = { m, r -> String.format(mealFromRestaurant, m, r) }
        )
        if (items.isNotEmpty()) controller.spin(items, scope)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                val addMealLabel = stringResource(R.string.add_meal)
                TopAppBar(
                    title = { Text(restaurant.restaurant.name) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cancel)
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onAddMeal) {
                            Icon(Icons.Filled.Add, contentDescription = addMealLabel)
                        }
                    }
                )
            },
            bottomBar = {
                if (meals.isNotEmpty()) {
                    SpinBar(
                        restaurantName = restaurant.restaurant.name,
                        enabled = !controller.isSpinning,
                        onSpin = ::spin
                    )
                }
            }
        ) { padding ->
            if (meals.isEmpty()) {
                EmptyMeals(
                    restaurantName = restaurant.restaurant.name,
                    category = category,
                    onAddMeal = onAddMeal,
                    modifier = Modifier.padding(padding)
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                    items(meals, key = { it.id }) { meal ->
                        val deleteLabel = stringResource(R.string.delete)
                        SwipeableRow(
                            onDelete = { onDeleteMeal(meal) },
                            deleteLabel = deleteLabel,
                            onSecondary = null,
                            secondaryLabel = null,
                            onClick = null,
                            rowContentDescription = meal.name
                        ) {
                            Text(
                                text = meal.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (controller.showOverlay) {
            SpinOverlay(controller)
        }
    }
}

@Composable
private fun SpinBar(restaurantName: String, enabled: Boolean, onSpin: () -> Unit) {
    val label = stringResource(R.string.spin)
    val a11yLabel = stringResource(R.string.spin_from, restaurantName)
    Surface(tonalElevation = 3.dp) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
                    .then(if (enabled) Modifier.clickable(onClick = onSpin) else Modifier)
                    .semantics { contentDescription = a11yLabel }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }
    }
}

@Composable
private fun EmptyMeals(
    restaurantName: String,
    category: TabCategory,
    onAddMeal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.no_meals_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(
                R.string.add_meals_for_in,
                restaurantName,
                stringResource(category.labelRes)
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
        )
        OutlinedButton(onClick = onAddMeal) {
            Text(stringResource(R.string.add_meal))
        }
    }
}
