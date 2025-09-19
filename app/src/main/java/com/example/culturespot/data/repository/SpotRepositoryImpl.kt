package com.example.culturespot.data.repository

import android.net.Uri
import com.example.culturespot.data.datasource.CloudinaryUploader
import com.example.culturespot.data.datasource.FirestoreSpotDataSource
import com.example.culturespot.data.model.Spot
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SpotRepositoryImpl(
    private val dataSource: FirestoreSpotDataSource = FirestoreSpotDataSource(),
    private val uploader: CloudinaryUploader = CloudinaryUploader()
) : SpotRepository {

    override suspend fun addSpot(spot: Spot): Result<Unit> = suspendCancellableCoroutine { cont ->
        dataSource.addSpot(spot) { ex ->
            if (ex == null) cont.resume(Result.success(Unit))
            else cont.resume(Result.failure(ex))
        }
    }

    override fun observeSpots(): Flow<List<Spot>> = dataSource.observeSpotsRealtime()

    override suspend fun uploadImage(uri: Uri, folder: String): String? =
        suspendCancellableCoroutine { cont ->
            uploader.uploadImage(uri, folder) { url, ex ->
                if (ex == null) cont.resume(url)
                else cont.resumeWithException(ex)
            }
        }

    override suspend fun updateSpotUpdatedAt(spotId: String): Result<Unit> = try {
        FirebaseFirestore.getInstance()
            .collection("spots")
            .document(spotId)
            .update("updatedAt", Timestamp.now())
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
