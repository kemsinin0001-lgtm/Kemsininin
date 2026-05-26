package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Converters
import com.example.data.VideoProject
import com.example.data.VideoSlide
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(
    viewModel: VideoViewModel,
    modifier: Modifier = Modifier
) {
    val selectedProject by viewModel.selectedProject.collectAsStateWithLifecycle()
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val slides by viewModel.currentSlides.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val progress by viewModel.playbackProgress.collectAsStateWithLifecycle()
    val totalDuration by viewModel.totalDuration.collectAsStateWithLifecycle()
    val playSpeed by viewModel.playbackSpeed.collectAsStateWithLifecycle()
    val selectedSlideId by viewModel.selectedSlideId.collectAsStateWithLifecycle()
    val equalizerWave by viewModel.equalizerWave.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf<VideoProject?>(null) }
    var showPresetsDrawer by remember { mutableStateOf(false) }

    val activeSlideInfo = remember(slides, progress) {
        calculateActiveSlide(slides, progress)
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBlack)
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "អ្នកបង្កើតវីដេអូខ្មែរ",
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = AmberGold
                        )
                        Text(
                            text = "Khmer Cinematic Video Draft Maker",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCharcoal,
                    titleContentColor = TextPrimary
                ),
                actions = {
                    // Project Picker Trigger Button
                    var showDropdown by remember { mutableStateOf(false) }
                    Box {
                        IconButton(
                            onClick = { showDropdown = true },
                            modifier = Modifier.testTag("project_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "ប្តូរគម្រោង",
                                tint = AmberGold
                            )
                        }
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false },
                            modifier = Modifier.background(SurfaceMedium)
                        ) {
                            DropdownMenuItem(
                                text = { Text("➕ បង្កើតគម្រោងថ្មី (New Project)", color = AmberGold, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    showDropdown = false
                                    showCreateDialog = true
                                }
                            )
                            Divider(color = CharcoalBlack)
                            allProjects.forEach { proj ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = proj.title,
                                                color = if (proj.id == selectedProject?.id) AmberGold else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = {
                                                    showDropdown = false
                                                    showDeleteConfirmDialog = proj
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "លុប",
                                                    tint = BrightCoral,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        showDropdown = false
                                        viewModel.selectProject(proj)
                                    }
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CharcoalBlack)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ACTIVE PROJECT BANNER
                selectedProject?.let { project ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceCharcoal)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "គម្រោងសកម្ម៖ ${project.title}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "សមាមាត្រ៖ ${getRatioLabelKhmer(project.ratio)} | ល្បឿនលេង៖ ${playSpeed}x",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        // Aspect ratio switch
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("16_9", "9_16", "1_1").forEach { ratio ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (project.ratio == ratio) AmberGold else SurfaceMedium)
                                        .clickable { viewModel.setProjectRatio(ratio) }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = when(ratio) {
                                            "16_9" -> "16:9"
                                            "9_16" -> "9:16"
                                            else -> "1:1"
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (project.ratio == ratio) CharcoalBlack else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // 1. VIDEO CANVAS CAPTURE AREA
                if (slides.isNotEmpty() && activeSlideInfo != null) {
                    val ratio = selectedProject?.ratio ?: "16_9"
                    VideoCanvasCard(
                        slideInfo = activeSlideInfo,
                        ratio = ratio,
                        equalizerSample = equalizerWave
                    )

                    // TIMELINE PROGRESS ROW WITH NUMBERS
                    PlaybackControllerRow(
                        isPlaying = isPlaying,
                        progress = progress,
                        total = totalDuration,
                        speed = playSpeed,
                        onTogglePlay = { viewModel.togglePlay() },
                        onSeek = { viewModel.seekTo(it) },
                        onSpeedChange = { viewModel.setPlaybackSpeed(it) }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(SurfaceCharcoal, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AmberGold)
                    }
                }

                // 2. TIMELINE TRACK & SLIDES ORDER
                Text(
                    text = "កាលវិភាគប្លង់វីដេអូ (Timeline Track %s)".format(Locale.ROOT, slides.size),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmberGold,
                    modifier = Modifier.padding(top = 4.dp)
                )

                TimelineTrack(
                    slides = slides,
                    selectedId = selectedSlideId,
                    playingIndex = activeSlideInfo?.activeSlideIndex ?: -1,
                    onSelect = { viewModel.selectSlide(it) },
                    onMoveLeft = { viewModel.moveSlideLeft(it) },
                    onMoveRight = { viewModel.moveSlideRight(it) },
                    onDelete = { viewModel.deleteSlide(it) },
                    onAddPrompt = { showPresetsDrawer = true }
                )

                // 3. UNDERLAY SELECTED SLIDE FORM PROPERTY PANEL
                val activeSelectedSlide = slides.find { it.id == selectedSlideId }
                if (activeSelectedSlide != null) {
                    SlidePropertiesEditorCard(
                        slide = activeSelectedSlide,
                        onUpdate = { updated -> viewModel.updateSelectedSlide { updated } }
                    )
                }

                // 4. BACKGROUND MUSIC SELECTOR DECK
                selectedProject?.let { project ->
                    MusicTrackEditorCard(
                        project = project,
                        equalizerHeights = equalizerWave,
                        onTrackSelected = { viewModel.setMusicTrack(it) },
                        onVolumeChange = { viewModel.setMusicVolume(it) }
                    )
                }

                // 5. MASTER RENDER & EXPORT BUTTON
                Button(
                    onClick = { viewModel.triggerExport() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("export_video_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberGold,
                        contentColor = CharcoalBlack
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "នាំចេញ")
                        Text(
                            text = "នាំចេញវីដេអូខ្នាតធំ (Export Cinematic Video)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }

            // FULLSCREEN DIALOG / DRAWER FOR CHOSING SLIDE PRESET TEMPLATE
            if (showPresetsDrawer) {
                ModalBottomSheet(
                    onDismissRequest = { showPresetsDrawer = false },
                    containerColor = SurfaceCharcoal,
                    contentColor = TextPrimary
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "ជ្រើសរើសទម្រង់ប្លង់ថ្មី (Choose Slide Template)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberGold
                        )
                        Text(
                            text = "បញ្ចូលស៊ុមរូបភាព ឬវីដេអូខ្លីៗ តំណាងឱ្យតំបន់ទេសចរណ៍ និងប្រពៃណីខ្មែរដែលមានការដំឡើងបែបផែនស្រាប់៖",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )

                        // 1. Solid custom blank option
                        Card(
                            onClick = {
                                viewModel.addSlide(null)
                                showPresetsDrawer = false
                            },
                            colors = CardDefaults.cardColors(containerColor = SurfaceMedium),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BrightCoral),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = CharcoalBlack)
                                }
                                Column {
                                    Text("ផ្ទាំងពណ៌សាមញ្ញ (Simple Solid Color Frame)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("គំនូរពណ៌រស់រវើក ជាមួយចលនាគន្លងទម្រង់ផ្កាយ", fontSize = 11.sp, color = TextSecondary)
                                }
                            }
                        }

                        // 2. Pre-seeded list of stunning temple/cultural scenes
                        viewModel.presets.forEach { preset ->
                            Card(
                                onClick = {
                                    viewModel.addSlide(preset)
                                    showPresetsDrawer = false
                                },
                                colors = CardDefaults.cardColors(containerColor = SurfaceMedium),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Preset thumbnail representation drawing
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (preset.mediaUrl) {
                                                    "ANGKOR_WAT" -> Color(0xFFFF8F00)
                                                    "SIHANOUKVILLE_BEACH" -> Color(0xFF00ACC1)
                                                    "INDEPENDENCE_MONUMENT" -> Color(0xFF3F51B5)
                                                    else -> Color(0xFFE91E63)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = CharcoalBlack
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = preset.presetNameKhmer + " (${preset.type})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = AmberGold
                                        )
                                        Text(
                                            text = preset.titleText,
                                            fontSize = 11.sp,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "បែបផែន៖ ${preset.transitionType} | តម្រងសំយោគ៖ ${preset.filterType}",
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // M3 CREATE PROJECT POPUP DIALOG
            if (showCreateDialog) {
                var newTitle by remember { mutableStateOf("") }
                val kbd = LocalSoftwareKeyboardController.current

                AlertDialog(
                    onDismissRequest = { showCreateDialog = false },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (newTitle.isNotBlank()) {
                                    viewModel.createNewProject(newTitle.trim())
                                    showCreateDialog = false
                                    kbd?.hide()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = CharcoalBlack)
                        ) {
                            Text("រក្សាទុក", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateDialog = false }) {
                            Text("បោះបង់", color = TextSecondary)
                        }
                    },
                    title = { Text("បង្កើតគម្រោងវីដេអូថ្មី (Create New Project)", color = AmberGold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("សូមបញ្ចូលឈ្មោះសម្រាប់គម្រោងកែសម្រួលរបស់អ្នក៖", fontSize = 13.sp, color = TextPrimary)
                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = { newTitle = it },
                                label = { Text("ឈ្មោះគម្រោង (Project Name)") },
                                placeholder = { Text("ឧ៖ ដំណើរកម្សាន្តអង្គរ") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    if (newTitle.isNotBlank()) {
                                        viewModel.createNewProject(newTitle.trim())
                                        showCreateDialog = false
                                        kbd?.hide()
                                    }
                                }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AmberGold,
                                    focusedLabelColor = AmberGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("new_project_title_input")
                            )
                        }
                    },
                    containerColor = SurfaceMedium
                )
            }

            // DELETE COMPONENT CONFIRMATION DIALOG
            showDeleteConfirmDialog?.let { projectToDelete ->
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmDialog = null },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.deleteProject(projectToDelete)
                                showDeleteConfirmDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrightCoral, contentColor = TextPrimary)
                        ) {
                            Text("យល់ព្រមលុប", fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteConfirmDialog = null }) {
                            Text("មិនលុបទេ", color = TextPrimary)
                        }
                    },
                    title = { Text("បដិសេធ/លុបគម្រោង", color = BrightCoral) },
                    text = {
                        Text(
                            text = "តើអ្នកប្រាកដជាចង់លុបចោលគម្រោង «${projectToDelete.title}» នេះមែនទេ? សកម្មភាពនេះនឹងត្រូវបាត់បង់ជារៀងរហូត។",
                            color = TextPrimary
                        )
                    },
                    containerColor = SurfaceMedium
                )
            }

            // SIMULATED EXPERIMENTAL RENDER / EXPORT OVERLAY VIEW
            AnimatedVisibility(
                visible = exportState != ExportState.Idle,
                enter = fadeIn() + expandIn(),
                exit = fadeOut() + shrinkOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CharcoalBlack.copy(alpha = 0.98f))
                        .clickable(enabled = false) {}, // Intercept touch
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        when (val state = exportState) {
                            is ExportState.Rendering -> {
                                Text(
                                    text = "កំពុងនាំចេញវីដេអូខ្មែរ...",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberGold
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Box(
                                    modifier = Modifier.size(100.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        progress = state.progress / 100f,
                                        modifier = Modifier.fillMaxSize(),
                                        color = AmberGold,
                                        strokeWidth = 6.dp
                                    )
                                    Text(
                                        text = "${state.progress}%",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = AmberGold
                                    )
                                }
                                Text(
                                    text = state.messageKhmer,
                                    fontSize = 14.sp,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Text(
                                    text = "សូមកុំបិទកម្មវិធីក្នុងកំឡុងពេលនៃការចងក្រងកូដពណ៌",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            is ExportState.Completed -> {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "ជោគជ័យ",
                                    tint = EmeraldGreen,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldGreen.copy(alpha = 0.15f))
                                        .padding(16.dp)
                                )
                                Text(
                                    text = "ការនាំចេញសម្រេចរួចរាល់!",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen
                                )
                                Text(
                                    text = "វីដេអូកម្រិតខ្ពស់ 1080p ត្រូវបានដំណើរការរួចរាល់ និងរក្សាទុកក្នុងឃ្លាំងគម្រោងជោគជ័យ។",
                                    fontSize = 13.sp,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Simulator buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.dismissExport() },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                        border = BorderStroke(1.dp, SurfaceMedium)
                                    ) {
                                        Text("ចាកចេញ", fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { viewModel.dismissExport() },
                                        modifier = Modifier.weight(1.0f),
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = CharcoalBlack)
                                    ) {
                                        Text("យល់ព្រម", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

// TIMELINE DYNAMIC RENDERING DATA MODEL HOLDER
data class ActiveSlideInfo(
    val activeSlide: VideoSlide,
    val activeSlideIndex: Int,
    val slideProgressSec: Float,
    val slideCompletionPercent: Float,
    val nextSlide: VideoSlide?,
    val transitionProgress: Float // 0f to 1f if inside the active slide transition window
)

// CORE CALCULATION LOOP FOR DYNAMIC TRANSLATION
fun calculateActiveSlide(slides: List<VideoSlide>, progress: Float): ActiveSlideInfo? {
    if (slides.isEmpty()) return null
    var elapsed = 0f
    
    for (i in slides.indices) {
        val slide = slides[i]
        val startSec = elapsed
        val endSec = elapsed + slide.durationSec
        
        if (progress >= startSec && progress <= endSec) {
            val slideProgress = progress - startSec
            val completionPercent = slideProgress / slide.durationSec
            
            // Calculate transitions (usually last 0.6 seconds of current slide)
            val transitionTriggerSec = 0.6f
            val isTransitioning = (endSec - progress) <= transitionTriggerSec && i < slides.size - 1
            val nextSlide = if (isTransitioning) slides[i + 1] else null
            val transProgress = if (isTransitioning) {
                ((progress - (endSec - transitionTriggerSec)) / transitionTriggerSec).coerceIn(0f, 1f)
            } else {
                0f
            }

            return ActiveSlideInfo(
                activeSlide = slide,
                activeSlideIndex = i,
                slideProgressSec = slideProgress,
                slideCompletionPercent = completionPercent,
                nextSlide = nextSlide,
                transitionProgress = transProgress
            )
        }
        elapsed += slide.durationSec
    }
    
    // Fallback cap edge
    val lastSlide = slides.last()
    return ActiveSlideInfo(
        activeSlide = lastSlide,
        activeSlideIndex = slides.size - 1,
        slideProgressSec = lastSlide.durationSec,
        slideCompletionPercent = 1.0f,
        nextSlide = null,
        transitionProgress = 0f
    )
}

// 1. STUNNING CANVAS VIDEO DRAWER COMPONENT
@Composable
fun VideoCanvasCard(
    slideInfo: ActiveSlideInfo,
    ratio: String,
    equalizerSample: List<Float>
) {
    val slide = slideInfo.activeSlide
    val nextSlide = slideInfo.nextSlide
    val transitionProgress = slideInfo.transitionProgress

    // Calculate Aspect ratio measurements safely
    val ratioFloat = when(ratio) {
        "16_9" -> 16f / 9f
        "9_16" -> 9f / 16f
        else -> 1f
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(ratioFloat)
            .testTag("video_visual_canvas"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalBlack),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            
            // Draw standard active base slide
            Canvas(modifier = Modifier.fillMaxSize()) {
                scale(scale = if (slide.transitionType == "ZOOM") 1f + (slideInfo.slideCompletionPercent * 0.12f) else 1f) {
                    drawSlideBackground(this, slide, slideInfo.slideCompletionPercent, equalizerSample)
                }
            }

            // Draw next slide layer blended in to simulate transition!
            if (nextSlide != null && transitionProgress > 0f) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            // If transition is slide, offset or slide
                        }
                ) {
                    val alpha = if (slide.transitionType == "CROSSFADE") transitionProgress else 1f
                    val xOffset = if (slide.transitionType == "SLIDE_LEFT") {
                        size.width * (1f - transitionProgress)
                    } else {
                        0f
                    }

                    if (slide.transitionType == "BLUR" || slide.transitionType == "ZOOM") {
                        // Blend in using scale
                        scale(scale = 0.8f + (transitionProgress * 0.2f)) {
                            drawSlideBackground(this, nextSlide, transitionProgress, equalizerSample, alpha = alpha)
                        }
                    } else {
                        // Default slide and fade
                        scale(1f) {
                            drawSlideBackground(
                                drawScope = this,
                                slide = nextSlide,
                                completionPercent = transitionProgress,
                                equalizerHeights = equalizerSample,
                                offset = Offset(xOffset, 0f),
                                alpha = alpha
                            )
                        }
                    }
                }
            }

            // Overlaid filter enhancements (SEPIA, RETRO grains, NEON sparkles, NOIR grays)
            FilterOverlayEffect(
                filterType = slide.filterType,
                slideProgress = slideInfo.slideCompletionPercent
            )

            // OVERLAY TEXT CHRONOLOGY DISPLAY
            TextOverlayContainer(
                titleText = slide.titleText,
                subtitleText = slide.subtitleText,
                completion = slideInfo.slideCompletionPercent,
                modifier = Modifier.align(Alignment.Center)
            )

            // Aspect ratio overlay corner tag
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(CharcoalBlack.copy(alpha = 0.70f))
                    .align(Alignment.TopStart)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = when(slide.type) {
                        "IMAGE" -> "🖼️ ប្លង់រូបភាព"
                        "VIDEO_CLIP" -> "📹 វីដេអូខ្លី"
                        else -> "🎨 ក្ដារពណ៌"
                    },
                    fontSize = 11.sp,
                    color = AmberGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// UTILITY CANVAS GRAPHIC DRAWERS FOR STORYBOARD PRESENTATION
private fun drawSlideBackground(
    drawScope: DrawScope,
    slide: VideoSlide,
    completionPercent: Float,
    equalizerHeights: List<Float>,
    offset: Offset = Offset.Zero,
    alpha: Float = 1.0f
) {
    with(drawScope) {
        val w = size.width
        val h = size.height

        when (slide.mediaUrl) {
            "ANGKOR_WAT" -> {
                // Golden yellow sunset gradient
                val skyColor = Color(0xFFFFB74D) // Amber sunset light
                val sunColor = Color(0xFFFFEB3B)  // Gold Sun
                val templeColor = Color(0xFF3E2723) // Solid Silhouette brown

                // Draw sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFE64A19), skyColor, Color(0xFFFFCC80)),
                        startY = 0f,
                        endY = h
                    ),
                    topLeft = offset,
                    size = size,
                    alpha = alpha
                )

                // Sun
                drawCircle(
                    color = sunColor,
                    radius = h * 0.18f,
                    center = Offset(w * 0.5f + offset.x, h * 0.35f + offset.y),
                    alpha = alpha * 0.9f
                )

                // Draw Triple Peak Angkor Temple Silhouettes inside Canvas!
                val templePath = Path().apply {
                    val baseH = h * 0.7f
                    val scaleX = w * 0.45f
                    val scaleY = h * 0.35f
                    val cx = w * 0.5f + offset.x

                    moveTo(cx - scaleX, baseH)
                    // Left Tower
                    lineTo(cx - scaleX * 0.7f, baseH)
                    lineTo(cx - scaleX * 0.55f, baseH - scaleY * 0.6f)
                    lineTo(cx - scaleX * 0.5f, baseH - scaleY * 0.8f) // Left tower peak
                    lineTo(cx - scaleX * 0.45f, baseH - scaleY * 0.6f)
                    lineTo(cx - scaleX * 0.3f, baseH)

                    // Middle Tower (Main Angkor Peak)
                    lineTo(cx - scaleX * 0.2f, baseH)
                    lineTo(cx - scaleX * 0.1f, baseH - scaleY * 0.8f)
                    lineTo(cx, baseH - scaleY * 1.1f) // Center master peak
                    lineTo(cx + scaleX * 0.1f, baseH - scaleY * 0.8f)
                    lineTo(cx + scaleX * 0.2f, baseH)

                    // Right Tower
                    lineTo(cx + scaleX * 0.3f, baseH)
                    lineTo(cx + scaleX * 0.45f, baseH - scaleY * 0.6f)
                    lineTo(cx + scaleX * 0.5f, baseH - scaleY * 0.8f) // Right tower peak
                    lineTo(cx + scaleX * 0.55f, baseH - scaleY * 0.6f)
                    lineTo(cx + scaleX * 0.7f, baseH)
                    lineTo(cx + scaleX, baseH)
                    lineTo(cx + scaleX, h)
                    lineTo(cx - scaleX, h)
                    close()
                }
                drawPath(path = templePath, color = templeColor, alpha = alpha)

                // Reflecting horizontal lake ripples
                val rippleY = h * 0.75f
                for (j in 0..4) {
                    val ry = rippleY + j * (h * 0.05f)
                    val rWidth = w * (0.8f - (j * 0.1f))
                    drawLine(
                        color = Color(0xFFFFE082),
                        start = Offset(w * 0.5f - rWidth / 2f + offset.x, ry + offset.y),
                        end = Offset(w * 0.5f + rWidth / 2f + offset.x, ry + offset.y),
                        strokeWidth = 3f + j,
                        alpha = alpha * 0.6f
                    )
                }
            }

            "SIHANOUKVILLE_BEACH" -> {
                // Sea turquoise beach gradient
                val skyColor = Color(0xFF00E5FF)
                val seaColor = Color(0xFF006064)
                val sandColor = Color(0xFFFFECB3)

                // Sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF01579B), skyColor),
                        startY = 0f,
                        endY = h * 0.4f
                    ),
                    topLeft = offset,
                    size = size,
                    alpha = alpha
                )

                // Sunset sun
                drawCircle(
                    color = Color(0xFFFFD54F),
                    radius = h * 0.08f,
                    center = Offset(w * 0.8f + offset.x, h * 0.15f + offset.y),
                    alpha = alpha
                )

                // Sea Waves
                val wavePath = Path().apply {
                    moveTo(offset.x, h * 0.4f)
                    val step = w / 4f
                    for (i in 0..4) {
                        val waveHeight = 15f * Math.sin((completionPercent * 2 * Math.PI) + i).toFloat()
                        quadraticTo(
                            offset.x + i * step + step / 2f, h * 0.4f + waveHeight,
                            offset.x + (i + 1) * step, h * 0.4f
                        )
                    }
                    lineTo(w + offset.x, h)
                    lineTo(offset.x, h)
                    close()
                }
                drawPath(path = wavePath, color = seaColor, alpha = alpha)

                // Sandy Bottom
                val sandPath = Path().apply {
                    moveTo(offset.x, h * 0.7f)
                    quadraticTo(w * 0.5f + offset.x, h * 0.65f, w + offset.x, h * 0.72f)
                    lineTo(w + offset.x, h)
                    lineTo(offset.x, h)
                    close()
                }
                drawPath(path = sandPath, color = sandColor, alpha = alpha)

                // Simple Coconut Palm Silhouette
                val palmBase = Offset(w * 0.15f + offset.x, h)
                val palmBend = Offset(w * 0.1f + offset.x, h * 0.45f + offset.y)
                drawLine(
                    color = Color(0xFF2E1C0C),
                    start = palmBase,
                    end = palmBend,
                    strokeWidth = 14f,
                    alpha = alpha
                )
                // Palm Leaves
                drawCircle(
                    color = Color(0xFF1B5E20),
                    radius = 28f,
                    center = palmBend,
                    alpha = alpha
                )
            }

            "INDEPENDENCE_MONUMENT" -> {
                // Independence Night Twilight sky
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0D47A1), Color(0xFF311B92), Color(0xFF101015)),
                        startY = 0f,
                        endY = h
                    ),
                    topLeft = offset,
                    size = size,
                    alpha = alpha
                )

                // Monument Silhouette
                val cx = w * 0.5f + offset.x
                val monumentPath = Path().apply {
                    val baseHand = h * 0.85f
                    moveTo(cx - 50f, baseHand)
                    lineTo(cx - 50f, baseHand - 60f)
                    // tier 1
                    lineTo(cx - 35f, baseHand - 60f)
                    lineTo(cx - 35f, baseHand - 110f)
                    // tier 2
                    lineTo(cx - 22f, baseHand - 110f)
                    lineTo(cx - 22f, baseHand - 160f)
                    // tier 3
                    lineTo(cx - 10f, baseHand - 160f)
                    lineTo(cx, baseHand - 210f) // Peak
                    // down right side
                    lineTo(cx + 10f, baseHand - 160f)
                    lineTo(cx + 22f, baseHand - 160f)
                    lineTo(cx + 22f, baseHand - 110f)
                    lineTo(cx + 35f, baseHand - 110f)
                    lineTo(cx + 35f, baseHand - 60f)
                    lineTo(cx + 50f, baseHand - 60f)
                    lineTo(cx + 50f, baseHand)
                    close()
                }
                drawPath(path = monumentPath, color = Color(0xFF1A1A24), alpha = alpha)

                // Glowing Beacon Star at peak on the Independence Monument
                val beaconCenter = Offset(cx, h * 0.85f - 212f)
                val pulsate = 10f + (completionPercent * 15f)
                drawCircle(
                    color = Color(0xFFFFEE58),
                    radius = pulsate,
                    center = beaconCenter,
                    alpha = alpha * 0.85f
                )
                drawCircle(
                    color = Color(0xFFFFCA28).copy(alpha = 0.3f),
                    radius = pulsate * 2.5f,
                    center = beaconCenter,
                    alpha = alpha
                )
            }

            "WATER_FESTIVAL" -> {
                // Festive Water Festival
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF000B25), Color(0xFF0B215E)),
                        startY = 0f,
                        endY = h
                    ),
                    topLeft = offset,
                    size = size,
                    alpha = alpha
                )

                // Luminous full moon
                drawCircle(
                    color = Color(0xFFFFFDE7),
                    radius = h * 0.12f,
                    center = Offset(w * 0.35f + offset.x, h * 0.2f + offset.y),
                    alpha = alpha
                )

                // River ripples
                drawLine(
                    color = Color(0xFF42A5F5),
                    start = Offset(0f + offset.x, h * 0.8f + offset.y),
                    end = Offset(w + offset.x, h * 0.8f + offset.y),
                    strokeWidth = 4f,
                    alpha = alpha * 0.4f
                )

                // Animated glowing dragon boat shape inside Canvas
                val boatY = h * 0.72f
                val boatX = w * 0.15f + (completionPercent * w * 0.5f) + offset.x
                val boatPath = Path().apply {
                    moveTo(boatX - 80f, boatY)
                    quadraticTo(boatX, boatY + 25f, boatX + 80f, boatY - 5f) // Stern hook curve
                    lineTo(boatX + 70f, boatY + 8f)
                    lineTo(boatX - 70f, boatY + 12f)
                    close()
                }
                drawPath(path = boatPath, color = Color(0xFF8D6E63), alpha = alpha)

                // Dots representing boat lanterns illuminating
                val colors = listOf(Color.Yellow, Color.Magenta, Color.Cyan, Color.Green)
                for (dot in 0..5) {
                    val dx = boatX - 50f + (dot * 20f)
                    val dy = boatY - 2f
                    drawCircle(
                        color = colors[dot % colors.size],
                        radius = 6f,
                        center = Offset(dx, dy),
                        alpha = alpha
                    )
                }
            }

            else -> {
                // Parse standard color Hex OR default fallback color
                val rootColor = parseColorSafely(slide.mediaUrl)
                drawRect(
                    color = rootColor,
                    topLeft = offset,
                    size = size,
                    alpha = alpha
                )

                // Drawing orbiting circular paths for dynamic visuals
                val cx = w * 0.5f + offset.x
                val cy = h * 0.5f + offset.y
                val orbits = 3
                for (idx in 1..orbits) {
                    val radius = (h * 0.28f) * idx
                    val phase = (completionPercent * 360f / idx) % 360f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 3f),
                        alpha = alpha
                    )

                    // Draw orbital star element
                    val radians = Math.toRadians(phase.toDouble())
                    val starX = cx + (radius * Math.cos(radians)).toFloat()
                    val starY = cy + (radius * Math.sin(radians)).toFloat()
                    drawCircle(
                        color = AmberGold,
                        radius = 8f + idx,
                        center = Offset(starX, starY),
                        alpha = alpha * 0.85f
                    )
                }
            }
        }
    }
}

