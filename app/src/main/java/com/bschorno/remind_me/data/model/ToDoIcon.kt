package com.bschorno.remind_me.data.model

import androidx.annotation.StringRes
import com.bschorno.remind_me.R

// iconName is the value stored in the database: never translate or rename it.
enum class ToDoIcon(val iconName: String, @StringRes val labelRes: Int) {
    CHECK("check", R.string.icon_check),
    ALARM("alarm", R.string.icon_alarm),
    WORK("work", R.string.icon_work),
    SHOPPING("shopping", R.string.icon_shopping),
    FITNESS("fitness", R.string.icon_fitness),
    HEALTH("health", R.string.icon_health),
    BOOK("book", R.string.icon_book),
    HOME("home", R.string.icon_home),
    STAR("star", R.string.icon_star),
    CALL("call", R.string.icon_call),
    EVENT("event", R.string.icon_event),
    OTHER("other", R.string.icon_other);

    companion object {
        fun fromName(name: String?): ToDoIcon {
            return entries.find { it.iconName.equals(name, ignoreCase = true) } ?: CHECK
        }
    }
}
