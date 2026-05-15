package com.example.shilpa_kalashowcase.ui.artist

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.shilpa_kalashowcase.model.Artwork
import com.example.shilpa_kalashowcase.model.TimelineStep
import com.example.shilpa_kalashowcase.model.UserProfile
import com.example.shilpa_kalashowcase.ui.theme.ArtisanalAccent
import com.example.shilpa_kalashowcase.ui.theme.SerifFontFamily
import com.example.shilpa_kalashowcase.viewmodel.AuthState
import com.example.shilpa_kalashowcase.viewmodel.AuthViewModel
import com.example.shilpa_kalashowcase.viewmodel.ArtworkViewModel

private data class DraftStep(
    val id: Int,
    val title: String = "",
    val description: String = "",
    val imageUrl: String = ""
)

private fun romanNumeral(n: Int): String = when (n) {
    1 -> "I"; 2 -> "II"; 3 -> "III"; 4 -> "IV"; 5 -> "V"
    6 -> "VI"; 7 -> "VII"; 8 -> "VIII"; 9 -> "IX"; 10 -> "X"
    else -> n.toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDashboardScreen(
    authViewModel: AuthViewModel,
    artworkViewModel: ArtworkViewModel,
    onArtworkClick: (String) -> Unit
) {
    val context = LocalContext.current
    val authState by authViewModel.authState.collectAsState()
    val myArtworks by artworkViewModel.artistArtworks.collectAsState()
    val user = (authState as? AuthState.Authenticated)?.user

    var showPublishDialog     by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var artworkToEdit         by remember { mutableStateOf<Artwork?>(null) }
    var artworkToDelete       by remember { mutableStateOf<Artwork?>(null) }

    LaunchedEffect(user?.id) {
        user?.id?.let { artworkViewModel.setArtistId(it) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = Color(0xFF1A1A1A))) { append("Shilpa") }
                            withStyle(SpanStyle(color = ArtisanalAccent, fontStyle = FontStyle.Italic)) { append("Studio") }
                        },
                        fontFamily = SerifFontFamily,
                        fontSize = 24.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { showEditProfileDialog = true }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = ArtisanalAccent, modifier = Modifier.size(32.dp))
                    }
                },
                actions = {
                    IconButton(onClick = { authViewModel.signOut() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = Color(0xFFD32F2F))
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showPublishDialog = true },
                containerColor = Color(0xFF1A1A1A),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, "Publish")
                Spacer(Modifier.width(8.dp))
                Text("New Collection")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            ArtistStatsSection(user, myArtworks.size) { showEditProfileDialog = true }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .clickable { user?.id?.let { onArtworkClick("portfolio_$it") } },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("My Portfolio", fontFamily = SerifFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                        Text("${myArtworks.size} works published", fontSize = 13.sp, color = Color.Gray)
                    }
                    Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = ArtisanalAccent)
                }
            }

            Text("My Works", style = MaterialTheme.typography.titleLarge, fontFamily = SerifFontFamily, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myArtworks) { artwork ->
                    ArtistArtworkCard(
                        artwork = artwork,
                        onClick = { onArtworkClick(artwork.id) },
                        onEditClick = { artworkToEdit = artwork },
                        onDeleteClick = { artworkToDelete = artwork }
                    )
                }
            }
        }
    }

    if (showPublishDialog) {
        PublishArtworkDialog(
            artistId = user?.id ?: "",
            onDismiss = { showPublishDialog = false },
            onConfirm = { artwork, timelineSteps ->
                artworkViewModel.addArtwork(artwork) { success, artworkId ->
                    if (success && artworkId.isNotEmpty()) {
                        timelineSteps.forEach { step ->
                            artworkViewModel.addTimelineStep(artworkId, step.copy(artworkId = artworkId)) { }
                        }
                    }
                    showPublishDialog = false
                }
            }
        )
    }

    if (showEditProfileDialog && user != null) {
        EditProfileDialog(
            user = user,
            onDismiss = { showEditProfileDialog = false },
            onConfirm = { updatedUser ->
                authViewModel.updateProfile(updatedUser)
                showEditProfileDialog = false
            }
        )
    }

    artworkToDelete?.let { artwork ->
        AlertDialog(
            onDismissRequest = { artworkToDelete = null },
            title = { Text("Delete Artwork", fontFamily = SerifFontFamily, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete \"${artwork.title}\"? This cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        artworkViewModel.deleteArtwork(artwork.id) { success ->
                            if (success) artworkToDelete = null
                            else Toast.makeText(context, "Failed to delete.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { artworkToDelete = null }) { Text("Cancel") } }
        )
    }

    artworkToEdit?.let { artwork ->
        EditArtworkDialog(
            artwork = artwork,
            onDismiss = { artworkToEdit = null },
            onConfirm = { updatedArtwork ->
                artworkViewModel.updateArtwork(updatedArtwork) { success ->
                    if (success) artworkToEdit = null
                    else Toast.makeText(context, "Failed to update.", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishArtworkDialog(
    artistId: String,
    onDismiss: () -> Unit,
    onConfirm: (Artwork, List<TimelineStep>) -> Unit
) {
    var title            by remember { mutableStateOf("") }
    var category         by remember { mutableStateOf("Stone") }
    var imageUrl         by remember { mutableStateOf("") }
    var additionalViews  by remember { mutableStateOf("") }
    var materials        by remember { mutableStateOf("") }
    var price            by remember { mutableStateOf("") }
    var description      by remember { mutableStateOf("") }
    var carvingStyle     by remember { mutableStateOf("") }
    var heritageStory    by remember { mutableStateOf("") }
    var isSaving         by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }

    var steps by remember {
        mutableStateOf(listOf(DraftStep(id = 1, title = "Raw Stone Selection")))
    }

    val categories = listOf("Stone", "Wood", "Traditional", "Modern", "Textile", "Ceramic", "Mixed Media")
    val isPublishEnabled = !isSaving && title.isNotBlank() && imageUrl.isNotBlank()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(top = 40.dp).clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            color = Color(0xFFF5F0EA)
        ) {
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Publish Artwork", fontFamily = SerifFontFamily, fontSize = 28.sp, color = Color(0xFF1A1A1A))
                        Spacer(Modifier.height(4.dp))
                        Text("Enter details to exhibit your new creation.", fontSize = 13.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = Color(0xFF1A1A1A)) }
                }

                Spacer(Modifier.height(28.dp))

                Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        CustomLabel("ARTWORK TITLE")
                        CustomTextField(value = title, onValueChange = { title = it }, placeholder = "e.g. Celestial Nandi")

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("CATEGORY")
                        ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = !categoryExpanded }) {
                            OutlinedTextField(
                                value = category, onValueChange = {}, readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF9F9F9), focusedContainerColor = Color(0xFFF9F9F9), unfocusedBorderColor = Color.Transparent, focusedBorderColor = ArtisanalAccent)
                            )
                            ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }, modifier = Modifier.background(Color.White)) {
                                categories.forEach { option ->
                                    DropdownMenuItem(text = { Text(option, fontSize = 14.sp, color = Color(0xFF1A1A1A)) }, onClick = { category = option; categoryExpanded = false })
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("IMAGE RESOURCE URL")
                        CustomTextField(value = imageUrl, onValueChange = { imageUrl = it }, placeholder = "Main exhibition image")

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("ADDITIONAL VIEWS (URLS SEPARATED BY COMMA)")
                        CustomTextField(value = additionalViews, onValueChange = { additionalViews = it }, placeholder = "e.g. url1, url2")

                        Spacer(Modifier.height(20.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                CustomLabel("MATERIAL")
                                CustomTextField(value = materials, onValueChange = { materials = it }, placeholder = "e.g. Granite")
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                CustomLabel("PRICE / REQUEST")
                                CustomTextField(value = price, onValueChange = { price = it }, placeholder = "e.g. 50000")
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("DESCRIPTION")
                        CustomTextField(value = description, onValueChange = { description = it }, placeholder = "Describe your artwork...", minLines = 3)

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("CARVING STYLE (e.g. Hoysala, Tanjore)")
                        CustomTextField(value = carvingStyle, onValueChange = { carvingStyle = it }, placeholder = "e.g. Hoysala Traditional")

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("HERITAGE STORY")
                        CustomTextField(value = heritageStory, onValueChange = { heritageStory = it }, placeholder = "Share the history and significance of this carving style...", minLines = 4)
                    }
                }

                Spacer(Modifier.height(36.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Text(text = "The\nProcess\nJourney", fontFamily = SerifFontFamily, fontSize = 28.sp, color = Color(0xFF1A1A1A), lineHeight = 32.sp)
                    Text(text = "DOCUMENTING\nHERITAGE STEP-BY-\nSTEP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ArtisanalAccent, letterSpacing = 0.8.sp, textAlign = TextAlign.End, lineHeight = 14.sp)
                }

                Spacer(Modifier.height(20.dp))

                steps.forEachIndexed { index, step ->
                    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1A1A1A)), contentAlignment = Alignment.Center) {
                                    Text(text = romanNumeral(index + 1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                OutlinedTextField(
                                    value = step.title,
                                    onValueChange = { updated -> steps = steps.toMutableList().also { it[index] = step.copy(title = updated) } },
                                    placeholder = { Text("e.g. Raw Stone Selection", color = Color.LightGray, fontSize = 15.sp, fontFamily = SerifFontFamily) },
                                    modifier = Modifier.weight(1f), singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(fontFamily = SerifFontFamily, fontSize = 16.sp, color = Color(0xFF1A1A1A)),
                                    colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent, unfocusedBorderColor = Color.Transparent, focusedBorderColor = ArtisanalAccent)
                                )
                                if (steps.size > 1) {
                                    IconButton(onClick = { steps = steps.toMutableList().also { it.removeAt(index) } }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove step", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            CustomLabel("PROCESS DESCRIPTION")
                            CustomTextField(
                                value = step.description,
                                onValueChange = { updated -> steps = steps.toMutableList().also { it[index] = step.copy(description = updated) } },
                                placeholder = "What happens during ${step.title.ifBlank { "this stage" }}?", minLines = 3
                            )

                            Spacer(Modifier.height(16.dp))

                            CustomLabel("STAGE IMAGE URL")
                            CustomTextField(
                                value = step.imageUrl,
                                onValueChange = { updated -> steps = steps.toMutableList().also { it[index] = step.copy(imageUrl = updated) } },
                                placeholder = "URL of the work in progress"
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                OutlinedButton(
                    onClick = {
                        val nextId = (steps.maxOfOrNull { it.id } ?: 0) + 1
                        steps = steps + DraftStep(id = nextId)
                    },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ArtisanalAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArtisanalAccent)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Process Step", fontSize = 14.sp)
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (!isPublishEnabled) return@Button
                        isSaving = true
                        val artwork = Artwork(
                            title         = title,
                            category      = category,
                            image         = imageUrl,
                            materials     = materials,
                            materialsUsed = additionalViews.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                            price         = price.replace("₹", "").replace(",", "").trim().toDoubleOrNull() ?: 0.0,
                            description   = description,
                            artistId      = artistId,
                            heritageStory = heritageStory,
                            carvingStyle  = carvingStyle
                        )
                        val timelineSteps = steps.mapIndexed { index, draft ->
                            TimelineStep(artworkId = artwork.id, description = "${draft.title}: ${draft.description}", image = draft.imageUrl, order = index + 1)
                        }
                        onConfirm(artwork, timelineSteps)
                        isSaving = false
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A)),
                    enabled = isPublishEnabled
                ) {
                    if (isSaving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    else Text("Publish to Studio", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditArtworkDialog(
    artwork: Artwork,
    onDismiss: () -> Unit,
    onConfirm: (Artwork) -> Unit
) {
    var title            by remember { mutableStateOf(artwork.title) }
    var category         by remember { mutableStateOf(artwork.category) }
    var imageUrl         by remember { mutableStateOf(artwork.image) }
    var materials        by remember { mutableStateOf(artwork.materials) }
    var price            by remember { mutableStateOf(if (artwork.price > 0) artwork.price.toString() else "") }
    var description      by remember { mutableStateOf(artwork.description) }
    var carvingStyle     by remember { mutableStateOf(artwork.carvingStyle) }
    var heritageStory    by remember { mutableStateOf(artwork.heritageStory) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val categories = listOf("Stone", "Wood", "Traditional", "Modern", "Textile", "Ceramic", "Mixed Media")

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(top = 40.dp).clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
            color = Color(0xFFF5F0EA)
        ) {
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)) {

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Edit Artwork", fontFamily = SerifFontFamily, fontSize = 28.sp, color = Color(0xFF1A1A1A))
                        Spacer(Modifier.height(4.dp))
                        Text("Update your artwork details.", fontSize = 13.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = Color(0xFF1A1A1A)) }
                }

                Spacer(Modifier.height(28.dp))

                Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        CustomLabel("ARTWORK TITLE")
                        CustomTextField(value = title, onValueChange = { title = it }, placeholder = "e.g. Celestial Nandi")

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("CATEGORY")
                        ExposedDropdownMenuBox(expanded = categoryExpanded, onExpandedChange = { categoryExpanded = !categoryExpanded }) {
                            OutlinedTextField(
                                value = category, onValueChange = {}, readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF9F9F9), focusedContainerColor = Color(0xFFF9F9F9), unfocusedBorderColor = Color.Transparent, focusedBorderColor = ArtisanalAccent)
                            )
                            ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }, modifier = Modifier.background(Color.White)) {
                                categories.forEach { option ->
                                    DropdownMenuItem(text = { Text(option, fontSize = 14.sp) }, onClick = { category = option; categoryExpanded = false })
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("IMAGE URL")
                        CustomTextField(value = imageUrl, onValueChange = { imageUrl = it }, placeholder = "Main exhibition image")

                        Spacer(Modifier.height(20.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                CustomLabel("MATERIAL")
                                CustomTextField(value = materials, onValueChange = { materials = it }, placeholder = "e.g. Granite")
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                CustomLabel("PRICE")
                                CustomTextField(value = price, onValueChange = { price = it }, placeholder = "e.g. 50000")
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("DESCRIPTION")
                        CustomTextField(value = description, onValueChange = { description = it }, placeholder = "Describe your artwork...", minLines = 3)

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("CARVING STYLE")
                        CustomTextField(value = carvingStyle, onValueChange = { carvingStyle = it }, placeholder = "e.g. Hoysala Traditional")

                        Spacer(Modifier.height(20.dp))

                        CustomLabel("HERITAGE STORY")
                        CustomTextField(value = heritageStory, onValueChange = { heritageStory = it }, placeholder = "Share the history...", minLines = 4)
                    }
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        onConfirm(artwork.copy(
                            title         = title,
                            category      = category,
                            image         = imageUrl,
                            materials     = materials,
                            price         = price.replace("₹", "").replace(",", "").trim().toDoubleOrNull() ?: 0.0,
                            description   = description,
                            carvingStyle  = carvingStyle,
                            heritageStory = heritageStory
                        ))
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A)),
                    enabled = title.isNotBlank() && imageUrl.isNotBlank()
                ) {
                    Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun CustomLabel(text: String) {
    Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray, letterSpacing = 0.5.sp, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
fun CustomTextField(value: String, onValueChange: (String) -> Unit, placeholder: String, minLines: Int = 1) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), minLines = minLines,
        colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color(0xFFF9F9F9), focusedContainerColor = Color(0xFFF9F9F9), unfocusedBorderColor = Color.Transparent, focusedBorderColor = ArtisanalAccent)
    )
}

@Composable
fun ArtistStatsSection(user: UserProfile?, totalWorks: Int, onEditClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = user?.name ?: "Artist", fontFamily = SerifFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onEditClick) { Icon(Icons.Default.Edit, "Edit", modifier = Modifier.size(16.dp), tint = ArtisanalAccent) }
            }
            Text(text = "${user?.specialization} • ${user?.experience} yrs exp", fontSize = 12.sp, color = Color.Gray)
        }
        Card(shape = CircleShape, colors = CardDefaults.cardColors(containerColor = ArtisanalAccent.copy(alpha = 0.1f))) {
            Text(text = "$totalWorks Works", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ArtisanalAccent)
        }
    }
}

