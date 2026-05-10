package com.example.doodlejump.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.doodlejump.viewmodel.AchievementViewModel

@Composable
fun AchievementsScreen(
    viewModel: AchievementViewModel,
    onBack: () -> Unit
) {
    val achievements = viewModel.achievements.value

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.bg_achievements),
            contentDescription = "Achievements Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.size(40.dp))

            TitleIcon(modifier = Modifier.size(100.dp))

            Spacer(modifier = Modifier.size(30.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                achievements.forEach { achievement ->
                    AchievementBlock(
                        isUnlocked = achievement.isUnlocked,
                        tier = achievement.tier,
                        modifier = Modifier
                            .size(width = 240.dp, height = 280.dp)
                            .padding(bottom = 20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.size(20.dp))

            MenuButton(
                onClick = onBack,
                modifier = Modifier.size(width = 280.dp, height = 100.dp),
                iconResId = R.drawable.btn_back_large
            )

            Spacer(modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun AchievementBlock(
    isUnlocked: Boolean,
    tier: Int,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 100)
    )

    val icon = if (isUnlocked) {
        when (tier) {
            1 -> R.drawable.achievement_block_tier1_unlocked
            2 -> R.drawable.achievement_block_tier2_unlocked
            else -> R.drawable.achievement_block_tier3_unlocked
        }
    } else {
        when (tier) {
            1 -> R.drawable.achievement_block_tier1_locked
            2 -> R.drawable.achievement_block_tier2_locked
            else -> R.drawable.achievement_block_tier3_locked
        }
    }

    Image(
        painter = painterResource(icon),
        contentDescription = "Achievement",
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false
                    }
                )
            },
        contentScale = ContentScale.FillBounds
    )
}
