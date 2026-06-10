package com.tecwindow.dabbirni.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A meal. When [restaurantId] is null the meal is "standalone" (mirrors the iOS
 * `Meal.isStandalone`); otherwise it belongs to a [Restaurant] and is removed with
 * it via the cascade foreign key.
 */
@Entity(
    tableName = "meals",
    foreignKeys = [
        ForeignKey(
            entity = Restaurant::class,
            parentColumns = ["id"],
            childColumns = ["restaurantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("restaurantId")]
)
data class Meal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val categoryRawValues: List<String> = emptyList(),
    val restaurantId: Long? = null
) {
    val isStandalone: Boolean get() = restaurantId == null

    val categories: List<TabCategory>
        get() = categoryRawValues.mapNotNull { TabCategory.fromRaw(it) }

    fun hasCategory(category: TabCategory): Boolean =
        categoryRawValues.contains(category.raw)
}
