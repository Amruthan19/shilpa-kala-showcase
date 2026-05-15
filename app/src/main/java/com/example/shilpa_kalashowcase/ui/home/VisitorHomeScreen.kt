package com.example.shilpa_kalashowcase.ui.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.shilpa_kalashowcase.model.Artwork
import com.example.shilpa_kalashowcase.model.TimelineStep
import com.example.shilpa_kalashowcase.model.UserProfile
import com.example.shilpa_kalashowcase.repository.FirebaseRepository
import com.example.shilpa_kalashowcase.ui.theme.ArtisanalAccent
import com.example.shilpa_kalashowcase.ui.theme.SerifFontFamily
import com.example.shilpa_kalashowcase.viewmodel.AuthState
import com.example.shilpa_kalashowcase.viewmodel.AuthViewModel
import com.example.shilpa_kalashowcase.viewmodel.ArtworkViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitorHomeScreen(
    artworkViewModel: ArtworkViewModel,
    authViewModel: AuthViewModel,
    onArtworkClick: (String) -> Unit
) {
    val allArtworks by artworkViewModel.allArtworks.collectAsState()
    val isLoading by artworkViewModel.allArtworksLoading.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val user = (authState as? AuthState.Authenticated)?.user

    val artistsMap = remember { mutableStateMapOf<String, UserProfile?>() }
    val categories = listOf("All", "Stone", "Wood", "Traditional", "Modern", "Textile", "Ceramic", "Mixed Media")
    var selectedCategory by remember { mutableStateOf("All") }
    var showProfileDialog by remember { mutableStateOf(false) }
    var selectedArtworkForProcess by remember { mutableStateOf<Artwork?>(null) }
    var processSteps by remember { mutableStateOf<List<TimelineStep>>(emptyList()) }
    var processLoading by remember { mutableStateOf(false) }
    var processError by remember { mutableStateOf(false) }

    // Pull to refresh state
    var isRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        artworkViewModel.refreshAllArtworks()
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            artworkViewModel.refreshAllArtworks()
            delay(1500)
            isRefreshing = false
        }
    }

    LaunchedEffect(allArtworks) {
        artworkViewModel.allArtworksLoading.value = false
        allArtworks.map { it.artistId }.distinct().forEach { id ->
            if (!artistsMap.containsKey(id)) {
                artistsMap[id] = FirebaseRepository.getUserProfile(id)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    // Animated title shimmer
                    val infiniteTransition = rememberInfiniteTransition(label = "title")
                    val titleAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.7f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(2000, easing = EaseInOut),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "titleAlpha"
                    )
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = Color(0xFF1A1A1A))) { append("Shilpa") }
                            withStyle(SpanStyle(color = ArtisanalAccent.copy(alpha = titleAlpha), fontStyle = FontStyle.Italic)) { append("Studio") }
                        },
                        fontFamily = SerifFontFamily,
                        fontSize = 24.sp
                    )
                },
                navigationIcon = {
                    // Scale animation on profile icon
                    val scale by animateFloatAsState(
                        targetValue = if (showProfileDialog) 1.2f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "profileScale"
                    )
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = ArtisanalAccent,
                            modifier = Modifier.size(32.dp).scale(scale)
                        )
                    }
                },
                actions = {
                    // Refresh button with rotation animation
                    val rotation by animateFloatAsState(
                        targetValue = if (isRefreshing) 360f else 0f,
                        animationSpec = tween(1000),
                        label = "refreshRotation"
                    )
                    IconButton(onClick = { isRefreshing = true }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = ArtisanalAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(onClick = { authViewModel.signOut() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = Color(0xFFD32F2F))
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Pull to refresh indicator
            AnimatedVisibility(
                visible = isRefreshing,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = ArtisanalAccent, strokeWidth = 2.dp)
                        Text("Refreshing gallery...", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            // Category chips with animated selection
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                itemsIndexed(categories) { _, category ->
                    val isSelected = selectedCategory == category
                    val chipScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.05f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "chipScale"
                    )
                    val chipElevation by animateDpAsState(
                        targetValue = if (isSelected) 4.dp else 0.dp,
                        animationSpec = tween(200),
                        label = "chipElevation"
                    )
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        modifier = Modifier.scale(chipScale),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF1A1A1A),
                            selectedLabelColor = Color.White,
                            labelColor = Color.Gray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.LightGray,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            val filteredArtworks = if (selectedCategory == "All") allArtworks
            else allArtworks.filter { it.category == selectedCategory }

            when {
                isLoading -> {
                    // Animated loading with pulsing cards
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val infiniteTransition = rememberInfiniteTransition(label = "loading")
                            val loadingScale by infiniteTransition.animateFloat(
                                initialValue = 0.8f,
                                targetValue = 1.1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(800, easing = EaseInOut),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "loadingScale"
                            )
                            CircularProgressIndicator(
                                color = ArtisanalAccent,
                                modifier = Modifier.size(48.dp).scale(loadingScale),
                                strokeWidth = 3.dp
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Loading Gallery...",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                fontFamily = SerifFontFamily
                            )
                        }
                    }
                }

                filteredArtworks.isEmpty() -> {
                    // Animated empty state
                    val emptyVisible = remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay(100)
                        emptyVisible.value = true
                    }
                    AnimatedVisibility(
                        visible = emptyVisible.value,
                        enter = fadeIn(tween(500)) + slideInVertically { it / 2 }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🎨", fontSize = 64.sp)
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    "No artworks found",
                                    fontFamily = SerifFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1A1A)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Try a different category",
                                    fontSize = 14.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                }

                else -> {
                    // Staggered fade + slide up for grid items
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(filteredArtworks) { index, artwork ->
                            // Staggered animation — each card delays by index
                            val itemVisible = remember { mutableStateOf(false) }
                            LaunchedEffect(artwork.id) {
                                delay((index * 80L).coerceAtMost(400L))
                                itemVisible.value = true
                            }
                            AnimatedVisibility(
                                visible = itemVisible.value,
                                enter = fadeIn(tween(400)) + slideInVertically(
                                    initialOffsetY = { it / 2 },
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            ) {
                                ArtworkCard(
                                    artwork = artwork,
                                    artist = artistsMap[artwork.artistId],
                                    onClick = { onArtworkClick(artwork.id) },
                                    onProcessClick = {
                                        selectedArtworkForProcess = artwork
                                        processSteps = emptyList()
                                        processError = false
                                        processLoading = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog && user != null) {
        CollectorProfileDialog(
            user = user,
            onDismiss = { showProfileDialog = false },
            onSave = { updatedName ->
                authViewModel.updateProfile(user.copy(name = updatedName))
                showProfileDialog = false
            }
        )
    }

    if (selectedArtworkForProcess != null) {
        LaunchedEffect(selectedArtworkForProcess) {
            processLoading = true
            processError = false
            val steps = FirebaseRepository.getTimelineSteps(selectedArtworkForProcess!!.id)
            processSteps = steps
            processError = steps.isEmpty()
            processLoading = false
        }

        ProcessJourneyViewDialog(
            artwork = selectedArtworkForProcess!!,
            steps = processSteps,
            isLoading = processLoading,
            hasError = processError,
            onDismiss = { selectedArtworkForProcess = null }
        )
    }
}

// ─── Collector Profile Dialog ─────────────────────────────────────────────────
@Composable
fun CollectorProfileDialog(
    user: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var editName by remember { mutableStateOf(user.name) }
    var isEditing by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(24.dp).clip(RoundedCornerShape(24.dp)),
            color = Color(0xFFF5F0EA)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("My Profile", fontFamily = SerifFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = Color(0xFF1A1A1A)) }
                }

                Spacer(Modifier.height(20.dp))

                // Animated avatar scale on appear
                val avatarScale by animateFloatAsState(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    label = "avatarScale"
                )
                Box(
                    modifier = Modifier.size(72.dp).scale(avatarScale).clip(CircleShape).background(ArtisanalAccent.copy(alpha = 0.15f)).align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(56.dp), tint = ArtisanalAccent)
                }

                Spacer(Modifier.height(20.dp))

                Text("NAME", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(8.dp))
                AnimatedContent(targetState = isEditing, label = "nameField") { editing ->
                    if (editing) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color.White,
                                focusedContainerColor = Color.White,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = ArtisanalAccent
                            )
                        )
                    } else {
                        Text(user.name, fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1A1A1A))
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text("EMAIL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(8.dp))
                Text(user.email, fontSize = 15.sp, color = Color(0xFF1A1A1A))

                Spacer(Modifier.height(16.dp))
                Text("ROLE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(8.dp))
                Text(user.role, fontSize = 15.sp, color = ArtisanalAccent, fontWeight = FontWeight.SemiBold)

                Spacer(Modifier.height(28.dp))

                AnimatedContent(targetState = isEditing, label = "buttons") { editing ->
                    if (editing) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { isEditing = false; editName = user.name }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
                            Button(onClick = { onSave(editName) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A))) { Text("Save") }
                        }
                    } else {
                        Button(onClick = { isEditing = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A))) { Text("Edit Profile") }
                    }
                }
            }
        }
    }
}

