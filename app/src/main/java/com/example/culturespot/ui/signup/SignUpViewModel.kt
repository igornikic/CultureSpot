package com.example.culturespot.ui.signup

import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.culturespot.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Form fields
    val username = mutableStateOf("")
    val password = mutableStateOf("")
    val firstName = mutableStateOf("")
    val lastName = mutableStateOf("")
    val phoneNumber = mutableStateOf("")
    val photoUri = mutableStateOf<Uri?>(null)
    val showPassword = mutableStateOf(false)

    // Results
    val signUpSuccess = mutableStateOf<Boolean?>(null)
    val signUpError = mutableStateOf<String?>(null)

    fun register() {
        val usernameValue = username.value
        val passwordValue = password.value
        val firstNameValue = firstName.value
        val lastNameValue = lastName.value
        val phoneValue = phoneNumber.value
        val photoValue = photoUri.value

        if (usernameValue.isBlank() || passwordValue.isBlank() ||
            firstNameValue.isBlank() || lastNameValue.isBlank() || phoneValue.isBlank()
        ) {
            signUpSuccess.value = false
            signUpError.value = "All fields are required"
            return
        }

        val fakeEmail = "$usernameValue@culturespot.com"

        authRepository.registerUser(
            fakeEmail,
            passwordValue,
            usernameValue,
            firstNameValue,
            lastNameValue,
            phoneValue,
            photoValue
        ) { success, error ->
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
