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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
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

private val SpinOrange = Color(0xFFFF8A00)
private val SpinRed = Color(0xFFE53935)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    restaurants: List<RestaurantWithMeals>,
    standaloneMeals: List<Meal>,
    onAddRestaurant: () -> Unit,
    onAddMeal: () -> Unit,
    onOpenRestaurant: (Long, TabCategory) -> Unit,
    onDeleteRestaurant: (RestaurantWithMeals) -> Unit,
    onDeleteMeal: (Meal) -> Unit
) {
    var selectedCategory by rememberSaveable { mutableStateOf(TabCategory.LUNCH) }
    var menuExpanded by remember { mutableStateOf(false) }
    val controller = rememberSpinController()
    val scope = rememberCoroutineScope()
    val mealFromRestaurant = stringResource(R.string.meal_from_restaurant)

    val filteredRestaurants = restaurants.filter { it.restaurant.hasCategory(selectedCategory) }
    val filteredStandaloneMeals =
        standaloneMeals.filter { it.isStandalone && it.hasCategory(selectedCategory) }
    val hasContent = filteredRestaurants.isNotEmpty() || filteredStandaloneMeals.isNotEmpty()

    fun formatFromRestaurant(meal: String, restaurant: String) =
        String.format(mealFromRestaurant, meal, restaurant)

    fun spinAll() {
        val items = SpinResult.from(
            restaurants = filteredRestaurants,
            category = selectedCategory,
            standaloneMeals = filteredStandaloneMeals,
            formatMealFromRestaurant = ::formatFromRestaurant
        )
        if (items.isNotEmpty()) controller.spin(items, scope)
    }

    fun spinRestaurant(restaurant: RestaurantWithMeals) {
        val items = SpinResult.from(
            meals = restaurant.mealsFor(selectedCategory),
            restaurantName = restaurant.restaurant.name,
            formatMealFromRestaurant = ::formatFromRestaurant
        )
        if (items.isNotEmpty()) controller.spin(items, scope)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(R.string.app_name)) },
                    actions = {
                        Box {
                            val addLabel = stringResource(R.string.add)
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Filled.Add, contentDescription = addLabel)
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.add_restaurant)) },
                                    onClick = { menuExpanded = false; onAddRestaurant() }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.add_standalone_meal)) },
                                    onClick = { menuExpanded = false; onAddMeal() }
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (hasContent) {
                    SpinAllBar(
                        category = selectedCategory,
                        enabled = !controller.isSpinning,
                        onSpin = ::spinAll
                    )
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                CategoryPicker(selectedCategory) { selectedCategory = it }

                if (!hasContent) {
                    EmptyState(
                        category = selectedCategory,
                        onAddRestaurant = onAddRestaurant,
                        onAddMeal = onAddMeal
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        if (filteredRestaurants.isNotEmpty()) {
                            item { SectionHeader(stringResource(R.string.restaurants_section)) }
                            items(filteredRestaurants, key = { "r${it.restaurant.id}" }) { r ->
                                RestaurantRow(
                                    restaurant = r,
                                    category = selectedCategory,
                                    onOpen = { onOpenRestaurant(r.restaurant.id, selectedCategory) },
                                    onSpin = { spinRestaurant(r) },
                                    onDelete = { onDeleteRestaurant(r) }
                                )
                            }
                        }
                        if (filteredStandaloneMeals.isNotEmpty()) {
                            item { SectionHeader(stringResource(R.string.meals_section)) }
                            items(filteredStandaloneMeals, key = { "m${it.id}" }) { meal ->
                                MealRow(name = meal.name, onDelete = { onDeleteMeal(meal) })
                            }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPicker(selected: TabCategory, onSelect: (TabCategory) -> Unit) {
    Surface(tonalElevation = 2.dp) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            TabCategory.entries.forEachIndexed { index, category ->
                SegmentedButton(
                    selected = category == selected,
                    onClick = { onSelect(category) },
                    shape = SegmentedButtonDefaults.itemShape(index, TabCategory.entries.size)
                ) {
                    Text(stringResource(category.labelRes))
                }
            }
        }
    }
}

@Composable
private fun RestaurantRow(
    restaurant: RestaurantWithMeals,
    category: TabCategory,
    onOpen: () -> Unit,
    onSpin: () -> Unit,
    onDelete: () -> Unit
) {
    val count = restaurant.mealsFor(category).size
    val countText = mealCountText(count)
    val openHint = stringResource(R.string.double_tap_to_open)
    val spinLabel = stringResource(R.string.spin)
    val deleteLabel = stringResource(R.string.delete)

    SwipeableRow(
        onDelete = onDelete,
        onSecondary = onSpin,
        secondaryLabel = spinLabel,
        deleteLabel = deleteLabel,
        onClick = onOpen,
        rowContentDescription = "${restaurant.restaurant.name}, $countText. $openHint"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = restaurant.restaurant.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = countText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MealRow(name: String, onDelete: () -> Unit) {
    val deleteLabel = stringResource(R.string.delete)
    SwipeableRow(
        onDelete = onDelete,
        onSecondary = null,
        secondaryLabel = null,
        deleteLabel = deleteLabel,
        onClick = null,
        rowContentDescription = name
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        )
    }
}

@Composable
private fun SpinAllBar(category: TabCategory, enabled: Boolean, onSpin: () -> Unit) {
    val label = stringResource(R.string.spin_all)
    val hint = stringResource(R.string.random_pick_hint, stringResource(category.labelRes))
    Surface(tonalElevation = 3.dp) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(SpinOrange, SpinRed)))
                    .then(
                        if (enabled) Modifier.clickable(onClick = onSpin) else Modifier
                    )
                    .semantics { contentDescription = "$label. $hint" }
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    category: TabCategory,
    onAddRestaurant: () -> Unit,
    onAddMeal: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.nothing_here_yet),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(
                R.string.add_restaurants_or_meals_for,
                stringResource(category.labelRes)
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
        )
        Box {
            OutlinedButton(onClick = { menuExpanded = true }) {
                Text(stringResource(R.string.add))
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.add_restaurant)) },
                    onClick = { menuExpanded = false; onAddRestaurant() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.add_standalone_meal)) },
                    onClick = { menuExpanded = false; onAddMeal() }
                )
            }
        }
    }
}

@Composable
private fun mealCountText(count: Int): String =
    if (count == 0) stringResource(R.string.no_meals)
    else pluralStringResource(R.plurals.meals_count, count, count)
