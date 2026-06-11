package com.tecwindow.dabbirni.model

import androidx.annotation.StringRes
import com.tecwindow.dabbirni.R

/**
 * The meal-time tabs the app filters by. The [raw] value is the language-neutral
 * key persisted in the database (mirrors the iOS `TabCategory.rawValue`), while
 * [labelRes] resolves to the localized display name shown in the UI.
 */
enum class TabCategory(val raw: String, @param:StringRes val labelRes: Int) {
    BREAKFAST("Breakfast", R.string.category_breakfast),
    LUNCH("Lunch", R.string.category_lunch),
    DINNER("Dinner", R.string.category_dinner);

    companion object {
        /** Resolve a persisted raw value back to a case, ignoring unknown values. */
        fun fromRaw(raw: String): TabCategory? = entries.firstOrNull { it.raw == raw }
    }
}
