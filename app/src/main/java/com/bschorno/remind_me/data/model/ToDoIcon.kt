package com.bschorno.remind_me.data.model

enum class ToDoIcon(val iconName: String, val label: String) {
    CHECK("check", "Checkmark"),
    ALARM("alarm", "Alarm"),
    WORK("work", "Work"),
    SHOPPING("shopping", "Shopping"),
    FITNESS("fitness", "Fitness"),
    HEALTH("health", "Health"),
    BOOK("book", "Reading"),
    HOME("home", "Home"),
    STAR("star", "Important"),
    CALL("call", "Phone Call"),
    EVENT("event", "Event"),
    OTHER("other", "Other");

    companion object {
        fun fromName(name: String?): ToDoIcon {
            return entries.find { it.iconName.equals(name, ignoreCase = true) } ?: CHECK
        }
    }
}