// ─── Process Journey View Dialog ──────────────────────────────────────────────
@Composable
fun ProcessJourneyViewDialog(
    artwork: Artwork,
    steps: List<TimelineStep>,
    isLoading: Boolean,
    hasError: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(top = 40.dp).clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            color = Color(0xFFF5F0EA)
        ) {
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("The\nProcess\nJourney", fontFamily = SerifFontFamily, fontSize = 28.sp, color = Color(0xFF1A1A1A), lineHeight = 32.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(artwork.title, fontSize = 13.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = Color(0xFF1A1A1A)) }
                }

                Spacer(Modifier.height(28.dp))

                when {
                    isLoading -> {
                        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = ArtisanalAccent)
                        }
                    }
                    hasError -> {
                        // Animated error state
                        val errorVisible = remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { delay(100); errorVisible.value = true }
                        AnimatedVisibility(visible = errorVisible.value, enter = fadeIn(tween(500)) + scaleIn(initialScale = 0.8f)) {
                            Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🎨", fontSize = 48.sp)
                                    Spacer(Modifier.height(16.dp))
                                    Text("No Process Journey Yet", fontFamily = SerifFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                                    Spacer(Modifier.height(8.dp))
                                    Text("The artist hasn't documented the creation process for this artwork yet.", fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center, lineHeight = 20.sp)
                                }
                            }
                        }
                    }
                    else -> {
                        steps.forEachIndexed { index, step ->
                            // Staggered step cards
                            val stepVisible = remember { mutableStateOf(false) }
                            LaunchedEffect(step.id) {
                                delay(index * 150L)
                                stepVisible.value = true
                            }
                            AnimatedVisibility(
                                visible = stepVisible.value,
                                enter = fadeIn(tween(400)) + slideInHorizontally(initialOffsetX = { it / 2 })
                            ) {
                                Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1A1A1A)), contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = when (index + 1) { 1 -> "I"; 2 -> "II"; 3 -> "III"; 4 -> "IV"; 5 -> "V"; else -> (index + 1).toString() },
                                                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Text(text = step.description.substringBefore(":").ifBlank { "Step ${index + 1}" }, fontFamily = SerifFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1A1A1A))
                                        }

                                        if (step.image.isNotBlank()) {
                                            Spacer(Modifier.height(16.dp))
                                            AsyncImage(
                                                model = ImageRequest.Builder(LocalContext.current).data(step.image).crossfade(true).build(),
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)),
                                                contentScale = ContentScale.Crop,
                                                placeholder = ColorPainter(Color(0xFFE0D8CE)),
                                                error = ColorPainter(Color(0xFFE0D8CE))
                                            )
                                        }

                                        val desc = step.description.substringAfter(":").trim()
                                        if (desc.isNotBlank()) {
                                            Spacer(Modifier.height(12.dp))
                                            Text(text = desc, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 22.sp)
                                        }
                                    }
                                }
                            }

                            if (index < steps.size - 1) {
                                Box(modifier = Modifier.padding(start = 28.dp).width(2.dp).height(24.dp).background(Color.LightGray))
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ─── Artwork Card with press animation ───────────────────────────────────────
@Composable
fun ArtworkCard(
    artwork: Artwork,
    artist: UserProfile?,
    onClick: () -> Unit,
    onProcessClick: () -> Unit = {}
) {
    var isPressed by remember { mutableStateOf(false) }
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cardScale"
    )
    val cardElevation by animateDpAsState(
        targetValue = if (isPressed) 0.dp else 4.dp,
        animationSpec = tween(150),
        label = "cardElevation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale),
        elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(artwork.image)
                    .crossfade(true)
                    .build(),
                contentDescription = artwork.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .clickable {
                        isPressed = true
                        onClick()
                    },
                contentScale = ContentScale.Crop,
                placeholder = ColorPainter(Color(0xFFE0D8CE)),
                error = ColorPainter(Color(0xFFE0D8CE))
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = artwork.title, style = MaterialTheme.typography.titleMedium, fontFamily = SerifFontFamily, maxLines = 1, color = Color(0xFF1A1A1A))
                Text(text = "by ${artist?.name ?: "Unknown Artist"}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Spacer(Modifier.height(8.dp))

                // Process button with pulse animation
                val infiniteTransition = rememberInfiniteTransition(label = "processPulse")
                val buttonAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.7f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1500, easing = EaseInOut),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "buttonAlpha"
                )
                OutlinedButton(
                    onClick = onProcessClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    border = BorderStroke(1.dp, ArtisanalAccent.copy(alpha = buttonAlpha)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtisanalAccent)
                ) {
                    Text("Process", fontSize = 11.sp)
                }
            }
        }
    }
}