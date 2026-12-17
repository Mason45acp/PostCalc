package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.PostLengthCalculator
import com.example.ui.CalculatorUiState
import com.example.ui.PostCalcViewModel
import com.example.ui.components.BaseEmbedmentCard
import com.example.ui.components.PostElevationDiagramCard
import com.example.ui.components.ResultHeroCard
import com.example.ui.components.RoadDropInputCard
import com.example.ui.components.SignHeightInputCard

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    viewModel: PostCalcViewModel,
    onShareCurrent: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            // Canonical 2-pane tablet / landscape layout: pinned visual summary left, inputs right
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.48f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ResultHeroCard(
                        result = uiState.result,
                        activeLabel = uiState.activeSpecLabel,
                        onSaveClick = viewModel::openSaveDialog,
                        onShareClick = onShareCurrent
                    )
                    PostElevationDiagramCard(
                        input = uiState.input,
                        result = uiState.result
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(0.52f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CalculatorInputStack(uiState = uiState, viewModel = viewModel)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        } else {
            // Mobile-first vertical scrollable layout with max width constraint for foldables
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(PaddingValues(horizontal = 16.dp, vertical = 10.dp)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ResultHeroCard(
                        result = uiState.result,
                        activeLabel = uiState.activeSpecLabel,
                        onSaveClick = viewModel::openSaveDialog,
                        onShareClick = onShareCurrent
                    )

                    PostElevationDiagramCard(
                        input = uiState.input,
                        result = uiState.result
                    )

                    CalculatorInputStack(uiState = uiState, viewModel = viewModel)

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }

    if (uiState.showSaveDialog) {
        SaveCalculationDialog(
            initialLabel = uiState.activeSpecLabel,
            summaryLine = buildString {
                val stock = uiState.result.recommendedStockFeet?.let { "$it' stock" } ?: "Custom"
                append("$stock • Exact ${PostLengthCalculator.formatFeetInches(uiState.result.exactTotalInches)}")
            },
            onDismiss = viewModel::dismissSaveDialog,
            onConfirm = { label, notes ->
                viewModel.saveCurrentCalculation(label, notes)
            }
        )
    }
}

@Composable
private fun CalculatorInputStack(
    uiState: CalculatorUiState,
    viewModel: PostCalcViewModel
) {
    SignHeightInputCard(
        input = uiState.input,
        result = uiState.result,
        unitStyle = uiState.preferences.unitInputStyle,
        showAdvanced = uiState.showAdvancedSignOptions,
        onHeightModeChange = viewModel::setHeightInputMode,
        onMountingHeightChange = viewModel::updateMountingHeightInches,
        onTotalHeightChange = viewModel::updateTotalHeightAboveRoadInches,
        onSignHeightChange = viewModel::updateSignHeightInches,
        onPlaqueHeightChange = viewModel::updatePlaqueHeightInches,
        onTopRecessChange = viewModel::updateTopRecessInches,
        onSignShapeChange = viewModel::selectSignShape,
        onToggleAdvanced = viewModel::toggleAdvancedSignOptions
    )

    RoadDropInputCard(
        input = uiState.input,
        result = uiState.result,
        unitStyle = uiState.preferences.unitInputStyle,
        onElevationDirectionChange = viewModel::setElevationDirection,
        onDropModeChange = viewModel::setDropInputMode,
        onRoadDropChange = viewModel::updateRoadDropInches,
        onLateralOffsetChange = viewModel::updateLateralOffsetFeet,
        onSlopeRatioChange = viewModel::updateSlopeRatio
    )

    BaseEmbedmentCard(
        input = uiState.input,
        result = uiState.result,
        onMountTypeChange = viewModel::setMountType,
        onToggleLock = viewModel::toggleBaseDepthLock,
        onBaseDepthChange = viewModel::updateBaseEmbedmentInches,
        onResetToEightInches = viewModel::resetBaseToEightInches
    )
}

@Composable
private fun SaveCalculationDialog(
    initialLabel: String,
    summaryLine: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var locationLabel by remember(initialLabel) { mutableStateOf(initialLabel) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_save_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = summaryLine,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = locationLabel,
                    onValueChange = { locationLabel = it },
                    label = { Text(stringResource(R.string.dialog_save_location_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_save_location_hint)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_location_input")
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.dialog_save_notes_label)) },
                    placeholder = { Text(stringResource(R.string.dialog_save_notes_hint)) },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_notes_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(locationLabel, notes) },
                modifier = Modifier.testTag("confirm_save_button")
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_save_button")
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        }
    )
}
