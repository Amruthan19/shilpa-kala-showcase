package com.example.shilpa_kalashowcase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shilpa_kalashowcase.model.Artwork
import com.example.shilpa_kalashowcase.model.TimelineStep
import com.example.shilpa_kalashowcase.model.UserProfile
import com.example.shilpa_kalashowcase.repository.FirebaseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.onEach
sealed class ArtworkState {
    object Loading : ArtworkState()
    data class Success(val artworks: List<Artwork>, val artists: Map<String, UserProfile>) : ArtworkState()
    data class Error(val message: String) : ArtworkState()
}

sealed class ArtworkDetailState {
    object Loading : ArtworkDetailState()
    data class Success(
        val artwork: Artwork,
        val artist: UserProfile?,
        val timeline: List<TimelineStep>
    ) : ArtworkDetailState()
    data class Error(val message: String) : ArtworkDetailState()
}

@OptIn(ExperimentalCoroutinesApi::class)
class ArtworkViewModel : ViewModel() {
    private val _artworkState = MutableStateFlow<ArtworkState>(ArtworkState.Loading)
    val artworkState: StateFlow<ArtworkState> = _artworkState

    private val _detailState = MutableStateFlow<ArtworkDetailState>(ArtworkDetailState.Loading)
    val detailState: StateFlow<ArtworkDetailState> = _detailState

    private val _currentArtistId = MutableStateFlow<String?>(null)

    // Real-time flow for artist's gallery - Updates INSTANTLY on publish
    val artistArtworks: StateFlow<List<Artwork>> = _currentArtistId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList())
            else FirebaseRepository.getArtistArtworksFlow(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val _allArtworks = MutableStateFlow<List<Artwork>>(emptyList())
    val allArtworks: StateFlow<List<Artwork>> = _allArtworks

    init {
        startAllArtworksListener()
    }

    private fun startAllArtworksListener() {
        viewModelScope.launch {
            FirebaseRepository.getAllArtworksFlow().collect { artworks ->
                _allArtworks.value = artworks
                allArtworksLoading.value = false
            }
        }
    }
    val allArtworksLoading = MutableStateFlow(true)
    fun setArtistId(artistId: String) {
        _currentArtistId.value = artistId
    }

    fun fetchArtworks() {
        viewModelScope.launch {
            _artworkState.value = ArtworkState.Loading
            try {
                val artworks = FirebaseRepository.getArtworks()
                val artistIds = artworks.map { it.artistId }.distinct()
                val artistsMap = mutableMapOf<String, UserProfile>()

                artistIds.forEach { id ->
                    FirebaseRepository.getUserProfile(id)?.let {
                        artistsMap[id] = it
                    }
                }

                _artworkState.value = ArtworkState.Success(artworks, artistsMap)
            } catch (e: Exception) {
                _artworkState.value = ArtworkState.Error(e.message ?: "Failed to fetch artworks")
            }
        }
    }

    fun fetchArtworkDetails(artworkId: String) {
        viewModelScope.launch {
            _detailState.value = ArtworkDetailState.Loading
            try {
                coroutineScope {
                    val artworkDeferred = async { FirebaseRepository.getArtwork(artworkId) }
                    val timelineDeferred = async { FirebaseRepository.getTimelineSteps(artworkId) }

                    val artwork = artworkDeferred.await()
                    if (artwork != null) {
                        val artist = FirebaseRepository.getUserProfile(artwork.artistId)
                        val timeline = timelineDeferred.await()
                        _detailState.value = ArtworkDetailState.Success(artwork, artist, timeline)
                    } else {
                        _detailState.value = ArtworkDetailState.Error("Artwork not found")
                    }
                }
            } catch (e: Exception) {
                _detailState.value = ArtworkDetailState.Error(e.message ?: "Failed to fetch details")
            }
        }
    }

    fun addArtwork(artwork: Artwork, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = FirebaseRepository.saveArtwork(artwork)
            result.onSuccess { artworkId ->
                onComplete(true, artworkId)
            }.onFailure {
                onComplete(false, "")
            }
        }
    }

    fun addTimelineStep(artworkId: String, step: TimelineStep, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = FirebaseRepository.saveTimelineStep(artworkId, step)
            onComplete(true)
        }
    }
    fun refreshAllArtworks() {
        allArtworksLoading.value = true
        startAllArtworksListener()
    }
    fun resetState() {
        _currentArtistId.value = null
        allArtworksLoading.value = true
    }
    fun deleteArtwork(artworkId: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = FirebaseRepository.deleteArtwork(artworkId)
            onComplete(result.isSuccess)
        }
    }

    fun updateArtwork(artwork: Artwork, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = FirebaseRepository.updateArtwork(artwork)
            onComplete(result.isSuccess)
        }
    }
}

