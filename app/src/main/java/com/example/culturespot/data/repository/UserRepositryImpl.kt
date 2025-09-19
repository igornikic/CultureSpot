package com.example.culturespot.data.repository

import com.example.culturespot.ui.map.UserWithRank
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    //private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : UserRepository {

    override suspend fun rewardPoints(userId: String, points: Long, visitedSpotId: String?): Result<Unit> = try {
        val userRef = firestore.collection("users").document(userId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(userRef)
            val currentPoints = snapshot.getLong("points") ?: 0
            val visitedSpots = snapshot.get("visitedSpotIds") as? List<String> ?: emptyList()

            val newVisitedSpots = if (visitedSpotId != null && !visitedSpots.contains(visitedSpotId)) {
                visitedSpots + visitedSpotId
            } else visitedSpots

            val bonusPoints = if (visitedSpotId != null && !visitedSpots.contains(visitedSpotId)) points
            else if (visitedSpotId == null) points else 0

            transaction.update(userRef, mapOf(
                "points" to (currentPoints + bonusPoints),
                "visitedSpotIds" to newVisitedSpots,
                "lastLocationUpdate" to Timestamp.now()
            ))
        }.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun getLeaderboard(): Result<List<UserWithRank>> = try {
        val usersSnapshot = firestore.collection("users")
            .orderBy("points", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get()
            .await()

        val allUsers = usersSnapshot.documents.mapIndexed { index, doc ->
            val username = doc.getString("username") ?: doc.getString("email") ?: "Nepoznato"
            val points = doc.getLong("points") ?: 0
            UserWithRank(username, points, index + 1)
        }

        Result.success(allUsers.take(10))
    } catch (e: Exception) {
        Result.failure(e)
    }
}
