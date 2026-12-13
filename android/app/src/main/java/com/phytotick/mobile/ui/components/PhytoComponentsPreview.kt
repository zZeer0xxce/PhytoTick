
package com.phytotick.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.ui.theme.PhytoThemeMode
import com.phytotick.mobile.ui.theme.PhytoTickMobileTheme

@Preview(
    name = "PhytoTick Light",
    showBackground = true,
    widthDp = 360,
)
@Composable
private fun PhytoComponentsLightPreview() {
    PhytoTickMobileTheme(
        themeMode = PhytoThemeMode.LIGHT,
    ) {
        PhytoComponentsContent()
    }
}

@Preview(
    name = "PhytoTick Dark",
    showBackground = true,
    widthDp = 360,
)
@Composable
private fun PhytoComponentsDarkPreview() {
    PhytoTickMobileTheme(
        themeMode = PhytoThemeMode.DARK,
    ) {
        PhytoComponentsContent()
    }
}

@Composable
private fun PhytoComponentsContent() {
    Surface(
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "PhytoTick",
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = "Переиспользуемые компоненты",
                style = MaterialTheme.typography.titleLarge,
            )

            PhytoButton(
                text = "Добавить растение",
                onClick = {},
            )

            PhytoButton(
                text = "Заменить фото",
                onClick = {},
                style = PhytoButtonStyle.OUTLINED,
            )

            PhytoButton(
                text = "Удалить растение",
                onClick = {},
                style = PhytoButtonStyle.DANGER,
            )

            PhytoTextField(
                value = "Санни",
                onValueChange = {},
                label = "Название растения",
                placeholder = "Введите название",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PhytoChip(
                    text = "Все",
                    selected = true,
                    onClick = {},
                )

                PhytoChip(
                    text = "Комнатные",
                    selected = false,
                    onClick = {},
                )
            }

            PhytoCard {
                Text(
                    text = "Уход на сегодня",
                    style = MaterialTheme.typography.titleMedium,
                )

                Text(
                    text = "Не забудьте полить Санни.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            PhytoSwitchRow(
                label = "Напоминания",
                checked = true,
                onCheckedChange = {},
            )
        }
    }
}
