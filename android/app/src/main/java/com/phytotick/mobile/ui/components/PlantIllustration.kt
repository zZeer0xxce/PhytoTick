package com.phytotick.mobile.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.phytotick.mobile.ui.theme.LocalPhytoColors

@Composable
fun PlantIllustration(modifier: Modifier = Modifier) {
    val colors = LocalPhytoColors.current

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(196.dp)
                    .clip(CircleShape)
                    .background(colors.heroCircle),
        )

        Box(
            modifier =
                Modifier
                    .offset(y = 8.dp)
                    .size(width = 4.dp, height = 142.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.primaryStrong),
        )

        Box(
            modifier =
                Modifier
                    .offset(x = (-38).dp, y = (-43).dp)
                    .size(width = 43.dp, height = 76.dp)
                    .rotate(-42f)
                    .clip(CircleShape)
                    .background(colors.primaryStrong),
        )

        Box(
            modifier =
                Modifier
                    .offset(x = 34.dp, y = (-55).dp)
                    .size(width = 43.dp, height = 78.dp)
                    .rotate(42f)
                    .clip(CircleShape)
                    .background(colors.primaryStrong),
        )

        Box(
            modifier =
                Modifier
                    .offset(x = (-5).dp, y = (-83).dp)
                    .size(width = 40.dp, height = 72.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
        )

        Box(
            modifier =
                Modifier
                    .offset(x = (-55).dp, y = 2.dp)
                    .size(width = 38.dp, height = 64.dp)
                    .rotate(-62f)
                    .clip(CircleShape)
                    .background(colors.primaryStrong.copy(alpha = 0.9f)),
        )

        Box(
            modifier =
                Modifier
                    .offset(x = 51.dp, y = 3.dp)
                    .size(width = 38.dp, height = 64.dp)
                    .rotate(62f)
                    .clip(CircleShape)
                    .background(colors.primaryStrong.copy(alpha = 0.9f)),
        )

        Box(
            modifier =
                Modifier
                    .offset(y = 69.dp)
                    .size(width = 112.dp, height = 82.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = 22.dp,
                            bottomEnd = 22.dp,
                        ),
                    ).background(
                        androidx.compose.ui.graphics
                            .Color(0xFFC77B50),
                    ),
        )

        Box(
            modifier =
                Modifier
                    .offset(y = 52.dp)
                    .size(width = 122.dp, height = 15.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        androidx.compose.ui.graphics
                            .Color(0xFFD58D61),
                    ),
        )
    }
}
