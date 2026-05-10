package com.example.doodlejump.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.doodlejump.R

@Composable
fun MenuScreen(
    onStartGame: () -> Unit,
    onSettings: () -> Unit,
    onAchievements: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.bg_menu),
            contentDescription = "Menu Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.size(60.dp))

            TitleIcon(modifier = Modifier.size(120.dp))

            Spacer(modifier = Modifier.size(40.dp))

            MenuButton(
                onClick = onStartGame,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_play
            )

            Spacer(modifier = Modifier.size(30.dp))

            MenuButton(
                onClick = onSettings,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_settings
            )

            Spacer(modifier = Modifier.size(20.dp))

            MenuButton(
                onClick = onAchievements,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_achievements
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun MenuButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconResId: Int
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = tween(durationMillis = 100)
    )

    Image(
        painter = painterResource(iconResId),
        contentDescription = "Menu button",
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                        onClick()
                    }
                )
            },
        contentScale = ContentScale.FillBounds
    )
}

@Composable
fun TitleIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.icon_title),
        contentDescription = "Title icon",
        modifier = modifier,
        contentScale = ContentScale.FillBounds
    )
}
