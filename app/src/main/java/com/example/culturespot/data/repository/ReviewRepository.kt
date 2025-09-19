package com.example.culturespot.data.repository

import android.net.Uri
import com.example.culturespot.data.model.Review
import kotlinx.coroutines.flow.Flow

interface ReviewRepository {
    suspend fun addReview(review: Review): Result<Unit>
    fun observeReviews(spotId: String): Flow<List<Review>>
    suspend fun uploadImage(uri: Uri, folder: String = "ReviewPhotos"): String?
}
