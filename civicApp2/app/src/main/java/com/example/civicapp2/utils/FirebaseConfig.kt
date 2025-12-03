package com.example.civicapp2.utils

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.messaging

/**
 * Singleton object providing access to Firebase services.
 *
 * Provides easy access to:
 *  - Firebase Authentication (`auth`)
 *  - Cloud Firestore (`firestore`)
 *  - Firebase Cloud Messaging (`messaging`)
 */
object FirebaseConfig {
    /** Firebase Authentication instance */
    val auth = Firebase.auth

    /** Firebase Cloud Firestore instance */
    val firestore = Firebase.firestore

    /** Firebase Cloud Messaging instance */
    val messaging = Firebase.messaging
}
