package com.tecwindow.dabbirni

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tecwindow.dabbirni.data.DabbirniDatabase
import com.tecwindow.dabbirni.model.Meal
import com.tecwindow.dabbirni.model.Restaurant
import com.tecwindow.dabbirni.model.RestaurantWithMeals
import com.tecwindow.dabbirni.model.TabCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Holds the app's persisted data and exposes it to Compose. The equivalent of the
 * iOS `@Query` properties plus the `modelContext` insert/delete calls.
 */
class DabbirniViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = DabbirniDatabase.get(app).dao()

    val restaurants: StateFlow<List<RestaurantWithMeals>> =
        dao.observeRestaurantsWithMeals()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val standaloneMeals: StateFlow<List<Meal>> =
        dao.observeStandaloneMeals()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun restaurant(id: Long): Flow<RestaurantWithMeals?> = dao.observeRestaurant(id)

    fun addRestaurant(name: String, categories: Set<TabCategory>) {
        viewModelScope.launch {
            dao.insertRestaurant(
                Restaurant(name = name, categoryRawValues = categories.map { it.raw })
            )
        }
    }

    fun addMeal(name: String, categories: Set<TabCategory>, restaurantId: Long?) {
        viewModelScope.launch {
            dao.insertMeal(
                Meal(
                    name = name,
                    categoryRawValues = categories.map { it.raw },
                    restaurantId = restaurantId
                )
            )
        }
    }

    fun deleteRestaurant(restaurant: Restaurant) {
        viewModelScope.launch { dao.deleteRestaurant(restaurant) }
    }

    fun deleteMeal(meal: Meal) {
        viewModelScope.launch { dao.deleteMeal(meal) }
    }
}
