package com.example.shilpa_kalashowcase.ui.auth

import android.util.Log
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.shilpa_kalashowcase.ui.theme.ArtisanalAccent
import com.example.shilpa_kalashowcase.ui.theme.SerifFontFamily
import com.example.shilpa_kalashowcase.viewmodel.AuthState
import com.example.shilpa_kalashowcase.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = CredentialManager.create(context)
    val authState by viewModel.authState.collectAsState()
    val webClientId = "873133453589-g92i84ihak80067k6dvhq0m3uncpdqrf.apps.googleusercontent.com"

    // ── Form state ────────────────────────────────────────────────────────────
    var isRegisterMode by remember { mutableStateOf(false) }
    var name           by remember { mutableStateOf("") }
    var email          by remember { mutableStateOf("") }
    var password       by remember { mutableStateOf("") }
    var confirmPass    by remember { mutableStateOf("") }
    var showPassword   by remember { mutableStateOf(false) }
    var showConfirm    by remember { mutableStateOf(false) }

    val isLoading = authState is AuthState.Loading

    // Show error toast
    LaunchedEffect(authState) {
        if (authState is AuthState.Error) {
            Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    val bgCream   = Color(0xFFF5F0EA)
    val darkColor = Color(0xFF1A1A1A)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // ── Logo ──────────────────────────────────────────────────────────
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = darkColor, fontWeight = FontWeight.Bold)) {
                        append("Shilpa")
                    }
                    withStyle(SpanStyle(color = ArtisanalAccent, fontStyle = FontStyle.Italic)) {
                        append("Studio")
                    }
                },
                fontFamily = SerifFontFamily,
                fontSize = 36.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Digital Gallery for Traditional Artisans",
                fontSize = 13.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                fontStyle = FontStyle.Italic
            )

            Spacer(Modifier.height(40.dp))

            // ── Card ──────────────────────────────────────────────────────────
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {

                    // Tab toggle: Sign In / Register
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Sign In", "Register").forEachIndexed { index, label ->
                            val selected = (index == 1) == isRegisterMode
                            Button(
                                onClick = {
                                    isRegisterMode = index == 1
                                    name = ""; email = ""; password = ""; confirmPass = ""
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) darkColor else Color(0xFFF0EDE8),
                                    contentColor   = if (selected) Color.White else Color.Gray
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp)
                            ) {
                                Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    AnimatedContent(targetState = isRegisterMode, label = "formMode") { isRegister ->
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                            // Name field (register only)
                            if (isRegister) {
                                AuthTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = "Full Name",
                                    placeholder = "e.g. Ramu Shilpi",
                                    leadingIcon = {
                                        Icon(Icons.Default.Person, null, tint = ArtisanalAccent)
                                    }
                                )
                            }

                            // Email field
                            AuthTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email Address",
                                placeholder = "yourname@email.com",
                                leadingIcon = {
                                    Icon(Icons.Default.Email, null, tint = ArtisanalAccent)
                                },
                                keyboardType = KeyboardType.Email
                            )

                            // Password field
                            AuthTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Password",
                                placeholder = if (isRegister) "Minimum 6 characters" else "Enter your password",
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, null, tint = ArtisanalAccent)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Default.VisibilityOff
                                            else Icons.Default.Visibility,
                                            null,
                                            tint = Color.Gray
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None
                                else PasswordVisualTransformation(),
                                keyboardType = KeyboardType.Password
                            )

                            // Confirm password (register only)
                            if (isRegister) {
                                AuthTextField(
                                    value = confirmPass,
                                    onValueChange = { confirmPass = it },
                                    label = "Confirm Password",
                                    placeholder = "Re-enter your password",
                                    leadingIcon = {
                                        Icon(Icons.Default.Lock, null, tint = ArtisanalAccent)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showConfirm = !showConfirm }) {
                                            Icon(
                                                if (showConfirm) Icons.Default.VisibilityOff
                                                else Icons.Default.Visibility,
                                                null,
                                                tint = Color.Gray
                                            )
                                        }
                                    },
                                    visualTransformation = if (showConfirm) VisualTransformation.None
                                    else PasswordVisualTransformation(),
                                    keyboardType = KeyboardType.Password
                                )

                                // Password match warning
                                if (confirmPass.isNotEmpty() && password != confirmPass) {
                                    Text(
                                        "Passwords do not match",
                                        fontSize = 12.sp,
                                        color = Color(0xFFD32F2F)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // ── Submit button ─────────────────────────────────────────
                    val isEmailValid = email.contains("@") && email.contains(".")
                    val isFormValid  = if (isRegisterMode) {
                        name.isNotBlank() && isEmailValid &&
                                password.length >= 6 && password == confirmPass
                    } else {
                        isEmailValid && password.isNotBlank()
                    }

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                viewModel.registerWithEmail(name, email, password)
                            } else {
                                viewModel.signInWithEmail(email, password)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = darkColor),
                        enabled = isFormValid && !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                if (isRegisterMode) "Create Account" else "Sign In",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // ── Divider ───────────────────────────────────────────────
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE0D8CE))
                        Text("or", fontSize = 12.sp, color = Color.Gray)
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE0D8CE))
                    }

                    Spacer(Modifier.height(20.dp))

                    // ── Google Sign-In button ─────────────────────────────────
                    OutlinedButton(
                        onClick = {
                            val googleIdOption = GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(webClientId)
                                .setAutoSelectEnabled(false)
                                .build()

                            val request = GetCredentialRequest.Builder()
                                .addCredentialOption(googleIdOption)
                                .build()

                            coroutineScope.launch {
                                try {
                                    val result = credentialManager.getCredential(
                                        context = context,
                                        request = request
                                    )
                                    val credential = result.credential
                                    if (credential is GoogleIdTokenCredential) {
                                        viewModel.signInWithGoogle(credential.idToken)
                                    }
                                } catch (e: GetCredentialException) {
                                    Log.e("LoginScreen", "Google sign-in failed", e)
                                    Toast.makeText(context, "Google sign-in failed: ${e.message}", Toast.LENGTH_LONG).show()
                                } catch (e: Exception) {
                                    Log.e("LoginScreen", "Unknown error", e)
                                    Toast.makeText(context, "An error occurred", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = ButtonDefaults.outlinedButtonBorder,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = darkColor),
                        enabled = !isLoading
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("G", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4285F4))
                            Text("Continue with Google", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Ancient Craft • Modern Stage",
                fontSize = 12.sp,
                color = Color.Gray,
                fontStyle = FontStyle.Italic,
                fontFamily = SerifFontFamily
            )
        }
    }
}

// ─── Reusable Auth TextField ──────────────────────────────────────────────────
@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 14.sp) },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            visualTransformation = visualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF9F9F9),
                focusedContainerColor   = Color(0xFFF9F9F9),
                unfocusedBorderColor    = Color.Transparent,
                focusedBorderColor      = ArtisanalAccent
            )
        )
    }
}