@Composable
fun ArtistArtworkCard(artwork: Artwork, onClick: () -> Unit, onEditClick: () -> Unit, onDeleteClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF5F2ED)).clickable { onClick() }, contentAlignment = Alignment.Center) {
                Text(text = artwork.category.take(1), fontWeight = FontWeight.Bold, color = ArtisanalAccent, fontSize = 20.sp)
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f).clickable { onClick() }) {
                Text(text = artwork.title, style = MaterialTheme.typography.titleMedium, fontFamily = SerifFontFamily, color = Color(0xFF1A1A1A))
                Text(text = artwork.category, fontSize = 12.sp, color = Color.Gray)
            }
            IconButton(onClick = onEditClick) { Icon(Icons.Default.Edit, contentDescription = "Edit", tint = ArtisanalAccent, modifier = Modifier.size(20.dp)) }
            IconButton(onClick = onDeleteClick) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFD32F2F), modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
fun EditProfileDialog(user: UserProfile, onDismiss: () -> Unit, onConfirm: (UserProfile) -> Unit) {
    var exp      by remember { mutableStateOf(user.experience) }
    var whatsapp by remember { mutableStateOf(user.whatsappNumber) }
    var spec     by remember { mutableStateOf(user.specialization) }
    var name     by remember { mutableStateOf(user.name) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxWidth().padding(24.dp).clip(RoundedCornerShape(24.dp)), color = Color(0xFFF5F0EA)) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("My Profile", fontFamily = SerifFontFamily, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close", tint = Color(0xFF1A1A1A)) }
                }
                Spacer(Modifier.height(20.dp))
                Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(ArtisanalAccent.copy(alpha = 0.15f)).align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(56.dp), tint = ArtisanalAccent)
                }
                Spacer(Modifier.height(20.dp))
                CustomLabel("EMAIL")
                Text(user.email, fontSize = 15.sp, color = Color(0xFF1A1A1A))
                Spacer(Modifier.height(16.dp))
                CustomLabel("ROLE")
                Text(user.role, fontSize = 15.sp, color = ArtisanalAccent, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(20.dp))
                CustomLabel("NAME")
                CustomTextField(value = name, onValueChange = { name = it }, placeholder = "Your name")
                Spacer(Modifier.height(12.dp))
                CustomLabel("SPECIALIZATION")
                CustomTextField(value = spec, onValueChange = { spec = it }, placeholder = "e.g. Sculpture")
                Spacer(Modifier.height(12.dp))
                CustomLabel("YEARS OF EXPERIENCE")
                CustomTextField(value = exp, onValueChange = { exp = it }, placeholder = "e.g. 10")
                Spacer(Modifier.height(12.dp))
                CustomLabel("WHATSAPP NUMBER")
                CustomTextField(value = whatsapp, onValueChange = { whatsapp = it }, placeholder = "e.g. 919876543210")
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Cancel") }
                    Button(onClick = { onConfirm(user.copy(name = name, experience = exp, whatsappNumber = whatsapp, specialization = spec)) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A))) { Text("Save") }
                }
            }
        }
    }
}