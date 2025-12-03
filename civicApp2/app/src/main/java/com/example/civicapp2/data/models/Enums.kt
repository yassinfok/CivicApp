package com.example.civicapp2.data.models

enum class UserRole {
    VOLUNTEER,
    ORGANIZER;

    companion object {
        fun fromString(value: String): UserRole = values().firstOrNull { it.name == value } ?: VOLUNTEER
    }
}

enum class MissionStatus {
    OPEN,
    CLOSED,
    CANCELED;

    companion object {
        fun fromString(value: String): MissionStatus = values().firstOrNull { it.name == value } ?: OPEN
    }
}

enum class ConversationType {
    CHATBOT,
    USER_TO_USER;

    companion object {
        fun fromString(value: String): ConversationType = values().firstOrNull { it.name == value } ?: CHATBOT
    }
}

enum class NotificationType {
    MISSION_UPDATED,
    PARTICIPANT_JOINED,
    PARTICIPANT_LEFT,
    MESSAGE_RECEIVED;

    companion object {
        fun fromString(value: String): NotificationType = values().firstOrNull { it.name == value } ?: MISSION_UPDATED
    }
}