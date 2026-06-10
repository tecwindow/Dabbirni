package com.tecwindow.dabbirni.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tecwindow.dabbirni.DabbirniViewModel
import com.tecwindow.dabbirni.model.TabCategory

private object Routes {
    const val HOME = "home"
    const val ADD_RESTAURANT = "addRestaurant"
    const val ADD_MEAL = "addMeal?restaurantId={restaurantId}"
    const val RESTAURANT_DETAIL = "restaurant/{restaurantId}/{category}"

    fun addMeal(restaurantId: Long?) =
        if (restaurantId == null) "addMeal?restaurantId=-1" else "addMeal?restaurantId=$restaurantId"

    fun restaurantDetail(id: Long, category: TabCategory) = "restaurant/$id/${category.raw}"
}

@Composable
fun DabbirniApp(viewModel: DabbirniViewModel = viewModel()) {
    val navController = rememberNavController()
    val restaurants by viewModel.restaurants.collectAsStateWithLifecycle()
    val standaloneMeals by viewModel.standaloneMeals.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                restaurants = restaurants,
                standaloneMeals = standaloneMeals,
                onAddRestaurant = { navController.navigate(Routes.ADD_RESTAURANT) },
                onAddMeal = { navController.navigate(Routes.addMeal(null)) },
                onOpenRestaurant = { id, category ->
                    navController.navigate(Routes.restaurantDetail(id, category))
                },
                onDeleteRestaurant = { viewModel.deleteRestaurant(it.restaurant) },
                onDeleteMeal = { viewModel.deleteMeal(it) }
            )
        }

        composable(Routes.ADD_RESTAURANT) {
            AddRestaurantScreen(
                onCancel = { navController.popBackStack() },
                onSave = { name, categories ->
                    viewModel.addRestaurant(name, categories)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.ADD_MEAL,
            arguments = listOf(
                navArgument("restaurantId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { entry ->
            val rawId = entry.arguments?.getLong("restaurantId") ?: -1L
            val restaurantId = rawId.takeIf { it >= 0 }
            val parent = restaurants.firstOrNull { it.restaurant.id == restaurantId }
            AddMealScreen(
                restaurantName = parent?.restaurant?.name,
                restaurantCategories = parent?.restaurant?.categories?.toSet() ?: emptySet(),
                onCancel = { navController.popBackStack() },
                onSave = { name, categories ->
                    viewModel.addMeal(name, categories, restaurantId)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Routes.RESTAURANT_DETAIL,
            arguments = listOf(
                navArgument("restaurantId") { type = NavType.LongType },
                navArgument("category") { type = NavType.StringType }
            )
        ) { entry ->
            val id = entry.arguments?.getLong("restaurantId") ?: return@composable
            val category = TabCategory.fromRaw(entry.arguments?.getString("category").orEmpty())
                ?: TabCategory.LUNCH
            val restaurant by viewModel.restaurant(id)
                .collectAsStateWithLifecycle(initialValue = null)

            restaurant?.let { r ->
                RestaurantDetailScreen(
                    restaurant = r,
                    category = category,
                    onBack = { navController.popBackStack() },
                    onAddMeal = { navController.navigate(Routes.addMeal(id)) },
                    onDeleteMeal = { viewModel.deleteMeal(it) }
                )
            }
        }
    }
}
