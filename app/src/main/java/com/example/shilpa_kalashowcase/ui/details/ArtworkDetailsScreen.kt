package com.example.shilpa_kalashowcase.ui.details

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.shilpa_kalashowcase.model.TimelineStep
import com.example.shilpa_kalashowcase.ui.theme.ArtisanalAccent
import com.example.shilpa_kalashowcase.ui.theme.SerifFontFamily
import com.example.shilpa_kalashowcase.viewmodel.ArtworkDetailState
import com.example.shilpa_kalashowcase.viewmodel.ArtworkViewModel
import java.net.URLEncoder
import net.engawapg.lib.zoomable.rememberZoomState
import net.engawapg.lib.zoomable.zoomable

@Composable
fun ArtworkDetailsScreen(
    artworkId: String,
    viewModel: ArtworkViewModel,
    isArtist: Boolean = false,
    onBackClick: () -> Unit,
    onArtistClick: (String) -> Unit
) {
    val detailState by viewModel.detailState.collectAsState()
    val context = LocalContext.current
    var showJourneyDialog by remember { mutableStateOf(false) }

    LaunchedEffect(artworkId) {
        viewModel.fetchArtworkDetails(artworkId)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F2ED))) {
        when (val state = detailState) {
            is ArtworkDetailState.Loading -> ArtworkDetailSkeleton()

            is ArtworkDetailState.Success -> {
                val artwork = state.artwork
                val artist  = state.artist
                val timeline = state.timeline

                Column(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {

                        // ── Hero image with zoom ──────────────────────────────
                        Box {
                            val zoomState = rememberZoomState()
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(artwork.image)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = artwork.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(380.dp)
                                    .zoomable(zoomState),
                                contentScale = ContentScale.Crop,
                                placeholder = ColorPainter(Color(0xFFE0D8CE)),
                                error = ColorPainter(Color(0xFFE0D8CE))
                            )
                            Surface(
                                modifier = Modifier.padding(16.dp).align(Alignment.BottomStart),
                                shape = RoundedCornerShape(20.dp),
                                color = Color(0xFF1A1A1A)
                            ) {
                                Text(text = artwork.category.uppercase(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                            }
                            Surface(
                                modifier = Modifier.padding(16.dp).align(Alignment.BottomEnd).clickable { artist?.id?.let { onArtistClick(it) } },
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.9f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(ArtisanalAccent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                        Text(text = artist?.name?.take(1) ?: "A", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ArtisanalAccent)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(text = artist?.name ?: "Unknown", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1A1A1A))
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(24.dp)) {

                            Text(text = artwork.title, fontFamily = SerifFontFamily, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A), lineHeight = 40.sp)

                            Spacer(Modifier.height(16.dp))

                            if (artwork.description.isNotBlank()) {
                                Text(text = artwork.description, fontSize = 15.sp, color = Color(0xFF555555), lineHeight = 24.sp, fontStyle = FontStyle.Italic)
                                Spacer(Modifier.height(28.dp))
                            }

                            HorizontalDivider(color = Color(0xFFE0D8CE))
                            Spacer(Modifier.height(28.dp))

                            // ── Metadata grid ─────────────────────────────────
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                MetadataCell(label = "MATERIAL", value = artwork.materials.ifBlank { "N/A" }, modifier = Modifier.weight(1f))
                                MetadataCell(label = "CATEGORY", value = artwork.category.ifBlank { "N/A" }, modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(20.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                MetadataCell(label = "ARTIST EXP.", value = if (artist?.experience.isNullOrBlank()) "N/A" else "${artist?.experience} yrs", modifier = Modifier.weight(1f))
                                MetadataCell(label = "ID REF", value = artwork.id.take(8).uppercase(), modifier = Modifier.weight(1f))
                            }

                            Spacer(Modifier.height(28.dp))
                            HorizontalDivider(color = Color(0xFFE0D8CE))
                            Spacer(Modifier.height(28.dp))
                            Spacer(Modifier.height(28.dp))
                            HorizontalDivider(color = Color(0xFFE0D8CE))
                            Spacer(Modifier.height(28.dp))
// ── Additional Views ──────────────────────────────────────────────────────
                            if (artwork.materialsUsed.isNotEmpty()) {
                                Text(
                                    "ADDITIONAL VIEWS",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Gray,
                                    letterSpacing = 1.sp
                                )
                                Spacer(Modifier.height(12.dp))
                                artwork.materialsUsed.forEachIndexed { index, url ->
                                    if (url.isNotBlank()) {
                                        val zoomState = rememberZoomState()
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(url)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = "Additional view ${index + 1}",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(250.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .zoomable(zoomState),
                                            contentScale = ContentScale.Crop,
                                            placeholder = ColorPainter(Color(0xFFE0D8CE)),
                                            error = ColorPainter(Color(0xFFE0D8CE))
                                        )
                                        Spacer(Modifier.height(12.dp))
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                            }
// ── Heritage Story ────────────────────────────────────────────────────────
                            // ── Heritage Story ────────────────────────────────
                            if (artwork.heritageStory.isNotBlank() || artwork.carvingStyle.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF1A1A1A), modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(24.dp)) {
                                        Text("Heritage Story", fontFamily = SerifFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        if (artwork.carvingStyle.isNotBlank()) {
                                            Spacer(Modifier.height(8.dp))
                                            Surface(shape = RoundedCornerShape(20.dp), color = ArtisanalAccent.copy(alpha = 0.3f)) {
                                                Text(artwork.carvingStyle, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White, letterSpacing = 1.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                                            }
                                        }
                                        if (artwork.heritageStory.isNotBlank()) {
                                            Spacer(Modifier.height(16.dp))
                                            Text(artwork.heritageStory, fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f), lineHeight = 22.sp)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(28.dp))
                            }

                            // ── Crafting Journey button ───────────────────────
                            OutlinedButton(
                                onClick = { showJourneyDialog = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0C8BE)),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFF1A1A1A))
                            ) {
                                Text("⏱  CRAFTING JOURNEY", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            }

                            if (!isArtist) Spacer(Modifier.height(100.dp))
                        }
                    }

                    // ── Bottom bar ────────────────────────────────────────────
                    if (!isArtist) {
                        Surface(modifier = Modifier.fillMaxWidth(), color = Color.White, shadowElevation = 8.dp) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("RESERVE VALUE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
                                    Text(
                                        text = if (artwork.price > 0) "₹${"%,.2f".format(artwork.price)}" else "On Request",
                                        fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = SerifFontFamily, color = Color(0xFF1A1A1A)
                                    )
                                }
                                Button(
                                    onClick = {
                                        artist?.whatsappNumber?.let { number ->
                                            val message = "Hi ${artist.name}, I am interested in your artwork '${artwork.title}' (Product ID: ${artwork.id.take(8).uppercase()}). Please share more details."
                                            val url = "https://wa.me/$number?text=${URLEncoder.encode(message, "UTF-8")}"
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A)),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("💬  INQUIRE OWNER", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                                }
                            }
                        }
                    }
                }

                if (showJourneyDialog) {
                    CraftingJourneyDialog(timeline = timeline, artworkTitle = artwork.title, onDismiss = { showJourneyDialog = false })
                }
            }

            is ArtworkDetailState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${state.message}", color = Color.Red)
                }
            }
        }

        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(16.dp).size(44.dp).background(Color.White.copy(alpha = 0.85f), CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1A1A1A))
        }
    }
}

