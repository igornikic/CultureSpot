package com.example.culturespot.data.repository

import android.net.Uri
import com.example.culturespot.BuildConfig
import com.example.culturespot.data.datasource.AuthRemoteDataSource
import com.example.culturespot.data.datasource.CloudinaryUploader
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val cloudinaryUploader: CloudinaryUploader
) {
    fun registerUser(
        email: String,
        password: String,
        username: String,
        firstName: String,
        lastName: String,
        phone: String,
        photoUri: Uri?,
        onComplete: (Boolean, Exception?) -> Unit
    ) {
        authRemoteDataSource.checkUsernameExists(username) { exists, error ->
            if (error != null) {
                onComplete(false, error)
                return@checkUsernameExists
            }

            authRemoteDataSource.signUp(email, password) { success, error ->
                if (!success) {
                    onComplete(false, error)
                    return@signUp
                }

                val userId = authRemoteDataSource.currentUser?.uid ?: ""

                // Setovanje displayName u Auth
                val currentUser = authRemoteDataSource.currentUser
                val profileUpdates = com.google.firebase.auth.UserProfileChangeRequest.Builder()
                    .setDisplayName(username)
                    .build()

                currentUser?.updateProfile(profileUpdates)?.addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        println("Error while setting displayName: ${task.exception}")
                    }
                }

                val uploadAndSave: (String?) -> Unit = { photoUrl ->
                    val userMap = mapOf(
                        "username" to username,
                        "firstName" to firstName,
                        "lastName" to lastName,
                        "phone" to phone,
                        "photo" to (photoUrl ?: "")
                    )
                    authRemoteDataSource.addUserToFirestore(userId, userMap, onComplete)
                }

                if (photoUri != null) {
                    cloudinaryUploader.uploadImage(photoUri, folder = "Profiles") { url, err ->
                        if (err != null) {
                            onComplete(false, err)
                        } else {
                            uploadAndSave(url)
                        }
                    }
                } else {
                    uploadAndSave("https://res.cloudinary.com/${BuildConfig.CLOUDINARY_CLOUD_NAME}/image/upload/v1757901407/default-avatar_fpawnn.png")
                }
            }
        }
    }

    fun loginUser(
        email: String,
        password: String,
        onComplete: (Boolean, Exception?) -> Unit
    ) {
        authRemoteDataSource.login(email, password, onComplete)
    }

}
