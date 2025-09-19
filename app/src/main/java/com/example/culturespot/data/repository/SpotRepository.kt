package com.example.culturespot.data.repository

import android.net.Uri
import com.example.culturespot.data.model.Spot
import kotlinx.coroutines.flow.Flow

interface SpotRepository {
    suspend fun addSpot(spot: Spot): Result<Unit>
    fun observeSpots(): Flow<List<Spot>>
    suspend fun uploadImage(uri: Uri, folder: String = "Spots"): String?
    suspend fun updateSpotUpdatedAt(spotId: String): Result<Unit>
}
