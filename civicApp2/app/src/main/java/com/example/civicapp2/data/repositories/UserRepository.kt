package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.User
import com.example.civicapp2.data.models.UserRole
import com.example.civicapp2.utils.FirebaseConfig
import com.example.civicapp2.utils.TimestampUtils
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.ktx.userProfileChangeRequest
import android.net.Uri

/**
 * Repository responsible for managing user authentication and profile data.
 *
 * This includes Firebase Authentication operations (sign up, sign in, password reset, sign out),
 * as well as Firestore operations for storing and updating user profiles.
 */
class UserRepository {

    private val auth = FirebaseConfig.auth
    private val firestore = FirebaseConfig.firestore
    private val usersCollection = firestore.collection("users")

    /**
     * Returns the currently authenticated Firebase user, if any.
     */
    fun getCurrentAuthUser(): FirebaseUser? = auth.currentUser

    /**
     * Checks whether a user is currently authenticated.
     */
    fun isUserAuthenticated(): Boolean = auth.currentUser != null

    /**
     * Signs out the currently authenticated user.
     */
    fun signOut() { auth.signOut() }

    /**
     * Registers a new user with email, password, and profile data.
     *
     * @param email User's email.
     * @param password User's password.
     * @param name User's display name.
     * @param role User's role ([UserRole]).
     * @param city User's city.
     * @param phone Optional phone number.
     * @param photoUrl Optional URL to profile photo.
     * @return [Result] containing the created [User] on success or an exception on failure.
     */
    suspend fun signUp(
        email: String,
        password: String,
        name: String,
        role: UserRole,
        city: String,
        phone: String? = null,
        photoUrl: String? = null
    ): Result<User> = try {
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = authResult.user?.uid ?: throw Exception("User creation failed")

        val now = TimestampUtils.getCurrentTimestamp()
        val newUser = User(
            id = uid,
            role = role,
            name = name,
            email = email,
            phone = phone,
            photoUrl = photoUrl,
            city = city,
            createdAt = now,
            updatedAt = now
        )
        usersCollection.document(uid).set(newUser).await()
        Result.success(newUser)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Signs in a user with email and password.
     *
     * @param email User's email.
     * @param password User's password.
     * @return [Result] containing the authenticated [User] on success or an exception on failure.
     */
    suspend fun signIn(
        email: String,
        password: String
    ): Result<User> = try {
        auth.signInWithEmailAndPassword(email, password).await()
        val uid = auth.currentUser?.uid ?: throw Exception("Sign in failed")

        val user = getUserById(uid).getOrNull() ?: throw Exception("User profile not found")

        Result.success(user)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Sends a password reset email to the specified email address.
     *
     * @param email Email of the user to reset password for.
     * @return [Result] indicating success (Unit) or failure with exception.
     */
    suspend fun resetPassword(email: String): Result<Unit> = try {
        auth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves a user profile by user ID.
     *
     * @param userId ID of the user.
     * @return [Result] containing the [User] on success or an exception on failure.
     */
    suspend fun getUserById(userId: String): Result<User> = try {
        val userDoc = usersCollection.document(userId).get().await()
        val user = userDoc.toObject(User::class.java) ?: throw Exception("User not found")
        Result.success(user)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves the currently authenticated user's profile.
     *
     * @return [Result] containing the [User] on success or an exception on failure.
     */
    suspend fun getCurrentUserProfile(): Result<User> = try {
        val uid = auth.currentUser?.uid ?: throw Exception("Not authenticated")
        getUserById(uid)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Updates the currently authenticated user's profile.
     *
     * Also updates FirebaseAuth displayName, photoUrl, and email.
     *
     * @param user Updated [User] object.
     * @return [Result] indicating success (Unit) or failure with exception.
     */
    suspend fun updateUserProfile(user: User): Result<Unit> = try {
        val updated = user.copy(updatedAt = TimestampUtils.getCurrentTimestamp())

        usersCollection.document(updated.id).set(updated).await()

        val firebaseUser = auth.currentUser
        if (firebaseUser != null) {
            val profileUpdates = userProfileChangeRequest {
                displayName = updated.name
                if (!updated.photoUrl.isNullOrBlank()) {
                    photoUri = Uri.parse(updated.photoUrl)
                }
            }
            firebaseUser.updateProfile(profileUpdates).await()

            if (updated.email != firebaseUser.email) {
                firebaseUser.updateEmail(updated.email).await()
            }
        }

        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Deletes the currently authenticated user and logs them out.
     *
     * @return True if deletion and logout were successful, false otherwise.
     */
    suspend fun deleteCurrentUserAndLogout(): Boolean {
        return try {
            val currentUser = auth.currentUser ?: return false
            val uid = currentUser.uid

            currentUser.delete().await()
            usersCollection.document(uid).delete().await()
            auth.signOut()

            true
        } catch (e: Exception) {
            false
        }
    }
}
