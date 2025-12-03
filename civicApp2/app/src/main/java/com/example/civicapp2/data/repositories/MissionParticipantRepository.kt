package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.MissionParticipant
import com.example.civicapp2.utils.FirebaseConfig
import com.example.civicapp2.utils.TimestampUtils
import kotlinx.coroutines.tasks.await

/**
 * Repository class responsible for managing mission participants in Firestore.
 *
 * Provides functions for joining and leaving missions, retrieving participants for a mission,
 * and retrieving participations for a specific user.
 */
class MissionParticipantRepository {

    /** Firestore instance from FirebaseConfig. */
    private val firestore = FirebaseConfig.firestore

    /** Collection reference for mission participants. */
    private val participantsCollection = firestore.collection("missionParticipants")

    /** Collection reference for missions. */
    private val missionsCollection = firestore.collection("missions")

    /**
     * Adds a user as a participant to a mission.
     *
     * If the user is already participating, returns the existing participation.
     * Also increments the `currentParticipantsCount` in the corresponding mission document.
     *
     * @param missionId The ID of the mission to join.
     * @param userId The ID of the user joining the mission.
     * @return [Result] containing the created or existing [MissionParticipant] on success, or an exception on failure.
     */
    suspend fun joinMission(missionId: String, userId: String): Result<MissionParticipant> {
        return try {
            val listParticipantsDoc = participantsCollection
                .whereEqualTo("missionId", missionId)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            if (listParticipantsDoc.documents.isNotEmpty()) {
                val participantDoc = listParticipantsDoc.documents.first()
                val participant = participantDoc.toObject(MissionParticipant::class.java)
                    ?: throw Exception("Invalid participant data")
                return Result.success(participant.copy(id = participantDoc.id))
            }

            val missionParticipant = MissionParticipant(
                id = "",
                missionId = missionId,
                userId = userId,
                joinedAt = TimestampUtils.getCurrentTimestamp(),
                kicked = false,
                kickedReason = null
            )

            val missionParticipantDoc = participantsCollection.add(missionParticipant).await()
            val created = missionParticipant.copy(id = missionParticipantDoc.id)
            participantsCollection.document(missionParticipantDoc.id).set(created).await()

            val missionDoc = missionsCollection.document(missionId).get().await()
            val current = missionDoc.getLong("currentParticipantsCount")?.toInt() ?: 0
            missionsCollection.document(missionId).update("currentParticipantsCount", current + 1)
                .await()

            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Removes a user from a mission.
     *
     * Deletes the participant document(s) corresponding to the user and mission,
     * and decrements the `currentParticipantsCount` in the mission document.
     *
     * @param missionId The ID of the mission to leave.
     * @param userId The ID of the user leaving the mission.
     * @return [Result] indicating success (Unit) or failure with exception.
     */
    suspend fun leaveMission(missionId: String, userId: String): Result<Unit> = try {
        val lisParticipantsDoc = participantsCollection
            .whereEqualTo("missionId", missionId)
            .whereEqualTo("userId", userId)
            .get()
            .await()

        lisParticipantsDoc.documents.forEach { doc ->
            participantsCollection.document(doc.id).delete().await()
        }

        val missionDoc = missionsCollection.document(missionId).get().await()
        val current = missionDoc.getLong("currentParticipantsCount")?.toInt() ?: 0
        if (current > 0) {
            missionsCollection.document(missionId).update("currentParticipantsCount", current - 1).await()
        }

        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves all participants for a specific mission who have not been kicked.
     *
     * @param missionId The ID of the mission.
     * @return [Result] containing a list of [MissionParticipant] objects on success, or an exception on failure.
     */
    suspend fun getParticipantsForMission(missionId: String): Result<List<MissionParticipant>> =
        try {
            val listParticipantsDoc = participantsCollection
                .whereEqualTo("missionId", missionId)
                .whereEqualTo("kicked", false)
                .get()
                .await()

            val list = listParticipantsDoc.documents.mapNotNull { doc ->
                val participant = doc.toObject(MissionParticipant::class.java)
                participant?.copy(id = doc.id)
            }

            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }

    /**
     * Retrieves all missions that a specific user is participating in and has not been kicked from.
     *
     * @param userId The ID of the user.
     * @return [Result] containing a list of [MissionParticipant] objects on success, or an exception on failure.
     */
    suspend fun getParticipationsForUser(userId: String): Result<List<MissionParticipant>> = try {
        val listParticipationDoc = participantsCollection
            .whereEqualTo("userId", userId)
            .whereEqualTo("kicked", false)
            .get()
            .await()

        val listParticipation = listParticipationDoc.documents.mapNotNull { participationDoc ->
            val participation = participationDoc.toObject(MissionParticipant::class.java)
            participation?.copy(id = participationDoc.id)
        }

        Result.success(listParticipation)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