// 2. TEXT OVERLAY COMPOSITION
@Composable
fun TextOverlayContainer(
    titleText: String,
    subtitleText: String,
    completion: Float,
    modifier: Modifier = Modifier
) {
    // Elegant scale and fade animation overlays
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (titleText.isNotBlank()) {
            Text(
                text = titleText,
                fontSize = 21.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 28.sp,
                modifier = Modifier
                    .drawBehind {
                        // Soft dark backing bar text readibility
                        drawRect(
                            color = Color.Black.copy(alpha = 0.55f),
                            topLeft = Offset(-16.0f, -8.0f),
                            size = Size(size.width + 32f, size.height + 16f)
                        )
                    }
            )
        }

        if (subtitleText.isNotBlank()) {
            Text(
                text = subtitleText,
                fontSize = 11.sp,
                fontFamily = FontFamily.SansSerif,
                color = AmberGold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(top = 4.dp)
                    .drawBehind {
                        drawRect(
                            color = Color.Black.copy(alpha = 0.60f),
                            topLeft = Offset(-8f, -4f),
                            size = Size(size.width + 16f, size.height + 8f)
                        )
                    }
            )
        }
    }
}

// 3. COLOR FILTER GRAPHIC SIMULATION
@Composable
fun FilterOverlayEffect(
    filterType: String,
    slideProgress: Float
) {
    val filterColor = when (filterType) {
        "SEPIA" -> Color(0xFF8B5A2B)
        "WARM" -> Color(0xFFFF8F00)
        "RETRO" -> Color(0xFFD84315)
        "NOIR" -> Color(0xFF000000)
        "NEON" -> Color(0xFF00E5FF)
        else -> Color.Transparent
    }

    if (filterColor != Color.Transparent) {
        val paintAlpha = when(filterType) {
            "NOIR" -> 0.45f
            "SEPIA" -> 0.35f
            "RETRO" -> 0.28f
            else -> 0.2f
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(
                        color = filterColor,
                        size = size,
                        alpha = paintAlpha
                    )

                    // Overlay vintage grain lines or light leaks for Retro aesthetics
                    if (filterType == "RETRO") {
                        val strokeX = size.width * ((slideProgress * 3) % 1f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.15f),
                            start = Offset(strokeX, 0f),
                            end = Offset(strokeX + 2f, size.height),
                            strokeWidth = 3f
                        )
                    }
                }
        )
    }
}

