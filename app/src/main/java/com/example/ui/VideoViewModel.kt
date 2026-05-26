package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID

class VideoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = ProjectRepository(db.projectDao())

    // All persisted projects from SQLite
    val allProjects: StateFlow<List<VideoProject>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current editing project
    private val _selectedProject = MutableStateFlow<VideoProject?>(null)
    val selectedProject: StateFlow<VideoProject?> = _selectedProject.asStateFlow()

    // Decoded slides list of the active project
    private val _currentSlides = MutableStateFlow<List<VideoSlide>>(emptyList())
    val currentSlides: StateFlow<List<VideoSlide>> = _currentSlides.asStateFlow()

    // Live Video Player State Indicators
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f) // Current progress in seconds
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    private val _totalDuration = MutableStateFlow(0f) // Total video duration in seconds
    val totalDuration: StateFlow<Float> = _totalDuration.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f) // 1.0x, 1.5x, 2.0x
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _selectedSlideId = MutableStateFlow<String?>(null)
    val selectedSlideId: StateFlow<String?> = _selectedSlideId.asStateFlow()

    // Live Equalizer Visual State data
    private val _equalizerWave = MutableStateFlow(List(12) { 0.2f })
    val equalizerWave: StateFlow<List<Float>> = _equalizerWave.asStateFlow()

    // Export progress simulation state
    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    // Video Preset Templates
    val presets = listOf(
        VideoSlide(
            id = "preset_angkor",
            type = "IMAGE",
            titleText = "ប្រាសាទអង្គរវត្តដ៏រុងរឿង",
            subtitleText = "មរតកដូនតាខ្មែរ ប្រាសាទអរិយធម៌ពិភពលោក",
            durationSec = 4.0f,
            transitionType = "ZOOM",
            filterType = "WARM",
            mediaUrl = "ANGKOR_WAT",
            presetNameKhmer = "ប្រាសាទអង្គរវត្ត"
        ),
        VideoSlide(
            id = "preset_beach",
            type = "VIDEO_CLIP",
            titleText = "សម្រស់ឆ្នេរសមុទ្រកម្ពុជា",
            subtitleText = "ទឹកសមុទ្រថ្លាឈ្វេង ខ្យល់អាកាសបរិសុទ្ធ ក្រុងព្រះសីហនុ",
            durationSec = 3.5f,
            transitionType = "CROSSFADE",
            filterType = "NORMAL",
            mediaUrl = "SIHANOUKVILLE_BEACH",
            presetNameKhmer = "ឆ្នេរសមុទ្រព្រះសីហនុ"
        ),
        VideoSlide(
            id = "preset_independence",
            type = "IMAGE",
            titleText = "វិមានឯករាជ្យជាតិ",
            subtitleText = "និមិត្តរូបនៃកិត្យានុភាពខ្មែរ កណ្តាលរាជធានីភ្នំពេញ",
            durationSec = 3.0f,
            transitionType = "SLIDE_LEFT",
            filterType = "RETRO",
            mediaUrl = "INDEPENDENCE_MONUMENT",
            presetNameKhmer = "វិមានឯករាជ្យ"
        ),
        VideoSlide(
            id = "preset_waterfest",
            type = "VIDEO_CLIP",
            titleText = "ព្រះរាជពិធីបុណ្យអុំទូក",
            subtitleText = "អបអរការបង្ហោះប្រទីប និងសំពះព្រះខែ អក្ខអំបុក",
            durationSec = 4.5f,
            transitionType = "BLUR",
            filterType = "NEON",
            mediaUrl = "WATER_FESTIVAL",
            presetNameKhmer = "ពិធីបុណ្យអុំទូក"
        )
    )

    private var playerJob: Job? = null
    private var eqJob: Job? = null
    private var isSeeding = false

    init {
        // Collect projects from room repository. If db is truly empty, create a pre-seeded beautiful template
        viewModelScope.launch {
            repository.allProjects.collect { projects ->
                if (projects.isEmpty()) {
                    if (!isSeeding) {
                        createPreseededProject()
                    }
                } else if (_selectedProject.value == null) {
                    selectProject(projects.first())
                }
            }
        }

        // Start local interactive sound equalizer bar oscillations
        startEqualizerSimulation()
    }

    private suspend fun createPreseededProject() {
        isSeeding = true
        // Build initial beautiful video draft
        val defaultSlides = listOf(
            VideoSlide(
                id = UUID.randomUUID().toString(),
                type = "IMAGE",
                titleText = "សូមស្វាគមន៍មកកាន់ អ្នកបង្កើតវីដេអូ",
                subtitleText = "ចាប់ផ្តើមរៀបចំរឿងរ៉ាវរបស់អ្នកជាមួយតន្ត្រី និងបែបផែន",
                durationSec = 3.5f,
                transitionType = "NONE",
                filterType = "WARM",
                mediaUrl = "#1A237E", // Royal indigo
                presetNameKhmer = "ស៊ុមស្វាគមន៍"
            ),
            presets[0].copy(id = UUID.randomUUID().toString()),
            presets[1].copy(id = UUID.randomUUID().toString()),
            presets[2].copy(id = UUID.randomUUID().toString())
        )

        val converters = Converters()
        val initialProject = VideoProject(
            title = "វីដេអូនាំមុខដំបូងរបស់ខ្ញុំ",
            musicTrack = "MELODIC",
            musicVolume = 0.6f,
            ratio = "16_9",
            slidesJson = converters.fromSlidesList(defaultSlides)
        )
        repository.insertProject(initialProject)
    }

    fun selectProject(project: VideoProject) {
        _selectedProject.value = project
        val converters = Converters()
        val slides = converters.toSlidesList(project.slidesJson)
        _currentSlides.value = slides
        _selectedSlideId.value = slides.firstOrNull()?.id
        _playbackProgress.value = 0f
        _isPlaying.value = false
        recalculateTotalDuration(slides)
    }

    fun createNewProject(title: String) {
        viewModelScope.launch {
            val emptySlides = listOf(
                VideoSlide(
                    id = UUID.randomUUID().toString(),
                    type = "SOLID",
                    titleText = "វីដេអូថ្មី " + title,
                    subtitleText = "ប៉ះទីនេះ ដើម្បីបញ្ចូលចំណងជើងរងថ្មី",
                    durationSec = 4.0f,
                    transitionType = "CROSSFADE",
                    filterType = "NORMAL",
                    mediaUrl = "#2E7D32", // Forest Green
                    presetNameKhmer = "ផ្ទាំងពណ៌បៃតង"
                )
            )
            val converters = Converters()
            val newProject = VideoProject(
                title = title,
                musicTrack = "MELODIC",
                musicVolume = 0.5f,
                ratio = "16_9",
                slidesJson = converters.fromSlidesList(emptySlides)
            )
            val id = repository.insertProject(newProject)
            val savedProject = repository.getProjectById(id.toInt())
            if (savedProject != null) {
                selectProject(savedProject)
            }
        }
    }

    fun deleteProject(project: VideoProject) {
        viewModelScope.launch {
            repository.deleteProjectById(project.id)
            if (_selectedProject.value?.id == project.id) {
                _selectedProject.value = null
                _currentSlides.value = emptyList()
                _selectedSlideId.value = null
                _isPlaying.value = false
            }
        }
    }

    // Playback control
    fun togglePlay() {
        if (_isPlaying.value) {
            pausePlayer()
        } else {
            startPlayer()
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
    }

    fun setMusicTrack(track: String) {
        val current = _selectedProject.value ?: return
        val updated = current.copy(musicTrack = track, lastUpdated = System.currentTimeMillis())
        _selectedProject.value = updated
        saveProjectToDb(updated)
    }

    fun setMusicVolume(volume: Float) {
        val current = _selectedProject.value ?: return
        val updated = current.copy(musicVolume = volume, lastUpdated = System.currentTimeMillis())
        _selectedProject.value = updated
        saveProjectToDb(updated)
    }

    fun setProjectRatio(ratio: String) {
        val current = _selectedProject.value ?: return
        val updated = current.copy(ratio = ratio, lastUpdated = System.currentTimeMillis())
        _selectedProject.value = updated
        saveProjectToDb(updated)
    }

    private fun startPlayer() {
        _isPlaying.value = true
        playerJob?.cancel()
        playerJob = viewModelScope.launch(Dispatchers.Main) {
            val stepMs = 50L
            while (_isPlaying.value) {
                val progress = _playbackProgress.value
                val total = _totalDuration.value
                if (progress >= total) {
                    _playbackProgress.value = 0f // Loop back
                } else {
                    val delta = (stepMs / 1000f) * _playbackSpeed.value
                    _playbackProgress.value = (progress + delta).coerceAtMost(total)
                }
                delay(stepMs)
            }
        }
    }

    fun pausePlayer() {
        _isPlaying.value = false
        playerJob?.cancel()
    }

    fun seekTo(seconds: Float) {
        _playbackProgress.value = seconds.coerceIn(0f, _totalDuration.value)
    }

    // Active slide configuration updates
    fun updateSelectedSlide(updater: (VideoSlide) -> VideoSlide) {
        val list = _currentSlides.value.toMutableList()
        val index = list.indexOfFirst { it.id == _selectedSlideId.value }
        if (index != -1) {
            list[index] = updater(list[index])
            _currentSlides.value = list
            recalculateTotalDuration(list)
            updateProjectWithSlides(list)
        }
    }

    fun selectSlide(id: String) {
        _selectedSlideId.value = id
        // Seek player path to the beginning timestamp of this slide
        var elapsed = 0f
        for (slide in _currentSlides.value) {
            if (slide.id == id) {
                seekTo(elapsed)
                break
            }
            elapsed += slide.durationSec
        }
    }

    // Timeline actions
    fun addSlide(preset: VideoSlide? = null) {
        val newSlide = if (preset != null) {
            preset.copy(id = UUID.randomUUID().toString())
        } else {
            val colors = listOf("#880E4F", "#311B92", "#004D40", "#E65100", "#3E2723")
            val randomColor = colors.random()
            VideoSlide(
                id = UUID.randomUUID().toString(),
                type = "SOLID",
                titleText = "ស្លាយថ្មី (Slide Title)",
                subtitleText = "ចុចទីនេះដើម្បីសរសេរចំណងជើងរង",
                durationSec = 3f,
                transitionType = "CROSSFADE",
                filterType = "NORMAL",
                mediaUrl = randomColor,
                presetNameKhmer = "ផ្ទាំងពណ៌ហែល"
            )
        }
        val list = _currentSlides.value.toMutableList()
        list.add(newSlide)
        _currentSlides.value = list
        _selectedSlideId.value = newSlide.id
        recalculateTotalDuration(list)
        updateProjectWithSlides(list)
    }

    fun deleteSlide(id: String) {
        val list = _currentSlides.value.toMutableList()
        if (list.size <= 1) return // Keep at least 1 slide
        val index = list.indexOfFirst { it.id == id }
        if (index != -1) {
            list.removeAt(index)
            _currentSlides.value = list
            val nextSelected = list.getOrNull(index.coerceAtMost(list.size - 1))
            _selectedSlideId.value = nextSelected?.id
            recalculateTotalDuration(list)
            updateProjectWithSlides(list)
        }
    }

    fun moveSlideLeft(id: String) {
        val list = _currentSlides.value.toMutableList()
        val index = list.indexOfFirst { it.id == id }
        if (index > 0) {
            val temp = list[index]
            list[index] = list[index - 1]
            list[index - 1] = temp
            _currentSlides.value = list
            updateProjectWithSlides(list)
        }
    }

    fun moveSlideRight(id: String) {
        val list = _currentSlides.value.toMutableList()
        val index = list.indexOfFirst { it.id == id }
        if (index != -1 && index < list.size - 1) {
            val temp = list[index]
            list[index] = list[index + 1]
            list[index + 1] = temp
            _currentSlides.value = list
            updateProjectWithSlides(list)
        }
    }

    private fun recalculateTotalDuration(slides: List<VideoSlide>) {
        _totalDuration.value = slides.sumOf { it.durationSec.toDouble() }.toFloat()
    }

    private fun updateProjectWithSlides(slides: List<VideoSlide>) {
        val current = _selectedProject.value ?: return
        val converters = Converters()
        val updated = current.copy(
            slidesJson = converters.fromSlidesList(slides),
            lastUpdated = System.currentTimeMillis()
        )
        _selectedProject.value = updated
        saveProjectToDb(updated)
    }

    private fun saveProjectToDb(project: VideoProject) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProject(project)
        }
    }

    // Interactive audio equalizer animation coroutine
    private fun startEqualizerSimulation() {
        eqJob?.cancel()
        eqJob = viewModelScope.launch(Dispatchers.Main) {
            while (true) {
                if (_isPlaying.value) {
                    val volumeRatio = _selectedProject.value?.musicVolume ?: 0.5f
                    _equalizerWave.value = List(12) {
                        (0.1f + Math.random().toFloat() * 0.9f) * volumeRatio
                    }
                } else {
                    _equalizerWave.value = List(12) { 0.05f }
                }
                delay(120L)
            }
        }
    }

    // High fidelity simulated video renderer
    fun triggerExport() {
        if (_currentSlides.value.isEmpty()) return
        _isPlaying.value = false
        playerJob?.cancel()

        viewModelScope.launch {
            _exportState.value = ExportState.Rendering(0, "កំពុងវិភាគពេលវេលា និងល្បឿនប្លង់...")
            delay(1200)
            
            _exportState.value = ExportState.Rendering(25, "កំពុងដំណើរការបែបផែនពិសេស និងតម្រងឆ្លងកាត់...")
            delay(1500)
            
            _exportState.value = ExportState.Rendering(55, "កំពុងលាយសំឡេង និងចាត់ចែងចង្វាក់តន្ត្រី...")
            delay(1200)
            
            _exportState.value = ExportState.Rendering(85, "កំពុងរក្សាទុកឯកសារ MP4 គុណភាពខ្ពស់ 1080p...")
            delay(1000)

            _exportState.value = ExportState.Completed
        }
    }

    fun dismissExport() {
        _exportState.value = ExportState.Idle
    }

    override fun onCleared() {
        playerJob?.cancel()
        eqJob?.cancel()
        super.onCleared()
    }
}

sealed class ExportState {
    object Idle : ExportState()
    data class Rendering(val progress: Int, val messageKhmer: String) : ExportState()
    object Completed : ExportState()
}
