package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.Mission
import com.example.civicapp2.data.models.MissionStatus
import com.example.civicapp2.data.models.User
import com.example.civicapp2.utils.FirebaseConfig
import com.example.civicapp2.utils.TimestampUtils
import kotlinx.coroutines.tasks.await

/**
 * Repository class responsible for managing missions in Firestore.
 *
 * Provides functions to create, update, delete, and retrieve missions,
 * as well as to get the mission organizer and open missions.
 */
class MissionRepository {

    /** Firestore instance from FirebaseConfig. */
    private val firestore = FirebaseConfig.firestore

    /** Collection reference for missions. */
    private val missionsCollection = firestore.collection("missions")

    /** Instance of [UserRepository] to fetch mission organizers. */
    private val userRepository = UserRepository()

    /**
     * Retrieves all missions with status [MissionStatus.OPEN].
     *
     * @return [Result] containing a list of [Mission] on success, or an exception on failure.
     */
    suspend fun getOpenMissions(): Result<List<Mission>> = try {
        val missionListDoc = missionsCollection
            .whereEqualTo("status", MissionStatus.OPEN.name)
            .get()
            .await()

        val missions = missionListDoc.documents.mapNotNull { missionDoc ->
            val mission = missionDoc.toObject(Mission::class.java)
            mission?.copy(id = missionDoc.id)
        }

        Result.success(missions)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves a mission by its ID.
     *
     * @param missionId The ID of the mission.
     * @return [Result] containing the [Mission] on success, or an exception on failure.
     */
    suspend fun getMissionById(missionId: String): Result<Mission> = try {
        val missionDoc = missionsCollection.document(missionId).get().await()
        val mission = missionDoc.toObject(Mission::class.java) ?: throw Exception("Mission not found")
        Result.success(mission.copy(id = missionDoc.id))
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Creates a new mission in Firestore.
     *
     * @param title The title of the mission.
     * @param description The description of the mission.
     * @param organizerId The ID of the user organizing the mission.
     * @param location The location of the mission.
     * @param beginDate The start timestamp of the mission.
     * @param endDate The end timestamp of the mission.
     * @param maxParticipants Optional maximum number of participants.
     * @return [Result] containing the created [Mission] on success, or an exception on failure.
     */
    suspend fun createMission(
        title: String,
        description: String,
        organizerId: String,
        location: String,
        beginDate: Long,
        endDate: Long,
        maxParticipants: Int?
    ): Result<Mission> = try {
        val now = TimestampUtils.getCurrentTimestamp()
        val mission = Mission(
            title = title,
            description = description,
            organizerId = organizerId,
            location = location,
            beginDate = beginDate,
            endDate = endDate,
            maxParticipants = maxParticipants,
            status = MissionStatus.OPEN,
            currentParticipantsCount = 0,
            createdAt = now,
            updatedAt = now
        )

        val newMissionDoc = missionsCollection.add(mission).await()
        val created = mission.copy(id = newMissionDoc.id)
        missionsCollection.document(newMissionDoc.id).set(created).await()

        Result.success(created)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves all missions created by a specific organizer.
     *
     * @param organizerId The ID of the organizer.
     * @return [Result] containing a list of [Mission] on success, or an exception on failure.
     */
    suspend fun getMissionsByOrganizer(organizerId: String): Result<List<Mission>> = try {
        val listMissionDoc = missionsCollection
            .whereEqualTo("organizerId", organizerId)
            .get()
            .await()
        val missions = listMissionDoc.toObjects(Mission::class.java)
        Result.success(missions)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Deletes a mission by its ID.
     *
     * @param missionId The ID of the mission to delete.
     * @return [Result] indicating success (Unit) or failure with exception.
     */
    suspend fun deleteMission(missionId: String): Result<Unit> = try {
        missionsCollection.document(missionId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Updates a mission in Firestore.
     *
     * @param missionId The ID of the mission to update.
     * @param mission The [Mission] object containing updated values.
     * @return [Result] containing the updated [Mission] on success, or an exception on failure.
     */
    suspend fun updateMission(missionId: String, mission: Mission): Result<Mission> = try {
        val updated = mission.copy(
            id = missionId,
            updatedAt = TimestampUtils.getCurrentTimestamp()
        )
        missionsCollection.document(missionId).set(updated).await()
        Result.success(updated)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves the organizer ([User]) of a specific mission.
     *
     * @param missionId The ID of the mission.
     * @return [Result] containing the [User] organizer on success, or an exception on failure.
     */
    suspend fun getMissionOwner(missionId: String): Result<User> = try {
        val missionDoc = missionsCollection.document(missionId).get().await()
        val mission = missionDoc.toObject(Mission::class.java) ?: throw Exception("Mission not found")

        val organizerId = mission.organizerId
        if (organizerId.isBlank()) {
            throw Exception("Mission has no organizerId")
        }

        val userResult = userRepository.getUserById(organizerId)
        userResult.fold(
            onSuccess = { owner -> Result.success(owner) },
            onFailure = { e -> Result.failure(e) }
        )
    } catch (e: Exception) {
        Result.failure(e)
    }
}
