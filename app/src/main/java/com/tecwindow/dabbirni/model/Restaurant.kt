package com.tecwindow.dabbirni.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A restaurant the user can pick from. Mirrors the iOS `Restaurant` SwiftData model.
 * Its meals live in the [Meal] table and are joined via [RestaurantWithMeals].
 */
@Entity(tableName = "restaurants")
data class Restaurant(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val categoryRawValues: List<String> = emptyList()
) {
    val categories: List<TabCategory>
        get() = categoryRawValues.mapNotNull { TabCategory.fromRaw(it) }

    fun hasCategory(category: TabCategory): Boolean =
        categoryRawValues.contains(category.raw)
}
