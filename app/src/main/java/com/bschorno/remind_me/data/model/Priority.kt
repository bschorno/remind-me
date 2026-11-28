package com.bschorno.remind_me.data.model

import androidx.annotation.StringRes
import com.bschorno.remind_me.R

enum class Priority(val level: Int, @StringRes val labelRes: Int) {
    LOW(1, R.string.priority_low),
    MEDIUM(2, R.string.priority_medium),
    HIGH(3, R.string.priority_high);

    companion object {
        fun fromName(name: String?): Priority {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
        }
    }
}
