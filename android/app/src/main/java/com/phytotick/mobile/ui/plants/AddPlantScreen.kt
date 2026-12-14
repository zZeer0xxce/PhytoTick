
package com.phytotick.mobile.ui.plants

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.components.PhytoTextField
import com.phytotick.mobile.ui.theme.LocalPhytoColors

@Composable
fun AddPlantScreen(
    uiState: PlantsUiState,
    onBack: () -> Unit,
    onAddPlant: (String, String?) -> Unit,
) {
    var name by rememberSaveable {
        mutableStateOf("")
    }

    var notes by rememberSaveable {
        mutableStateOf("")
    }

    var submitted by rememberSaveable {
        mutableStateOf(false)
    }

    val colors = LocalPhytoColors.current

    val isAdding =
        when (uiState) {
            is PlantsUiState.Content -> uiState.isAdding
            is PlantsUiState.Empty -> uiState.isAdding
            else -> false
        }

    val message =
        when (uiState) {
            is PlantsUiState.Content -> uiState.message
            is PlantsUiState.Empty -> uiState.message
            is PlantsUiState.Error -> uiState.message
            is PlantsUiState.Loading -> null
        }

    val messageIsError =
        when (uiState) {
            is PlantsUiState.Content -> uiState.messageIsError
            is PlantsUiState.Empty -> uiState.messageIsError
            is PlantsUiState.Error -> true
            is PlantsUiState.Loading -> false
        }

    val canAdd =
        uiState is PlantsUiState.Content ||
            uiState is PlantsUiState.Empty

    // Return to the collection only after successful creation.
    LaunchedEffect(submitted, isAdding, message, messageIsError) {
        if (
            submitted &&
            !isAdding &&
            message != null &&
            !messageIsError
        ) {
            onBack()
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "‹  Назад",
                color = colors.accent,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Новое растение",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.text,
        )

        Text(
            text = "Добавьте растение в свою коллекцию",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Название растения",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
        )

        PhytoTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = "Например, Монстера",
            enabled = !isAdding,
            isError = submitted && name.isBlank(),
            singleLine = true,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Заметки",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
        )

        PhytoTextField(
            value = notes,
            onValueChange = { notes = it },
            placeholder = "Описание или особенности ухода",
            enabled = !isAdding,
            singleLine = false,
        )

        if (submitted && message != null) {
            Text(
                text = message,
                color = if (messageIsError) colors.danger else colors.accent,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        if (uiState is PlantsUiState.Error) {
            Text(
                text = "Сначала восстановите подключение и загрузите коллекцию.",
                color = colors.danger,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        PhytoButton(
            text =
                if (isAdding) {
                    "Добавляем растение..."
                } else {
                    "Добавить растение"
                },
            enabled = canAdd && !isAdding && name.isNotBlank(),
            onClick = {
                submitted = true
                onAddPlant(
                    name.trim(),
                    notes.trim().takeIf { it.isNotEmpty() },
                )
            },
        )

        PhytoButton(
            text = "📷  Определить по фото (скоро)",
            enabled = false,
            style = PhytoButtonStyle.OUTLINED,
            onClick = {},
        )
    }
}
