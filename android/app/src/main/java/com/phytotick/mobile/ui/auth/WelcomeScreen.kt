package com.phytotick.mobile.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.ui.components.PhytoButton
import com.phytotick.mobile.ui.components.PhytoButtonStyle
import com.phytotick.mobile.ui.theme.LocalPhytoColors

@Composable
fun WelcomeScreen(
    onStart: () -> Unit,
    onSignIn: () -> Unit,
) {
    val colors = LocalPhytoColors.current

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Surface(
            modifier = Modifier.size(220.dp),
            shape = CircleShape,
            color = colors.tint,
        ) {
            Icon(
                imageVector = Icons.Filled.Eco,
                contentDescription = "PhytoTick",
                modifier =
                    Modifier
                        .padding(52.dp)
                        .size(116.dp),
                tint = colors.primaryStrong,
            )
        }

        Text(
            text = "Добро пожаловать\nв мир растений",
            modifier = Modifier.padding(top = 28.dp),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = colors.text,
            textAlign = TextAlign.Start,
        )

        Text(
            text = "Определяйте растения по фото, узнавайте всё об уходе и получайте напоминания о поливе.",
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Start,
        )

        Spacer(modifier = Modifier.weight(1f))

        PhytoButton(
            text = "Начать",
            onClick = onStart,
        )

        PhytoButton(
            text = "У меня уже есть аккаунт",
            onClick = onSignIn,
            style = PhytoButtonStyle.TEXT,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
        )
    }
}
