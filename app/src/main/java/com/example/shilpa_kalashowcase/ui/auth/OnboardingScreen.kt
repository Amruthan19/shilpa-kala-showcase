package com.example.shilpa_kalashowcase.ui.auth

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shilpa_kalashowcase.model.UserProfile
import com.example.shilpa_kalashowcase.repository.FirebaseRepository
import com.example.shilpa_kalashowcase.viewmodel.AuthState
import com.example.shilpa_kalashowcase.viewmodel.AuthViewModel

@Composable
fun OnboardingScreen(viewModel: AuthViewModel) {
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()
    val isLoading = authState is AuthState.Loading

    var role by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }

    // Unified validation
    val isFormValid = when (role) {
        "Artist" -> specialization.isNotBlank() && experience.isNotBlank() && whatsapp.isNotBlank()
        "Collector" -> true
        else -> false
    }

    // Show errors if they occur during the save process
    LaunchedEffect(authState) {
        if (authState is AuthState.Error) {
            Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_LONG).show()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to Shilpa-Kala",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Let's personalize your experience",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Select your role:",
                modifier = Modifier.align(Alignment.Start),
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = { role = "Artist" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (role == "Artist") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (role == "Artist") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Artist")
                }
                OutlinedButton(
                    onClick = { role = "Collector" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (role == "Collector") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (role == "Collector") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Collector")
                }
            }

            if (role == "Artist") {
                Spacer(modifier = Modifier.height(24.dp))
                OutlinedTextField(
                    value = specialization,
                    onValueChange = { specialization = it },
                    label = { Text("Specialization (e.g. Sculpture)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = experience,
                    onValueChange = { experience = it },
                    label = { Text("Years of Experience") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it },
                    label = { Text("WhatsApp Number") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    val uid = FirebaseRepository.getCurrentUserId()
                    if (uid == null) {
                        Toast.makeText(context, "Sign-in session lost. Please restart.", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val profile = UserProfile(
                        id = uid,
                        name = FirebaseRepository.getCurrentUserName() ?: "",
                        email = FirebaseRepository.getCurrentUserEmail() ?: "",
                        role = role,
                        specialization = if (role == "Artist") specialization else "",
                        experience = if (role == "Artist") experience else "",
                        whatsappNumber = if (role == "Artist") whatsapp else ""
                    )
                    viewModel.completeOnboarding(profile)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = isFormValid && !isLoading,
                shape = MaterialTheme.shapes.medium
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Complete Setup")
                }
            }
        }
    }
}
