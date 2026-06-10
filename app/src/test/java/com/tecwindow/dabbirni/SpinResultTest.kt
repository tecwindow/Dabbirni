package com.tecwindow.dabbirni

import com.tecwindow.dabbirni.model.Meal
import com.tecwindow.dabbirni.model.Restaurant
import com.tecwindow.dabbirni.model.RestaurantWithMeals
import com.tecwindow.dabbirni.model.TabCategory
import com.tecwindow.dabbirni.spin.SpinResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpinResultTest {

    private fun format(meal: String, restaurant: String) = "$meal from $restaurant"

    private fun restaurant(id: Long, name: String, categories: List<TabCategory>, meals: List<Meal>) =
        RestaurantWithMeals(
            restaurant = Restaurant(id, name, categories.map { it.raw }),
            meals = meals
        )

    private fun meal(name: String, categories: List<TabCategory>, restaurantId: Long?) =
        Meal(name = name, categoryRawValues = categories.map { it.raw }, restaurantId = restaurantId)

    @Test
    fun restaurantWithMealsInCategory_expandsToMeals() {
        val r = restaurant(
            id = 1, name = "Burger Place", categories = listOf(TabCategory.LUNCH),
            meals = listOf(
                meal("Cheeseburger", listOf(TabCategory.LUNCH), 1),
                meal("Pancakes", listOf(TabCategory.BREAKFAST), 1)
            )
        )

        val results = SpinResult.from(
            restaurants = listOf(r),
            category = TabCategory.LUNCH,
            standaloneMeals = emptyList(),
            formatMealFromRestaurant = ::format
        )

        assertEquals(listOf("Cheeseburger from Burger Place"), results.map { it.displayName })
    }

    @Test
    fun restaurantWithoutMealsInCategory_fallsBackToRestaurantName() {
        val r = restaurant(
            id = 2, name = "Empty Diner", categories = listOf(TabCategory.DINNER),
            meals = emptyList()
        )

        val results = SpinResult.from(
            restaurants = listOf(r),
            category = TabCategory.DINNER,
            standaloneMeals = emptyList(),
            formatMealFromRestaurant = ::format
        )

        assertEquals(listOf("Empty Diner"), results.map { it.displayName })
    }

    @Test
    fun standaloneMeals_areAppendedByName() {
        val standalone = listOf(meal("Shawarma", listOf(TabCategory.DINNER), null))

        val results = SpinResult.from(
            restaurants = emptyList(),
            category = TabCategory.DINNER,
            standaloneMeals = standalone,
            formatMealFromRestaurant = ::format
        )

        assertEquals(listOf("Shawarma"), results.map { it.displayName })
    }

    @Test
    fun perRestaurantSpin_formatsMealFromRestaurant() {
        val meals = listOf(meal("Latte", listOf(TabCategory.BREAKFAST), 3))

        val results = SpinResult.from(
            meals = meals,
            restaurantName = "Cafe",
            formatMealFromRestaurant = ::format
        )

        assertEquals(listOf("Latte from Cafe"), results.map { it.displayName })
    }

    @Test
    fun spinResultIds_areUnique() {
        val results = SpinResult.from(
            meals = listOf(
                meal("A", listOf(TabCategory.LUNCH), 1),
                meal("A", listOf(TabCategory.LUNCH), 1)
            ),
            restaurantName = null,
            formatMealFromRestaurant = ::format
        )
        assertTrue(results[0].id != results[1].id)
    }
}