@Composable
fun MetadataCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A), fontFamily = SerifFontFamily)
    }
}

@Composable
fun CraftingJourneyDialog(timeline: List<TimelineStep>, artworkTitle: String, onDismiss: () -> Unit) {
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
                        Text(artworkTitle, fontSize = 13.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = Color(0xFF1A1A1A)) }
                }

                Spacer(Modifier.height(28.dp))

                if (timeline.isEmpty()) {
                    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🎨", fontSize = 48.sp)
                            Spacer(Modifier.height(16.dp))
                            Text("No Process Journey Yet", fontFamily = SerifFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                            Spacer(Modifier.height(8.dp))
                            Text("The artist hasn't documented the creation process for this artwork yet.", fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center, lineHeight = 20.sp)
                        }
                    }
                } else {
                    timeline.forEachIndexed { index, step ->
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
                        if (index < timeline.size - 1) {
                            Box(modifier = Modifier.padding(start = 28.dp).width(2.dp).height(24.dp).background(Color.LightGray))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MetadataRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = Color.Gray, fontSize = 14.sp)
        Text(text = value, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ArtworkDetailSkeleton() {
    val shimmerColors = listOf(Color.LightGray.copy(alpha = 0.6f), Color.LightGray.copy(alpha = 0.2f), Color.LightGray.copy(alpha = 0.6f))
    val transition = rememberInfiniteTransition(label = "")
    val translateAnim = transition.animateFloat(initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(animation = tween(durationMillis = 1200, easing = LinearEasing), repeatMode = RepeatMode.Restart), label = "")
    val brush = Brush.linearGradient(colors = shimmerColors, start = Offset.Zero, end = Offset(x = translateAnim.value, y = translateAnim.value))
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().height(380.dp).background(brush))
        Column(modifier = Modifier.padding(24.dp)) {
            Box(modifier = Modifier.width(240.dp).height(40.dp).background(brush))
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth().height(60.dp).background(brush))
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1f).height(50.dp).background(brush))
                Box(modifier = Modifier.weight(1f).height(50.dp).background(brush))
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(modifier = Modifier.weight(1f).height(50.dp).background(brush))
                Box(modifier = Modifier.weight(1f).height(50.dp).background(brush))
            }
            Spacer(Modifier.height(28.dp))
            Box(modifier = Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).background(brush))
        }
    }
}