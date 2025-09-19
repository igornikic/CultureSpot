package com.example.culturespot.ui.signup

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import java.io.File
import androidx.compose.ui.res.painterResource
import com.example.culturespot.R
@Composable
fun SignUpScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: SignUpViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val username by viewModel.username
    val password by viewModel.password
    val firstName by viewModel.firstName
    val lastName by viewModel.lastName
    val phoneNumber by viewModel.phoneNumber
    val photoUri by viewModel.photoUri
    val showPassword by viewModel.showPassword

    val signUpSuccess by viewModel.signUpSuccess
    val signUpError by viewModel.signUpError

    // Gallery picker
    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> viewModel.photoUri.value = uri }

    // Camera capture
    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success -> if (success) viewModel.photoUri.value = tempCameraUri }

    fun createImageUri(context: Context): Uri {
        val imageFile = File.createTempFile("profile_", ".jpg", context.cacheDir).apply { deleteOnExit() }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", imageFile)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Create Account",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            // Input fields
            OutlinedTextField(
                value = username,
                onValueChange = { viewModel.username.value = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = password,
                onValueChange = { viewModel.password.value = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions.Default,
                trailingIcon = {
                    val icon = if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { viewModel.showPassword.value = !showPassword }) {
                        Icon(icon, contentDescription = null, tint = Color.Gray)
                    }
                }
            )

            OutlinedTextField(
                value = firstName,
                onValueChange = { viewModel.firstName.value = it },
                label = { Text("First Name") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = lastName,
                onValueChange = { viewModel.lastName.value = it },
                label = { Text("Last Name") },
                modifier = Modifier.fillMaxWidth()
            )

            val numericRegex = Regex("[^0-9]")
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = {
                    val stripped = numericRegex.replace(it, "")
                    viewModel.phoneNumber.value =
                        if (stripped.length >= 10) stripped.substring(0..9) else stripped
                },
                label = { Text("Enter Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = NanpVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            // Avatar picker
            AvatarPicker(
                photoUri = photoUri,
                onRemove = { viewModel.photoUri.value = null },
                pickGallery = { pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                takePhoto = {
                    val uri = createImageUri(context)
                    tempCameraUri = uri
                    takePicture.launch(uri)
                }
            )

            // Sign up button
            Button(
                onClick = { viewModel.register() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Sign Up")
            }

            Row {
                Text(text = "Already have an account? ", color = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Sign In",
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        navController.navigate("signin")
                    }
                )
            }

            // Feedback
            signUpSuccess?.let { success ->
                if (success) {
                    LaunchedEffect(Unit) {
                        navController.navigate("map") {
                            popUpTo("signup") { inclusive = true } // ukloni signup iz backstack-a
                        }
                    }
                }
                else Text("Error: $signUpError", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun AvatarPicker(
    photoUri: Uri?,
    onRemove: () -> Unit,
    pickGallery: () -> Unit,
    takePhoto: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            val painter = if (photoUri != null) {
                rememberAsyncImagePainter(photoUri)
            } else {
                painterResource(id = R.drawable.default_avatar) // lokalna slika iz drawable
            }

            Image(
                painter = painter,
                contentDescription = "Profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )

            if (photoUri != null) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .offset(6.dp, -8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove photo",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = pickGallery) { Text("From Gallery") }
            OutlinedButton(onClick = takePhoto) { Text("Take Photo") }
        }
    }
}

/**
 * Custom visual transformation for NANP phone numbers
 */
class NanpVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 10) text.text.substring(0..9) else text.text
        var out = if (trimmed.isNotEmpty()) "(" else ""
        for (i in trimmed.indices) {
            if (i == 3) out += ") "
            if (i == 6) out += "-"
            out += trimmed[i]
        }
        return TransformedText(AnnotatedString(out), phoneNumberOffsetTranslator)
    }

    private val phoneNumberOffsetTranslator = object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int = when (offset) {
            0 -> offset
            in 1..3 -> offset + 1
            in 4..6 -> offset + 3
            else -> offset + 4
        }

        override fun transformedToOriginal(offset: Int): Int = when (offset) {
            0 -> offset
            in 1..5 -> offset - 1
            in 6..10 -> offset - 3
            else -> offset - 4
        }
    }
}