// 4. TIMELINE PLAYBACK CONTROLLER DECK
@Composable
fun PlaybackControllerRow(
    isPlaying: Boolean,
    progress: Float,
    total: Float,
    speed: Float,
    onTogglePlay: () -> Unit,
    onSeek: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // PROGRESS SLIDER WITH TOOLTIP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "⏱️ %.1f s", progress),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmberGold
                )
                
                Slider(
                    value = progress,
                    onValueChange = onSeek,
                    valueRange = 0f..total.coerceAtLeast(0.1f),
                    colors = SliderDefaults.colors(
                        thumbColor = AmberGold,
                        activeTrackColor = AmberGold,
                        inactiveTrackColor = SurfaceMedium
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .testTag("playback_progress_slider")
                )

                Text(
                    text = String.format(Locale.US, "%.1f s", total),
                    fontSize = 12.sp,
                    color = TextPrimary
                )
            }

            // CONTROLS INTERACTIVE PANEL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Play speed options
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(1.0f, 1.5f, 2.0f).forEach { spd ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (speed == spd) AmberGold else SurfaceMedium)
                                .clickable { onSpeedChange(spd) }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${spd}x",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (speed == spd) CharcoalBlack else TextPrimary
                            )
                        }
                    }
                }

                // Play / Pause core toggle button
                Button(
                    onClick = onTogglePlay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) BrightCoral else AmberGold,
                        contentColor = CharcoalBlack
                    ),
                    modifier = Modifier
                        .width(100.dp)
                        .height(38.dp)
                        .testTag("play_pause_button"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isPlaying) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.size(height = 12.dp, width = 10.dp)
                            ) {
                                Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(CharcoalBlack))
                                Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(CharcoalBlack))
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "លេង",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (isPlaying) "ផ្អាក" else "លេង",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Quick Loop indicators
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) EmeraldGreen else TextSecondary)
                    )
                    Text(
                        text = if (isPlaying) "កំពុងបង្ហាញ..." else "បានផ្អាក",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

// 5. TIMELINE TRACK SCROLLABLE PREVIEWER
@Composable
fun TimelineTrack(
    slides: List<VideoSlide>,
    selectedId: String?,
    playingIndex: Int,
    onSelect: (String) -> Unit,
    onMoveLeft: (String) -> Unit,
    onMoveRight: (String) -> Unit,
    onDelete: (String) -> Unit,
    onAddPrompt: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .background(SurfaceCharcoal, RoundedCornerShape(8.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        slides.forEachIndexed { idx, slide ->
            val isSelected = slide.id == selectedId
            val isPlayingActive = idx == playingIndex

            Column(
                modifier = Modifier
                    .width(110.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) SurfaceMedium else CharcoalBlack)
                    .border(
                        width = 2.dp,
                        color = when {
                            isPlayingActive -> EmeraldGreen
                            isSelected -> AmberGold
                            else -> Color.Transparent
                        },
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onSelect(slide.id) }
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Header details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPlayingActive) EmeraldGreen else TextSecondary
                    )
                    IconButton(
                        onClick = { onDelete(slide.id) },
                        modifier = Modifier.size(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "លុបប្លង់",
                            tint = BrightCoral,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                // Custom graphic representing slide preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            when (slide.mediaUrl) {
                                "ANGKOR_WAT" -> Color(0xFFFF9100)
                                "SIHANOUKVILLE_BEACH" -> Color(0xFF00B8D4)
                                "INDEPENDENCE_MONUMENT" -> Color(0xFF3D5AFE)
                                "WATER_FESTIVAL" -> Color(0xFF311B92)
                                else -> parseColorSafely(slide.mediaUrl)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = slide.presetNameKhmer.ifEmpty { "ផ្ទាំងពណ៌" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(2.dp)
                    )
                }

                // Time Duration tag info
                Text(
                    text = String.format(Locale.US, "ម៉ោង៖ %.1fs", slide.durationSec),
                    fontSize = 10.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Sort Arrow Keys
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onMoveLeft(slide.id) },
                        enabled = idx > 0,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "ថយ",
                            tint = if (idx > 0) AmberGold else SurfaceMedium,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    IconButton(
                        onClick = { onMoveRight(slide.id) },
                        enabled = idx < slides.size - 1,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "ទៅមុខ",
                            tint = if (idx < slides.size - 1) AmberGold else SurfaceMedium,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Add Slide frame button
        Box(
            modifier = Modifier
                .size(width = 80.dp, height = 110.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceMedium)
                .clickable { onAddPrompt() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "បន្ថែម",
                    tint = AmberGold,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "ថែមប្លង់",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmberGold
                )
            }
        }
    }
}

// 6. FOCUSED SLIDE CARD FORM PROPERTY EDIT DECK
@Composable
fun SlidePropertiesEditorCard(
    slide: VideoSlide,
    onUpdate: (VideoSlide) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "⚙️ លៃតម្រូវប្លង់៖ ${slide.presetNameKhmer.ifEmpty { "ផ្ទាំងពណ៌" }}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = AmberGold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(SurfaceMedium)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = slide.type,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }
            }

            // 1. Title Input Field
            Text("ចំណងជើងធំលើរូបភាព (Headline Overlay)", fontSize = 11.sp, color = TextSecondary)
            OutlinedTextField(
                value = slide.titleText,
                onValueChange = { onUpdate(slide.copy(titleText = it)) },
                placeholder = { Text("សរសេរចំណងជើងធំ...") },
                maxLines = 1,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberGold,
                    focusedLabelColor = AmberGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slide_title_input")
            )

            // 2. Subtitle Input Field
            Text("ចំណងជើងរង (Subtitle Overlay)", fontSize = 11.sp, color = TextSecondary)
            OutlinedTextField(
                value = slide.subtitleText,
                onValueChange = { onUpdate(slide.copy(subtitleText = it)) },
                placeholder = { Text("សរសេរចំណងជើងរងព័ត៌មានបន្ថែម...") },
                maxLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberGold,
                    focusedLabelColor = AmberGold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slide_subtitle_input")
            )

            // 3. Duration slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "រយៈពេលបង្ហាញ៖ %.1f វិនាទី", slide.durationSec),
                    fontSize = 12.sp,
                    color = TextPrimary
                )
                Slider(
                    value = slide.durationSec,
                    onValueChange = { onUpdate(slide.copy(durationSec = it)) },
                    valueRange = 1f..12f,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .testTag("slide_duration_slider")
                )
            }

            // 4. Transitions & Filters Multi-picker row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Transition Type Picker Column
                Column(modifier = Modifier.weight(1f)) {
                    Text("បែបផែនតភ្ជាប់", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 4.dp))
                    var showTransDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showTransDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceMedium),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(getTransitionLabelKhmer(slide.transitionType), fontSize = 11.sp, color = TextPrimary)
                        }
                        DropdownMenu(
                            expanded = showTransDropdown,
                            onDismissRequest = { showTransDropdown = false },
                            modifier = Modifier.background(SurfaceMedium)
                        ) {
                            listOf("CROSSFADE", "SLIDE_LEFT", "ZOOM", "BLUR", "NONE").forEach { trans ->
                                DropdownMenuItem(
                                    text = { Text(getTransitionLabelKhmer(trans), color = TextPrimary) },
                                    onClick = {
                                        onUpdate(slide.copy(transitionType = trans))
                                        showTransDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Filter Overlays options
                Column(modifier = Modifier.weight(1f)) {
                    Text("ពណ៌តម្រង (Filter)", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 4.dp))
                    var showFilterDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showFilterDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceMedium),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(getFilterLabelKhmer(slide.filterType), fontSize = 11.sp, color = TextPrimary)
                        }
                        DropdownMenu(
                            expanded = showFilterDropdown,
                            onDismissRequest = { showFilterDropdown = false },
                            modifier = Modifier.background(SurfaceMedium)
                        ) {
                            listOf("NORMAL", "SEPIA", "RETRO", "NOIR", "WARM", "NEON").forEach { flt ->
                                DropdownMenuItem(
                                    text = { Text(getFilterLabelKhmer(flt), color = TextPrimary) },
                                    onClick = {
                                        onUpdate(slide.copy(filterType = flt))
                                        showFilterDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 7. BACKGROUND MUSIC COMPOSITION DECK CARD
@Composable
fun MusicTrackEditorCard(
    project: VideoProject,
    equalizerHeights: List<Float>,
    onTrackSelected: (String) -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceCharcoal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "🎵 តន្ត្រីនិងបទសំឡេងប្លង់ក្រោយ (Audio Background Deck)",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = AmberGold
            )

            // Equalizer Animate bar chart matching active volume output
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CharcoalBlack)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    equalizerHeights.forEachIndexed { i, factor ->
                        val barHeight = (FactorLinearRatio(factor, 26f))
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(barHeight.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(AmberGold, BrightCoral)
                                    )
                                )
                        )
                    }
                }
            }

            // Track option grid
            Text(text = "ជ្រើសរើសប្រភេទបទភ្លេង៖", fontSize = 11.sp, color = TextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "PINPEAT" to "ពិណពាទ្យ",
                    "MELODIC" to "មនោសញ្ចេតនា",
                    "RAP_BEAT" to "ចង្វាក់បាសាញាក់",
                    "NATURE" to "សំឡេងខ្យល់ព្រៃ"
                ).forEach { (trackCode, label) ->
                    val isSelected = project.musicTrack == trackCode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) AmberGold else SurfaceMedium)
                            .clickable { onTrackSelected(trackCode) }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) CharcoalBlack else TextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Master volume sliders control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (project.musicVolume > 0f) "🔊" else "🔇",
                    fontSize = 16.sp,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Slider(
                    value = project.musicVolume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = AmberGold,
                        activeTrackColor = AmberGold
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .testTag("volume_slider")
                )
                Text(
                    text = "${(project.musicVolume * 100).toInt()}%",
                    fontSize = 11.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// MATH HELPER
private fun FactorLinearRatio(factor: Float, maxDp: Float): Float {
    return (factor * maxDp).coerceIn(4f, maxDp)
}

// SYSTEM CONVERTERS KHMER DICTIONARY
fun getRatioLabelKhmer(code: String): String = when(code) {
    "16_9" -> "ភាពយន្ដធំ (16:9)"
    "9_16" -> "រូបភាពបញ្ឈរ TikTok (9:16)"
    else -> "រូបភាពចតុរស្មីស្មើ (1:1)"
}

fun getTransitionLabelKhmer(code: String): String = when(code) {
    "CROSSFADE" -> "រលាយចូលគ្នា (Fade)"
    "SLIDE_LEFT" -> "រំកិលឆ្វេង (Slide)"
    "ZOOM" -> "ពង្រីកបន្តិចម្តង (Zoom)"
    "BLUR" -> "ព្រាលស៊ុម (Blur)"
    else -> "គ្មានទេ (None)"
}

fun getFilterLabelKhmer(code: String): String = when(code) {
    "NORMAL" -> "ធម្មតា (Normal)"
    "SEPIA" -> "ពណ៌លឿងទុំ (Sepia)"
    "RETRO" -> "បែបបុរាណ (Retro)"
    "NOIR" -> "ខ្មៅស (Noir)"
    "WARM" -> "កក់ក្តៅ (Warm)"
    else -> "ពន្លឺណេអុង (Neon)"
}

fun parseColorSafely(hex: String): Color {
    return try {
        if (hex.startsWith("#")) {
            Color(android.graphics.Color.parseColor(hex))
        } else {
            Color(0xFF2E7D32)
        }
    } catch (e: Exception) {
        Color(0xFF2E7D32)
    }
}
