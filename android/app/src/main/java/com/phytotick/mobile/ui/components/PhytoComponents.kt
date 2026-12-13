
package com.phytotick.mobile.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.ui.theme.LocalPhytoColors
import com.phytotick.mobile.ui.theme.PhytoDimensions
import com.phytotick.mobile.ui.theme.PhytoShapes
import com.phytotick.mobile.ui.theme.PhytoSpacing
import com.phytotick.mobile.ui.theme.PhytoThemeMode

enum class PhytoButtonStyle {
    PRIMARY,
    OUTLINED,
    TEXT,
    DANGER,
}

@Composable
fun PhytoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    style: PhytoButtonStyle = PhytoButtonStyle.PRIMARY,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = LocalPhytoColors.current

    val buttonContent: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PhytoSpacing.space2),
        ) {
            leadingIcon?.invoke()

            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    when (style) {
        PhytoButtonStyle.PRIMARY -> {
            Button(
                onClick = onClick,
                modifier = modifier.heightIn(min = PhytoDimensions.buttonHeight),
                enabled = enabled,
                shape = PhytoShapes.button,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        disabledContainerColor = colors.surface2,
                        disabledContentColor = colors.textSecondary,
                    ),
            ) {
                buttonContent()
            }
        }

        PhytoButtonStyle.OUTLINED -> {
            OutlinedButton(
                onClick = onClick,
                modifier = modifier.heightIn(min = PhytoDimensions.buttonHeight),
                enabled = enabled,
                shape = PhytoShapes.button,
                border = BorderStroke(1.dp, colors.outlineField),
                colors =
                    ButtonDefaults.outlinedButtonColors(
                        contentColor = colors.text,
                    ),
            ) {
                buttonContent()
            }
        }

        PhytoButtonStyle.TEXT -> {
            TextButton(
                onClick = onClick,
                modifier = modifier.heightIn(min = PhytoDimensions.buttonHeight),
                enabled = enabled,
                colors =
                    ButtonDefaults.textButtonColors(
                        contentColor = colors.accent,
                    ),
            ) {
                buttonContent()
            }
        }

        PhytoButtonStyle.DANGER -> {
            TextButton(
                onClick = onClick,
                modifier = modifier.heightIn(min = PhytoDimensions.buttonHeight),
                enabled = enabled,
                colors =
                    ButtonDefaults.textButtonColors(
                        contentColor = colors.danger,
                    ),
            ) {
                buttonContent()
            }
        }
    }
}

@Composable
fun PhytoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    singleLine: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = LocalPhytoColors.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = PhytoDimensions.inputHeight),
        enabled = enabled,
        isError = isError,
        singleLine = singleLine,
        shape = PhytoShapes.field,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        supportingText =
            supportingText?.let { message ->
                { Text(message) }
            },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors =
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.outlineField,
                errorBorderColor = colors.danger,
                focusedLabelColor = colors.accent,
                cursorColor = colors.accent,
                focusedTextColor = colors.text,
                unfocusedTextColor = colors.text,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                disabledContainerColor = colors.surface2,
            ),
    )
}

@Composable
fun PhytoCard(
    modifier: Modifier = Modifier,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout
            .PaddingValues(PhytoSpacing.space4),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalPhytoColors.current

    Card(
        modifier = modifier,
        shape = PhytoShapes.card,
        border = BorderStroke(1.dp, colors.outline),
        colors =
            CardDefaults.cardColors(
                containerColor = colors.surface,
                contentColor = colors.text,
            ),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun PhytoChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalPhytoColors.current

    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = PhytoShapes.chip,
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
            )
        },
        colors =
            FilterChipDefaults.filterChipColors(
                selectedContainerColor = colors.navIndicator,
                selectedLabelColor = colors.text,
                containerColor = colors.surface,
                labelColor = colors.textSecondary,
            ),
    )
}

@Composable
fun PhytoSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalPhytoColors.current

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = PhytoDimensions.minTouchTarget),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.text,
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = colors.thumb,
                    checkedTrackColor = colors.primary,
                    checkedBorderColor = colors.primary,
                    uncheckedThumbColor = colors.textSecondary,
                    uncheckedTrackColor = colors.surface2,
                    uncheckedBorderColor = colors.outlineField,
                ),
        )
    }
}

data class PhytoNavigationItem(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit,
)

@Composable
fun PhytoBottomNavigation(
    items: List<PhytoNavigationItem>,
    modifier: Modifier = Modifier,
) {
    val colors = LocalPhytoColors.current

    NavigationBar(
        modifier = modifier.height(PhytoDimensions.bottomNavigationHeight),
        containerColor = colors.surface2,
        tonalElevation = 0.dp,
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = item.selected,
                onClick = item.onClick,
                icon = item.icon,
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                colors =
                    NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.onPrimary,
                        selectedTextColor = colors.text,
                        indicatorColor = colors.navIndicator,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary,
                    ),
            )
        }
    }
}

@Composable
fun PhytoThemeSettings(
    themeMode: PhytoThemeMode,
    onThemeModeChange: (PhytoThemeMode) -> Unit,
    useDynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(PhytoSpacing.space2),
    ) {
        Text(
            text = "Тема оформления",
            style = MaterialTheme.typography.titleMedium,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(PhytoSpacing.space2),
        ) {
            PhytoThemeMode.values().forEach { mode ->
                val label =
                    when (mode.name) {
                        "SYSTEM" -> "Системная"
                        "LIGHT" -> "Светлая"
                        "DARK" -> "Тёмная"
                        else -> mode.name
                    }

                PhytoButton(
                    text = label,
                    onClick = {
                        onThemeModeChange(mode)
                    },
                    modifier = Modifier.weight(1f),
                    style =
                        if (themeMode == mode) {
                            PhytoButtonStyle.PRIMARY
                        } else {
                            PhytoButtonStyle.OUTLINED
                        },
                )
            }
        }

        PhytoSwitchRow(
            label = "Динамические цвета Material You",
            checked = useDynamicColor,
            onCheckedChange = onDynamicColorChange,
        )
    }
}
