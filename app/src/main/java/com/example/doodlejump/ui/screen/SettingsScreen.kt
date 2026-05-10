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
import com.example.doodlejump.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val soundSettings = viewModel.soundSettings.value

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.bg_settings),
            contentDescription = "Settings Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.size(100.dp))

            TitleIcon(modifier = Modifier.size(100.dp))

            Spacer(modifier = Modifier.size(80.dp))

            // Music toggle
            ToggleButton(
                isActive = soundSettings.musicEnabled,
                onClick = { viewModel.toggleMusic() },
                modifier = Modifier.size(width = 200.dp, height = 80.dp),
                onIcon = R.drawable.btn_music_on,
                offIcon = R.drawable.btn_music_off
            )

            Spacer(modifier = Modifier.size(50.dp))

            // SFX toggle
            ToggleButton(
                isActive = soundSettings.sfxEnabled,
                onClick = { viewModel.toggleSfx() },
                modifier = Modifier.size(width = 200.dp, height = 80.dp),
                onIcon = R.drawable.btn_sfx_on,
                offIcon = R.drawable.btn_sfx_off
            )

            Spacer(modifier = Modifier.weight(1f))

            // Back button
            MenuButton(
                onClick = onBack,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_back_large
            )

            Spacer(modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
fun ToggleButton(
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onIcon: Int,
    offIcon: Int
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = tween(durationMillis = 100)
    )

    Image(
        painter = painterResource(
            if (isActive) onIcon else offIcon
        ),
        contentDescription = "Toggle button",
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
