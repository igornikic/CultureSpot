package com.example.culturespot.data.repository

import android.net.Uri
import com.example.culturespot.data.datasource.CloudinaryUploader
import com.example.culturespot.data.datasource.FirestoreReviewDataSource
import com.example.culturespot.data.model.Review
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ReviewRepositoryImpl(
    private val dataSource: FirestoreReviewDataSource = FirestoreReviewDataSource(),
    private val uploader: CloudinaryUploader = CloudinaryUploader()
) : ReviewRepository {

    override suspend fun addReview(review: Review): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            dataSource.addReview(review) { ex ->
                if (ex == null) cont.resume(Result.success(Unit))
                else cont.resume(Result.failure(ex))
            }
        }

    override fun observeReviews(spotId: String): Flow<List<Review>> =
        dataSource.observeReviewsRealtime(spotId)

    override suspend fun uploadImage(uri: Uri, folder: String): String? =
        suspendCancellableCoroutine { cont ->
            uploader.uploadImage(uri, folder) { url, error ->
                if (error == null && url != null) cont.resume(url)
                else cont.resumeWithException(error ?: Exception("Upload failed"))
            }
        }
}
