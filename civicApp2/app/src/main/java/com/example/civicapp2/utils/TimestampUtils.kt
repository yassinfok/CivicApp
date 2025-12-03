package com.example.civicapp2.utils

import java.text.SimpleDateFormat
import java.util.*

/**
 * Utility object for handling timestamps and date conversions.
 *
 * Provides helper methods to:
 *  - Get the current timestamp
 *  - Convert timestamps to formatted strings
 *  - Convert between Long and Date
 *  - Display relative time (e.g., "2 hours ago")
 */
object TimestampUtils {

    /**
     * Returns the current timestamp in milliseconds since epoch.
     */
    fun getCurrentTimestamp(): Long = System.currentTimeMillis()

    /**
     * Formats a Long timestamp into a human-readable string using the given pattern.
     *
     * @param timestamp The timestamp in milliseconds
     * @param pattern Optional pattern string for formatting (default: "MMM dd, yyyy HH:mm")
     * @return Formatted date string
     */
    fun formatTimestamp(timestamp: Long, pattern: String = "MMM dd, yyyy HH:mm"): String {
        val ch = SimpleDateFormat(pattern, Locale.getDefault())
        return ch.format(Date(timestamp))
    }

    /**
     * Converts a Long timestamp to a Date object.
     *
     * @param timestamp The timestamp in milliseconds
     * @return Date object representing the timestamp
     */
    fun toDate(timestamp: Long): Date = Date(timestamp)

    /**
     * Converts a Date object to a Long timestamp.
     *
     * @param date Date object
     * @return Timestamp in milliseconds
     */
    fun fromDate(date: Date): Long = date.time

    /**
     * Formats a Long timestamp as relative time (e.g., "Just now", "2 hours ago").
     *
     * @param timestamp The timestamp in milliseconds
     * @return Relative time string
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < 60_000 -> "Just now"
            diff < 3_600_000 -> "${diff / 60_000} minutes ago"
            diff < 86_400_000 -> "${diff / 3_600_000} hours ago"
            diff < 604_800_000 -> "${diff / 86_400_000} days ago"
            else -> formatTimestamp(timestamp, "MMM dd, yyyy")
        }
    }
}
