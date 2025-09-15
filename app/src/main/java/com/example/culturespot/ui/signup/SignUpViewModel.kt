package com.example.culturespot.ui.signup

import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import com.example.culturespot.BuildConfig
import com.example.culturespot.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val signUpSuccess = mutableStateOf<Boolean?>(null)
    val signUpError = mutableStateOf<String?>(null)

    fun register(
        username: String,
        password: String,
        firstName: String,
        lastName: String,
        phone: String,
        photoUri: Uri?
    ) {
        val fakeEmail = "$username@culturespot.com"

        authRepository.registerUser(fakeEmail, password, username, firstName, lastName, phone, photoUri) { success, error ->
            if (success) {
                signUpSuccess.value = true
                signUpError.value = null
            } else {
                signUpSuccess.value = false
                signUpError.value = error?.localizedMessage
            }
        }
    }
}
