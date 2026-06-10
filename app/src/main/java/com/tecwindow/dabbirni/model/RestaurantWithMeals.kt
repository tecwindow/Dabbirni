package com.tecwindow.dabbirni.model

import androidx.room.Embedded
import androidx.room.Relation

/**
 * A restaurant joined with all of its meals. Equivalent to reading
 * `restaurant.meals` on the iOS SwiftData relationship.
 */
data class RestaurantWithMeals(
    @Embedded val restaurant: Restaurant,
    @Relation(parentColumn = "id", entityColumn = "restaurantId")
    val meals: List<Meal>
) {
    /** Meals belonging to this restaurant that show in the given [category]. */
    fun mealsFor(category: TabCategory): List<Meal> =
        meals.filter { it.hasCategory(category) }
}
