package com.example.shilpa_kalashowcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.shilpa_kalashowcase.ui.auth.LoginScreen
import com.example.shilpa_kalashowcase.ui.auth.OnboardingScreen
import com.example.shilpa_kalashowcase.ui.details.ArtworkDetailsScreen
import com.example.shilpa_kalashowcase.ui.home.VisitorHomeScreen
import com.example.shilpa_kalashowcase.ui.artist.ArtistDashboardScreen
import com.example.shilpa_kalashowcase.ui.artist.ArtistProfileScreen
import com.example.shilpa_kalashowcase.ui.theme.ShilpaKalaTheme
import com.example.shilpa_kalashowcase.viewmodel.AuthState
import com.example.shilpa_kalashowcase.viewmodel.AuthViewModel
import com.example.shilpa_kalashowcase.viewmodel.ArtworkViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShilpaKalaTheme {
                MainNavigation()
            }
        }
    }
}

@Composable
fun MainNavigation(
    authViewModel: AuthViewModel = viewModel(),
    artworkViewModel: ArtworkViewModel = viewModel()
)
{
    val authState by authViewModel.authState.collectAsState()
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        authViewModel.checkCurrentUser()
    }

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Idle -> {
                if (navController.currentDestination?.route != "auth") {
                    navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                }
            }
            is AuthState.NeedsOnboarding -> {
                if (navController.currentDestination?.route != "onboarding") {
                    navController.navigate("onboarding") { popUpTo("auth") { inclusive = true } }
                }
            }
            is AuthState.Authenticated -> {
                val dest = if (state.user?.role == "Artist") "dashboard" else "home"
                if (navController.currentDestination?.route != dest && 
                    navController.currentDestination?.route != "details/{artworkId}" &&
                    navController.currentDestination?.route != "artist_profile/{userId}") {
                    navController.navigate(dest) { popUpTo(0) { inclusive = true } }
                }
            }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = "auth",
            enterTransition = { fadeIn() + slideInHorizontally { it } },
            exitTransition = { fadeOut() + slideOutHorizontally { -it } }
        ) {
            composable("auth") { LoginScreen(authViewModel) }
            composable("onboarding") { OnboardingScreen(authViewModel) }
            composable("home") {
                LaunchedEffect(Unit) {
                    artworkViewModel.resetState()
                    artworkViewModel.refreshAllArtworks()
                }
                VisitorHomeScreen(
                    artworkViewModel = artworkViewModel,
                    authViewModel = authViewModel,
                    onArtworkClick = { id -> navController.navigate("details/$id") }
                )
            }
            composable("dashboard") {
                ArtistDashboardScreen(
                    authViewModel = authViewModel,
                    artworkViewModel = artworkViewModel,
                    onArtworkClick = { id ->
                        if (id.startsWith("portfolio_")) {
                            val userId = id.removePrefix("portfolio_")
                            navController.navigate("artist_profile/$userId")
                        } else {
                            navController.navigate("details/$id")
                        }
                    }
                )
            }
            composable(
                route = "details/{artworkId}",
                arguments = listOf(navArgument("artworkId") { type = NavType.StringType })
            ) { backStackEntry ->
                val artworkId = backStackEntry.arguments?.getString("artworkId") ?: ""
                val currentUser = (authState as? AuthState.Authenticated)?.user
                ArtworkDetailsScreen(
                    artworkId = artworkId,
                    viewModel = artworkViewModel,
                    isArtist = currentUser?.role == "Artist",
                    onBackClick = { navController.popBackStack() },
                    onArtistClick = { id -> navController.navigate("artist_profile/$id") }
                )
            }
            composable(
                route = "artist_profile/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                ArtistProfileScreen(
                    userId = userId,
                    artworkViewModel = artworkViewModel,
                    onArtworkClick = { id -> navController.navigate("details/$id") },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        if (authState is AuthState.Loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}
