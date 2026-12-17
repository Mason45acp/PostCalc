package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationRepository
import com.example.data.SavedCalculationEntity
import com.example.data.UserPreferences
import com.example.domain.AppThemeMode
import com.example.domain.DropInputMode
import com.example.domain.ElevationDirection
import com.example.domain.FieldPreset
import com.example.domain.HeightInputMode
import com.example.domain.MountType
import com.example.domain.PostCalculationInput
import com.example.domain.PostCalculationResult
import com.example.domain.PostLengthCalculator
import com.example.domain.SignShape
import com.example.domain.UnitInputStyle
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class PostCalcTab {
    CALCULATOR,
    SAVED,
    STANDARDS
}

data class CalculatorUiState(
    val input: PostCalculationInput = PostCalculationInput(),
    val result: PostCalculationResult = PostLengthCalculator.calculate(PostCalculationInput()),
    val preferences: UserPreferences = UserPreferences(),
    val activeTab: PostCalcTab = PostCalcTab.CALCULATOR,
    val activeSpecLabel: String = "",
    val showSaveDialog: Boolean = false,
    val showAdvancedSignOptions: Boolean = false
)

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
}

class PostCalcViewModel(
    private val repository: CalculationRepository
) : ViewModel() {

    private val rawInput = MutableStateFlow(PostCalculationInput())
    private val activeTab = MutableStateFlow(PostCalcTab.CALCULATOR)
    private val activeSpecLabel = MutableStateFlow("")
    private val showSaveDialog = MutableStateFlow(false)
    private val showAdvancedSignOptions = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    val savedCalculations: StateFlow<List<SavedCalculationEntity>> = repository.savedCalculations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val preferencesFlow: StateFlow<UserPreferences> = repository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val uiState: StateFlow<CalculatorUiState> = combine(
        rawInput,
        preferencesFlow,
        activeTab,
        activeSpecLabel,
        combine(showSaveDialog, showAdvancedSignOptions) { save, adv -> save to adv }
    ) { input, prefs, tab, label, flags ->
        val syncedInput = input.copy(includeOddStockLengths = prefs.includeOddStockLengths)
        CalculatorUiState(
            input = syncedInput,
            result = PostLengthCalculator.calculate(syncedInput),
            preferences = prefs,
            activeTab = tab,
            activeSpecLabel = label,
            showSaveDialog = flags.first,
            showAdvancedSignOptions = flags.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalculatorUiState()
    )

    fun selectTab(tab: PostCalcTab) {
        activeTab.value = tab
    }

    fun setHeightInputMode(mode: HeightInputMode) {
        rawInput.update { current ->
            if (current.heightInputMode == mode) return@update current
            if (mode == HeightInputMode.TOTAL_ABOVE_ROAD) {
                val computedTotal = (current.mountingHeightInches +
                    current.signHeightInches +
                    current.plaqueHeightInches -
                    current.topRecessInches).coerceIn(24.0, 240.0)
                current.copy(
                    heightInputMode = mode,
                    totalHeightAboveRoadInches = computedTotal
                )
            } else {
                val inferredMounting = (current.totalHeightAboveRoadInches - current.signHeightInches)
                    .coerceIn(24.0, 144.0)
                current.copy(
                    heightInputMode = mode,
                    mountingHeightInches = inferredMounting
                )
            }
        }
    }

    fun updateMountingHeightInches(inches: Double) {
        rawInput.update { it.copy(mountingHeightInches = inches.coerceIn(0.0, 180.0)) }
    }

    fun updateTotalHeightAboveRoadInches(inches: Double) {
        rawInput.update { it.copy(totalHeightAboveRoadInches = inches.coerceIn(0.0, 240.0)) }
    }

    fun updateSignHeightInches(inches: Double) {
        rawInput.update { it.copy(signHeightInches = inches.coerceIn(0.0, 96.0)) }
    }

    fun updatePlaqueHeightInches(inches: Double) {
        rawInput.update { it.copy(plaqueHeightInches = inches.coerceIn(0.0, 48.0)) }
    }

    fun updateTopRecessInches(inches: Double) {
        rawInput.update { it.copy(topRecessInches = inches.coerceIn(0.0, 24.0)) }
    }

    fun setElevationDirection(direction: ElevationDirection) {
        rawInput.update { it.copy(elevationDirection = direction) }
    }

    fun setDropInputMode(mode: DropInputMode) {
        rawInput.update { current ->
            if (current.dropInputMode == mode) return@update current
            if (mode == DropInputMode.DIRECT_DROP) {
                val computedOffset = ((current.lateralOffsetFeet / current.slopeRatioHorizontal.coerceAtLeast(1.0)) * 12.0)
                    .coerceIn(0.0, 144.0)
                current.copy(dropInputMode = mode, roadDropInches = computedOffset)
            } else {
                current.copy(dropInputMode = mode)
            }
        }
    }

    fun updateRoadDropInches(inches: Double) {
        rawInput.update { it.copy(roadDropInches = inches.coerceIn(0.0, 144.0)) }
    }

    fun updateLateralOffsetFeet(feet: Double) {
        rawInput.update { it.copy(lateralOffsetFeet = feet.coerceIn(0.0, 40.0)) }
    }

    fun updateSlopeRatio(horizontalToOne: Double) {
        rawInput.update { it.copy(slopeRatioHorizontal = horizontalToOne.coerceIn(1.0, 20.0)) }
    }

    fun setMountType(mountType: MountType) {
        rawInput.update { current ->
            current.copy(mountType = mountType)
        }
    }

    fun toggleBaseDepthLock() {
        rawInput.update { current ->
            val nextLocked = !current.baseDepthLocked
            current.copy(
                mountType = MountType.ANCHOR_BASE,
                baseDepthLocked = nextLocked,
                baseEmbedmentInches = if (nextLocked) {
                    PostCalculationInput.STANDARD_BASE_EMBEDMENT_INCHES
                } else {
                    current.baseEmbedmentInches
                }
            )
        }
    }

    fun updateBaseEmbedmentInches(inches: Double) {
        rawInput.update {
            it.copy(
                mountType = MountType.ANCHOR_BASE,
                baseDepthLocked = false,
                baseEmbedmentInches = inches.coerceIn(0.0, 48.0)
            )
        }
    }

    fun resetBaseToEightInches() {
        rawInput.update {
            it.copy(
                mountType = MountType.ANCHOR_BASE,
                baseDepthLocked = true,
                baseEmbedmentInches = PostCalculationInput.STANDARD_BASE_EMBEDMENT_INCHES
            )
        }
    }

    fun selectSignShape(shape: SignShape) {
        rawInput.update { it.copy(signShape = shape) }
    }

    fun toggleAdvancedSignOptions() {
        showAdvancedSignOptions.update { !it }
    }

    fun openSaveDialog() {
        showSaveDialog.value = true
    }

    fun dismissSaveDialog() {
        showSaveDialog.value = false
    }

    fun saveCurrentCalculation(locationLabel: String, notes: String) {
        val state = uiState.value
        val trimmedLabel = locationLabel.trim().ifEmpty {
            "${state.input.signShape.displayName} Sign (${PostLengthCalculator.formatFeetInches(state.result.exactTotalInches)})"
        }
        val entity = SavedCalculationEntity(
            label = trimmedLabel,
            notes = notes.trim(),
            signShapeName = state.input.signShape.name,
            heightInputModeName = state.input.heightInputMode.name,
            mountingHeightInches = state.result.effectiveMountingHeightInches,
            signHeightInches = state.input.signHeightInches,
            plaqueHeightInches = state.input.plaqueHeightInches,
            topRecessInches = state.input.topRecessInches,
            roadDropInches = state.result.effectiveElevationOffsetInches,
            elevationDirectionName = state.result.elevationDirection.name,
            mountTypeName = state.result.mountType.name,
            baseEmbedmentInches = state.result.baseEmbedmentInches,
            exactTotalInches = state.result.exactTotalInches,
            recommendedStockFeet = state.result.recommendedStockFeet,
            trimExcessInches = state.result.trimExcessInches
        )
        viewModelScope.launch {
            repository.saveCalculation(entity)
            activeSpecLabel.value = trimmedLabel
            showSaveDialog.value = false
            _events.emit(UiEvent.ShowMessage("Saved \"$trimmedLabel\" offline"))
        }
    }

    fun loadSavedCalculation(entity: SavedCalculationEntity) {
        val shape = runCatching { SignShape.valueOf(entity.signShapeName) }
            .getOrDefault(SignShape.DIAMOND_WARNING)
        val heightMode = runCatching { HeightInputMode.valueOf(entity.heightInputModeName) }
            .getOrDefault(HeightInputMode.CLEARANCE_PLUS_SIGN)
        val elevDir = runCatching { ElevationDirection.valueOf(entity.elevationDirectionName) }
            .getOrDefault(ElevationDirection.BELOW_ROAD)
        val mountType = runCatching { MountType.valueOf(entity.mountTypeName) }
            .getOrDefault(MountType.ANCHOR_BASE)
        val totalAbove = (entity.mountingHeightInches + entity.signHeightInches + entity.plaqueHeightInches - entity.topRecessInches)
            .coerceAtLeast(0.0)
        val savedBaseDepth = if (mountType == MountType.FLUSH_MOUNT) {
            PostCalculationInput.STANDARD_BASE_EMBEDMENT_INCHES
        } else {
            entity.baseEmbedmentInches
        }
        val isStandard8 = abs(savedBaseDepth - PostCalculationInput.STANDARD_BASE_EMBEDMENT_INCHES) < 0.05

        rawInput.value = PostCalculationInput(
            heightInputMode = heightMode,
            mountingHeightInches = entity.mountingHeightInches,
            totalHeightAboveRoadInches = totalAbove,
            signHeightInches = entity.signHeightInches,
            plaqueHeightInches = entity.plaqueHeightInches,
            topRecessInches = entity.topRecessInches,
            elevationDirection = elevDir,
            dropInputMode = DropInputMode.DIRECT_DROP,
            roadDropInches = entity.roadDropInches,
            mountType = mountType,
            baseEmbedmentInches = savedBaseDepth,
            baseDepthLocked = isStandard8,
            signShape = shape
        )
        activeSpecLabel.value = entity.label
        activeTab.value = PostCalcTab.CALCULATOR
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Loaded \"${entity.label}\""))
        }
    }

    fun deleteSavedCalculation(id: Long) {
        viewModelScope.launch {
            repository.deleteCalculation(id)
            _events.emit(UiEvent.ShowMessage("Removed from Field Log"))
        }
    }

    fun applyPreset(preset: FieldPreset) {
        rawInput.update { current ->
            current.copy(
                heightInputMode = HeightInputMode.CLEARANCE_PLUS_SIGN,
                mountingHeightInches = preset.mountingHeightInches,
                signHeightInches = preset.signHeightInches,
                plaqueHeightInches = preset.plaqueHeightInches,
                topRecessInches = 0.0,
                elevationDirection = preset.elevationDirection,
                dropInputMode = DropInputMode.DIRECT_DROP,
                roadDropInches = preset.defaultDropInches,
                mountType = preset.mountType,
                baseEmbedmentInches = PostCalculationInput.STANDARD_BASE_EMBEDMENT_INCHES,
                baseDepthLocked = true,
                signShape = preset.signShape
            )
        }
        activeSpecLabel.value = preset.title
        showAdvancedSignOptions.value = preset.plaqueHeightInches > 0.0
        activeTab.value = PostCalcTab.CALCULATOR
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Applied ${preset.title} preset"))
        }
    }

    fun resetCalculator() {
        rawInput.value = PostCalculationInput()
        activeSpecLabel.value = ""
        showAdvancedSignOptions.value = false
        viewModelScope.launch {
            _events.emit(UiEvent.ShowMessage("Reset to standard 7' + 30\" + 12\" drop + 8\" base"))
        }
    }

    fun setIncludeOddStockLengths(include: Boolean) {
        viewModelScope.launch {
            repository.setIncludeOddStockLengths(include)
        }
    }

    fun setUnitInputStyle(style: UnitInputStyle) {
        viewModelScope.launch {
            repository.setUnitInputStyle(style)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun buildCurrentShareText(): String {
        val state = uiState.value
        return PostLengthCalculator.buildShareSummary(
            label = state.activeSpecLabel,
            input = state.input,
            result = state.result
        )
    }

    fun buildSavedShareText(entity: SavedCalculationEntity): String {
        val stockLine = entity.recommendedStockFeet?.let { ft ->
            val trim = entity.trimExcessInches?.let {
                if (it < 0.05) "Exact fit" else "Trim ${PostLengthCalculator.formatInches(it)}"
            } ?: ""
            "$ft ft Stock Post ($trim)"
        } ?: "Custom / Splice Required"

        val elevLabel = if (entity.elevationDirectionName == ElevationDirection.ABOVE_ROAD.name) {
            "Surface Above Road (Rise): -${PostLengthCalculator.formatInches(entity.roadDropInches)}"
        } else {
            "Surface Below Road (Drop): +${PostLengthCalculator.formatInches(entity.roadDropInches)}"
        }
        val mountLabel = if (entity.mountTypeName == MountType.FLUSH_MOUNT.name) {
            "Mount Type: Flush Mount (0\" level with surface)"
        } else {
            "Mount Type: Anchor Base (${PostLengthCalculator.formatInches(entity.baseEmbedmentInches)} deep)"
        }

        return buildString {
            appendLine("=== ${entity.label} ===")
            appendLine("Recommended Post: $stockLine")
            appendLine("Exact Length Needed: ${PostLengthCalculator.formatFeetInches(entity.exactTotalInches)} (${PostLengthCalculator.formatInches(entity.exactTotalInches)})")
            appendLine("---")
            appendLine("Mounting Clearance: ${PostLengthCalculator.formatFeetInches(entity.mountingHeightInches)}")
            appendLine("Sign Assembly: ${PostLengthCalculator.formatInches(entity.signHeightInches + entity.plaqueHeightInches)}")
            appendLine(elevLabel)
            appendLine(mountLabel)
            if (entity.notes.isNotBlank()) {
                appendLine("Notes: ${entity.notes}")
            }
        }.trim()
    }

    class Factory(private val repository: CalculationRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PostCalcViewModel(repository) as T
        }
    }
}
