package com.example.doodlejump.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.doodlejump.R
import com.example.doodlejump.data.BonusType
import com.example.doodlejump.data.PlatformType
import com.example.doodlejump.viewmodel.AchievementViewModel
import com.example.doodlejump.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    achievementViewModel: AchievementViewModel,
    onGameOver: (height: Int, score: Int) -> Unit,
    onWin: () -> Unit,
    onMenu: () -> Unit = {}
) {
    val character = viewModel.character
    val platforms = viewModel.platforms
    val monsters = viewModel.monsters
    val gameState = viewModel.gameState
    val cameraY = viewModel.cameraY

    var screenWidth by remember { mutableStateOf(1080f) }
    var screenHeight by remember { mutableStateOf(1920f) }
    var touchX by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        screenWidth = 1080f
        screenHeight = 1920f
        viewModel.initGame(screenHeight)
    }

    LaunchedEffect(gameState.value) {
        if (gameState.value.isGameOver) {
            delay(300)
            onGameOver(gameState.value.height, gameState.value.score)
        }
    }

    LaunchedEffect(Unit) {
        while (!gameState.value.isGameOver) {
            viewModel.updateGame(screenWidth, screenHeight, 3000)
            achievementViewModel.updateAchievements(gameState.value.score)
            delay(16) // ~60 FPS
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    touchX = offset.x
                    if (offset.x < screenWidth / 2) {
                        viewModel.moveCharacter(screenWidth, -1) // Move left
                    } else {
                        viewModel.moveCharacter(screenWidth, 1) // Move right
                    }
                }
            }
    ) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = "Game Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Calculate visual position offset (camera)
        val cameraOffset = cameraY.value

        // Draw platforms
        platforms.value.forEach { platform ->
            val platformIcon = when (platform.type) {
                PlatformType.NORMAL -> R.drawable.platform_normal
                PlatformType.MOVING -> R.drawable.platform_moving
                PlatformType.BREAKABLE -> R.drawable.platform_breakable
                PlatformType.SPRING -> R.drawable.platform_spring
            }

            val screenY = platform.y - cameraOffset

            Image(
                painter = painterResource(platformIcon),
                contentDescription = "Platform",
                modifier = Modifier
                    .size(width = 120.dp, height = 20.dp)
                    .align(Alignment.TopStart)
                    .graphicsLayer(
                        translationX = platform.x,
                        translationY = screenY
                    ),
                contentScale = ContentScale.FillBounds
            )

            // Draw bonus if present
            if (platform.bonus != null) {
                val bonusIcon = when (platform.bonus) {
                    BonusType.SPRING -> R.drawable.bonus_spring
                    BonusType.ROCKET -> R.drawable.bonus_rocket
                    BonusType.SHIELD -> R.drawable.bonus_shield
                }

                Image(
                    painter = painterResource(bonusIcon),
                    contentDescription = "Bonus",
                    modifier = Modifier
                        .size(width = 30.dp, height = 30.dp)
                        .align(Alignment.TopStart)
                        .graphicsLayer(
                            translationX = platform.x + 45,
                            translationY = screenY - 15
                        ),
                    contentScale = ContentScale.FillBounds
                )
            }
        }

        // Draw monsters
        monsters.value.forEach { monster ->
            val screenY = monster.y - cameraOffset

            Image(
                painter = painterResource(R.drawable.monster),
                contentDescription = "Monster",
                modifier = Modifier
                    .size(width = 60.dp, height = 60.dp)
                    .align(Alignment.TopStart)
                    .graphicsLayer(
                        translationX = monster.x,
                        translationY = screenY
                    ),
                contentScale = ContentScale.FillBounds
            )
        }

        // Draw character (always at center of screen visually)
        val characterScale by animateFloatAsState(
            targetValue = if (character.value.shieldActive) 1.1f else 1.0f,
            animationSpec = tween(durationMillis = 200)
        )

        val charScreenY = character.value.y - cameraOffset

        Image(
            painter = painterResource(R.drawable.character),
            contentDescription = "Character",
            modifier = Modifier
                .size(width = 60.dp, height = 80.dp)
                .align(Alignment.TopStart)
                .graphicsLayer(
                    translationX = character.value.x,
                    translationY = charScreenY,
                    scaleX = characterScale,
                    scaleY = characterScale
                ),
            contentScale = ContentScale.FillBounds
        )

        // HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Menu button
                Image(
                    painter = painterResource(R.drawable.btn_menu_game),
                    contentDescription = "Menu",
                    modifier = Modifier
                        .size(width = 60.dp, height = 40.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                onMenu()
                            }
                        },
                    contentScale = ContentScale.FillBounds
                )

                // Score display
                Box(
                    modifier = Modifier
                        .size(width = 280.dp, height = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Score background
                    Image(
                        painter = painterResource(R.drawable.score_bg),
                        contentDescription = "Score background",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillBounds
                    )

                    // Score content
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(15.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Score icon
                        Image(
                            painter = painterResource(R.drawable.score_icon),
                            contentDescription = "Score icon",
                            modifier = Modifier.size(50.dp),
                            contentScale = ContentScale.FillBounds
                        )

                        // Score text
                        Text(
                            text = "${gameState.value.score}",
                            fontSize = 32.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
