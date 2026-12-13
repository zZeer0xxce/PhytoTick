
package com.phytotick.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.ui.components.PhytoBottomNavigation
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoChip
import com.phytotick.mobile.ui.components.PhytoNavigationItem
import com.phytotick.mobile.ui.components.PhytoSwitchRow
import com.phytotick.mobile.ui.components.PhytoTextField
import com.phytotick.mobile.ui.components.PhytoThemeSettings
import com.phytotick.mobile.ui.theme.PhytoSpacing
import com.phytotick.mobile.ui.theme.PhytoThemeMode
import com.phytotick.mobile.ui.theme.PhytoTickMobileTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            var themeModeName by rememberSaveable {
                mutableStateOf(PhytoThemeMode.SYSTEM.name)
            }

            var useDynamicColor by rememberSaveable {
                mutableStateOf(false)
            }

            val themeMode = PhytoThemeMode.valueOf(themeModeName)

            PhytoTickMobileTheme(
                themeMode = themeMode,
                useDynamicColor = useDynamicColor,
            ) {
                PhytoComponentGallery(
                    themeMode = themeMode,
                    onThemeModeChange = {
                        themeModeName = it.name
                    },
                    useDynamicColor = useDynamicColor,
                    onDynamicColorChange = {
                        useDynamicColor = it
                    },
                )
            }
        }
    }
}

@Composable
private fun PhytoComponentGallery(
    themeMode: PhytoThemeMode,
    onThemeModeChange: (PhytoThemeMode) -> Unit,
    useDynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    var plantName by rememberSaveable {
        mutableStateOf("Санни")
    }

    var added by rememberSaveable {
        mutableStateOf(false)
    }

    var notifications by rememberSaveable {
        mutableStateOf(true)
    }

    var selectedFilter by rememberSaveable {
        mutableStateOf("Все")
    }

    var selectedTab by rememberSaveable {
        mutableStateOf("Растения")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            PhytoBottomNavigation(
                items =
                    listOf(
                        PhytoNavigationItem(
                            label = "Растения",
                            selected = selectedTab == "Растения",
                            onClick = {
                                selectedTab = "Растения"
                            },
                            icon = {
                                Text("🌿")
                            },
                        ),
                        PhytoNavigationItem(
                            label = "Уход",
                            selected = selectedTab == "Уход",
                            onClick = {
                                selectedTab = "Уход"
                            },
                            icon = {
                                Text("💧")
                            },
                        ),
                        PhytoNavigationItem(
                            label = "Профиль",
                            selected = selectedTab == "Профиль",
                            onClick = {
                                selectedTab = "Профиль"
                            },
                            icon = {
                                Text("👤")
                            },
                        ),
                    ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(innerPadding)
                    .padding(PhytoSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(PhytoSpacing.space4),
        ) {
            Text(
                text = "PhytoTick",
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = "Галерея компонентов",
                style = MaterialTheme.typography.titleLarge,
            )

            PhytoCard {
                PhytoThemeSettings(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    useDynamicColor = useDynamicColor,
                    onDynamicColorChange = onDynamicColorChange,
                )
            }

            Text(
                text = "Фильтры",
                style = MaterialTheme.typography.titleMedium,
            )

            androidx.compose.foundation.layout.Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Все", "Комнатные", "Садовые").forEach { filter ->
                    PhytoChip(
                        text = filter,
                        selected = selectedFilter == filter,
                        onClick = {
                            selectedFilter = filter
                        },
                    )
                }
            }

            Text(
                text = "Новое растение",
                style = MaterialTheme.typography.titleMedium,
            )

            PhytoTextField(
                value = plantName,
                onValueChange = {
                    plantName = it
                },
                label = "Название растения",
                placeholder = "Введите название",
            )

            PhytoButton(
                text = if (added) "Растение добавлено" else "Добавить растение",
                onClick = {
                    added = plantName.isNotBlank()
                },
            )

            PhytoButton(
                text = "Сбросить",
                onClick = {
                    plantName = ""
                    added = false
                },
                style = PhytoButtonStyle.OUTLINED,
            )

            PhytoCard {
                Text(
                    text = if (added) plantName else "Уход на сегодня",
                    style = MaterialTheme.typography.titleMedium,
                )

                Text(
                    text =
                        if (added) {
                            "Растение добавлено в список."
                        } else {
                            "Полить Санни, проверить влажность почвы."
                        },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            PhytoCard {
                PhytoSwitchRow(
                    label = "Напоминания",
                    checked = notifications,
                    onCheckedChange = {
                        notifications = it
                    },
                )
            }
        }
    }
}
