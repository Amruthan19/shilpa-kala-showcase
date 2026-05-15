package com.example.shilpa_kalashowcase.ui.artist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.shilpa_kalashowcase.model.UserProfile
import com.example.shilpa_kalashowcase.repository.FirebaseRepository
import com.example.shilpa_kalashowcase.ui.home.ArtworkCard
import com.example.shilpa_kalashowcase.ui.theme.SerifFontFamily
import com.example.shilpa_kalashowcase.viewmodel.ArtworkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistProfileScreen(
    userId: String,
    artworkViewModel: ArtworkViewModel,
    onArtworkClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var artistProfile by remember { mutableStateOf<UserProfile?>(null) }
    val artistArtworks by artworkViewModel.artistArtworks.collectAsState()

    LaunchedEffect(userId) {
        artistProfile = FirebaseRepository.getUserProfile(userId)
        artworkViewModel.setArtistId(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(artistProfile?.name ?: "Artist Profile", fontFamily = SerifFontFamily) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            artistProfile?.let { profile ->
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = profile.specialization,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${profile.experience} Years of Experience",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Text(
                text = "Portfolio",
                style = MaterialTheme.typography.titleLarge,
                fontFamily = SerifFontFamily,
                modifier = Modifier.padding(16.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(artistArtworks) { artwork ->
                    ArtworkCard(
                        artwork = artwork,
                        artist = artistProfile,
                        onClick = { onArtworkClick(artwork.id) }
                    )
                }
            }
        }
    }
}
