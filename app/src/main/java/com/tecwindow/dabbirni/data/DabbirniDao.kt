package com.tecwindow.dabbirni.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.tecwindow.dabbirni.model.Meal
import com.tecwindow.dabbirni.model.Restaurant
import com.tecwindow.dabbirni.model.RestaurantWithMeals
import kotlinx.coroutines.flow.Flow

@Dao
interface DabbirniDao {

    @Transaction
    @Query("SELECT * FROM restaurants ORDER BY name COLLATE NOCASE")
    fun observeRestaurantsWithMeals(): Flow<List<RestaurantWithMeals>>

    @Query("SELECT * FROM meals WHERE restaurantId IS NULL ORDER BY name COLLATE NOCASE")
    fun observeStandaloneMeals(): Flow<List<Meal>>

    @Transaction
    @Query("SELECT * FROM restaurants WHERE id = :id")
    fun observeRestaurant(id: Long): Flow<RestaurantWithMeals?>

    @Insert
    suspend fun insertRestaurant(restaurant: Restaurant): Long

    @Insert
    suspend fun insertMeal(meal: Meal): Long

    @Delete
    suspend fun deleteRestaurant(restaurant: Restaurant)

    @Delete
    suspend fun deleteMeal(meal: Meal)
}
