package com.example.culturespot.data.repository

import com.example.culturespot.ui.map.UserWithRank

interface UserRepository {
    suspend fun rewardPoints(userId: String, points: Long, visitedSpotId: String? = null): Result<Unit>
    suspend fun getLeaderboard(): Result<List<UserWithRank>>
}
