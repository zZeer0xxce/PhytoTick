
package com.phytotick.mobile.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.domain.result.DomainResult
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoCard
import com.phytotick.mobile.ui.components.PhytoTextField
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onSignIn: suspend (String, String) -> DomainResult<Unit>,
    onSignedIn: () -> Unit,
) {
    var email by rememberSaveable {
        mutableStateOf("phytotick-test@example.com")
    }

    var password by rememberSaveable {
        mutableStateOf("")
    }

    var isLoading by rememberSaveable {
        mutableStateOf(false)
    }

    var message by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val scope = rememberCoroutineScope()

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "PhytoTick",
            style = MaterialTheme.typography.headlineLarge,
        )

        Text(
            text = "Вход в аккаунт",
            style = MaterialTheme.typography.titleLarge,
        )

        Spacer(modifier = Modifier.height(24.dp))

        PhytoCard {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PhytoTextField(
                    value = email,
                    onValueChange = {
                        email = it
                    },
                    label = "Email",
                    placeholder = "Введите email",
                    enabled = !isLoading,
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Пароль")
                    },
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = PasswordVisualTransformation(),
                )

                message?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                PhytoButton(
                    text =
                        if (isLoading) {
                            "Выполняется вход..."
                        } else {
                            "Войти"
                        },
                    enabled = !isLoading,
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            message = "Заполните email и пароль."
                        } else {
                            scope.launch {
                                isLoading = true
                                message = null

                                when (
                                    onSignIn(email.trim(), password)
                                ) {
                                    is DomainResult.Success -> {
                                        password = ""
                                        onSignedIn()
                                    }

                                    is DomainResult.Failure -> {
                                        message =
                                            "Не удалось войти. Проверьте email, пароль и подключение к интернету."
                                    }
                                }

                                isLoading = false
                            }
                        }
                    },
                )
            }
        }
    }
}
