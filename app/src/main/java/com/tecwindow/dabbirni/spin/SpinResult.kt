package com.tecwindow.dabbirni.spin

import com.tecwindow.dabbirni.model.Meal
import com.tecwindow.dabbirni.model.RestaurantWithMeals
import com.tecwindow.dabbirni.model.TabCategory
import java.util.UUID

/**
 * One spinnable option. [displayName] is precomputed and already localized
 * (e.g. "Chicken Burger from McDonald's"), mirroring the iOS `SpinResult.displayName`.
 *
 * @param formatMealFromRestaurant builds the "<meal> from <restaurant>" string from a
 *        localized format resource, supplied by the caller that has a Context.
 */
data class SpinResult(
    val displayName: String,
    val id: String = UUID.randomUUID().toString()
) {
    companion object {
        /** Spin items for a flat list of meals (used by per-restaurant spins). */
        fun from(
            meals: List<Meal>,
            restaurantName: String?,
            formatMealFromRestaurant: (meal: String, restaurant: String) -> String
        ): List<SpinResult> = meals.map { meal ->
            SpinResult(
                displayName = if (restaurantName != null) {
                    formatMealFromRestaurant(meal.name, restaurantName)
                } else {
                    meal.name
                }
            )
        }

        /**
         * Spin items for a category: each restaurant contributes its meals in that
         * category, or — if it has none — the restaurant name itself; standalone meals
         * are appended. Matches `SpinResult.from(restaurants:category:standaloneMeals:)`.
         */
        fun from(
            restaurants: List<RestaurantWithMeals>,
            category: TabCategory,
            standaloneMeals: List<Meal>,
            formatMealFromRestaurant: (meal: String, restaurant: String) -> String
        ): List<SpinResult> {
            val results = mutableListOf<SpinResult>()
            for (restaurant in restaurants) {
                val meals = restaurant.mealsFor(category)
                if (meals.isEmpty()) {
                    // Restaurant has no meals in this category — spin the restaurant itself.
                    results.add(SpinResult(displayName = restaurant.restaurant.name))
                } else {
                    results.addAll(
                        meals.map { meal ->
                            SpinResult(formatMealFromRestaurant(meal.name, restaurant.restaurant.name))
                        }
                    )
                }
            }
            results.addAll(standaloneMeals.map { SpinResult(displayName = it.name) })
            return results
        }
    }
}
