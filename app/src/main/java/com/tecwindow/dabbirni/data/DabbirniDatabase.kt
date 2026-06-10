package com.tecwindow.dabbirni.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.tecwindow.dabbirni.model.Meal
import com.tecwindow.dabbirni.model.Restaurant

@Database(
    entities = [Restaurant::class, Meal::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DabbirniDatabase : RoomDatabase() {
    abstract fun dao(): DabbirniDao

    companion object {
        @Volatile private var instance: DabbirniDatabase? = null

        fun get(context: Context): DabbirniDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DabbirniDatabase::class.java,
                    "dabbirni.db"
                ).build().also { instance = it }
            }
    }
}
