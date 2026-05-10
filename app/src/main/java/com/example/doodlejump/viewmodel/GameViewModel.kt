package com.example.doodlejump.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.doodlejump.data.*
import kotlin.random.Random

enum class Difficulty {
    EASY,      // <= 100 height
    MEDIUM,    // 101-500 height
    HARD       // 501+ height
}

class GameViewModel : ViewModel() {
    private val platformIdCounter = mutableStateOf(0)
    private val monsterIdCounter = mutableStateOf(0)

    fun getDifficulty(score: Int): Difficulty = when {
        score < 100 -> Difficulty.EASY
        score < 1000 -> Difficulty.MEDIUM
        else -> Difficulty.HARD
    }

    val character = mutableStateOf(Character())
    val platforms = mutableStateOf<List<Platform>>(emptyList())
    val monsters = mutableStateOf<List<Monster>>(emptyList())
    val gameState = mutableStateOf(GameState())
    val rocketActive = mutableStateOf(false)
    val rocketEndTime = mutableStateOf(0L)
    val cameraY = mutableStateOf(0f) // Camera world position (top of screen in world)
    private var lastDownwardVelocityTime = System.currentTimeMillis()

    fun initGame(screenHeight: Float) {
        // Character spawns at center of screen visually (screenHeight/2 in screen space)
        // But in world space, camera is at 0, so character world Y = screenHeight/2
        val characterWorldY = screenHeight / 2
        character.value = Character(x = 540f, y = characterWorldY)
        cameraY.value = 0f
        platforms.value = generateInitialPlatforms(characterWorldY, screenHeight)
        monsters.value = emptyList()
        gameState.value = GameState(score = 0, height = 0)
        rocketActive.value = false
        lastDownwardVelocityTime = System.currentTimeMillis()
        platformIdCounter.value = 0
        monsterIdCounter.value = 0
    }

    fun updateGame(screenWidth: Float, screenHeight: Float, rocketDuration: Long) {
        val char = character.value
        var newVelocityY = char.velocityY + 0.5f // Gravity

        // Check rocket boost
        if (rocketActive.value && System.currentTimeMillis() < rocketEndTime.value) {
            newVelocityY = -28f // Very strong upward velocity during rocket
        } else if (rocketActive.value && System.currentTimeMillis() >= rocketEndTime.value) {
            rocketActive.value = false
        }

        var newY = char.y + newVelocityY

        // Handle screen wrapping
        var newX = char.x + char.velocityX
        if (newX < 0) newX = screenWidth
        if (newX > screenWidth) newX = 0f

        var newIsJumping = char.isJumping

        // Platform collision - check full character height but only when falling
        for (platform in platforms.value) {
            // Check character against platform only when falling (velocityY > 0)
            // Make sure character is above platform in previous frame to land on top
            if (char.velocityY > 0 &&  // Only when falling
                isColliding(
                    newX, newY,  // Full character bounds
                    char.width, char.height,
                    platform.x, platform.y,
                    platform.width, platform.height
                ) &&
                newY + char.height <= platform.y + 40  // Character bottom is near platform top
            ) {
                // Land on platform - position character on top of platform
                newY = platform.y - char.height
                newVelocityY = -25f  // Higher jump
                newIsJumping = true

                // Handle bonus
                if (platform.bonus != null) {
                    handleBonus(platform.bonus!!)
                }

                // Handle breakable platform
                if (platform.type == PlatformType.BREAKABLE) {
                    platforms.value = platforms.value.map {
                        if (it.id == platform.id) it.copy(isBreaking = true, breakingStartTime = System.currentTimeMillis()) else it
                    }
                }

                gameState.value = gameState.value.copy(score = gameState.value.score + 10)
                break
            }
        }

        // Track falling duration - only when moving downward
        if (newVelocityY > 0) {
            // Moving downward (falling)
            if (System.currentTimeMillis() - lastDownwardVelocityTime > 3000) {
                // Falling for more than 3 seconds = game over
                gameState.value = gameState.value.copy(isGameOver = true)
                return
            }
        } else {
            // Moving upward - reset the fall timer
            lastDownwardVelocityTime = System.currentTimeMillis()
        }

        // Monster collision
        for (monster in monsters.value) {
            if (isColliding(newX, newY, char.width, char.height, monster.x, monster.y, monster.width, monster.height)) {
                if (!char.shieldActive) {
                    gameState.value = gameState.value.copy(isGameOver = true)
                    return
                } else {
                    character.value = character.value.copy(shieldActive = false)
                }
            }
        }

        // Game over is checked by fall timer (3 seconds without landing)
        // No need for additional Y position check

        // Update height - track maximum height reached
        // cameraY is negative when character is above starting position
        val currentHeight = (-cameraY.value).toInt()
        val maxHeight = maxOf(gameState.value.height, currentHeight)
        gameState.value = gameState.value.copy(height = maxHeight)

        // Move and update platforms
        platforms.value = platforms.value.mapNotNull { platform ->
            // Remove breaking platforms after 100ms delay
            if (platform.isBreaking) {
                if (System.currentTimeMillis() - platform.breakingStartTime > 100) {
                    null  // Remove platform
                } else {
                    platform  // Keep for now (animation)
                }
            } else {
                if (platform.type == PlatformType.MOVING) {
                    var newPlatformX = platform.x + (platform.direction * 2f)
                    var newDirection = platform.direction
                    if (newPlatformX < 0 || newPlatformX + platform.width > screenWidth) {
                        newDirection *= -1
                        newPlatformX = platform.x + (newDirection * 2f)
                    }
                    platform.copy(x = newPlatformX, direction = newDirection)
                } else {
                    platform
                }
            }
        }

        // Update monsters
        monsters.value = monsters.value.map { monster ->
            var newMonsterX = monster.x + monster.velocityX
            var newVelocityX = monster.velocityX
            if (newMonsterX < 0 || newMonsterX + monster.width > screenWidth) {
                newVelocityX *= -1
                newMonsterX = monster.x + (newVelocityX)
            }
            monster.copy(x = newMonsterX, velocityX = newVelocityX)
        }

        // Generate new platforms when character moves up (camera follows)
        val visibleTop = cameraY.value
        val topPlatformY = platforms.value.minOfOrNull { it.y } ?: visibleTop
        if (topPlatformY > visibleTop - 300) {
            val difficulty = getDifficulty(gameState.value.score)
            generateNewPlatforms(screenWidth, newY, difficulty)
        }

        // Update camera to keep character at center
        val screenCenterY = screenHeight / 2
        val newCameraY = newY - screenCenterY
        cameraY.value = newCameraY

        // Remove off-screen platforms and monsters (far below camera)
        platforms.value = platforms.value.filter { it.y < cameraY.value + screenHeight + 500 }
        monsters.value = monsters.value.filter { it.y < cameraY.value + screenHeight + 500 }

        character.value = Character(
            x = newX,
            y = newY,
            width = char.width,
            height = char.height,
            velocityX = char.velocityX,
            velocityY = newVelocityY,
            isJumping = newIsJumping,
            shieldActive = char.shieldActive
        )
    }

    private fun handleBonus(bonus: BonusType) {
        when (bonus) {
            BonusType.SPRING -> {
                character.value = character.value.copy(velocityY = -35f)  // Extra high jump
            }
            BonusType.ROCKET -> {
                rocketActive.value = true
                rocketEndTime.value = System.currentTimeMillis() + 3000
            }
            BonusType.SHIELD -> {
                character.value = character.value.copy(shieldActive = true)
            }
        }
    }

    private fun removeBreakingPlatforms() {
        // Will be handled in the next updateGame call
    }

    fun moveCharacter(screenWidth: Float, direction: Int) {
        val currentChar = character.value
        val speed = 6f
        character.value = currentChar.copy(velocityX = direction * speed)
    }

    fun stopCharacter() {
        character.value = character.value.copy(velocityX = 0f)
    }

    private fun generateInitialPlatforms(characterY: Float, screenHeight: Float): List<Platform> {
        val platforms = mutableListOf<Platform>()

        // Add starting platform right below character
        platforms.add(
            Platform(
                id = platformIdCounter.value++,
                x = 490f,  // Centered
                y = characterY + 80f,  // Below character
                type = PlatformType.NORMAL
            )
        )

        // Generate platforms from above character down
        var y = characterY - 200f // Start above character
        while (platforms.size < 20 && y < characterY + screenHeight * 2) {
            platforms.add(
                Platform(
                    id = platformIdCounter.value++,
                    x = Random.nextFloat() * (1080 - 120),
                    y = y,
                    type = getRandomPlatformType(),
                    bonus = if (Random.nextFloat() > 0.85f) getRandomBonus() else null
                )
            )
            y += Random.nextFloat() * 200 + 150  // Increased spacing (250-350 pixels apart)
        }
        return platforms
    }

    private fun generateNewPlatforms(screenWidth: Float, characterY: Float, difficulty: Difficulty) {
        val newPlatforms = mutableListOf<Platform>()
        val topY = (platforms.value.minOfOrNull { it.y } ?: characterY)
        var y = topY - 200

        // Difficulty affects platform spacing and monster spawn rate
        val (minSpacing, maxSpacing, monsterChance) = when (difficulty) {
            Difficulty.EASY -> Triple(100f, 200f, 0.95f)      // Close platforms, few monsters
            Difficulty.MEDIUM -> Triple(150f, 300f, 0.90f)    // Medium spacing, more monsters
            Difficulty.HARD -> Triple(200f, 400f, 0.80f)      // Far platforms, lots of monsters
        }

        repeat(5) {
            newPlatforms.add(
                Platform(
                    id = platformIdCounter.value++,
                    x = Random.nextFloat() * (screenWidth - 120),
                    y = y,
                    type = getRandomPlatformType(),
                    bonus = if (Random.nextFloat() > 0.85f) getRandomBonus() else null
                )
            )
            y -= Random.nextFloat() * maxSpacing + minSpacing
        }

        platforms.value = platforms.value + newPlatforms

        // Generate monsters based on difficulty
        if (Random.nextFloat() > monsterChance) {
            monsters.value = monsters.value + Monster(
                id = monsterIdCounter.value++,
                x = Random.nextFloat() * (screenWidth - 60),
                y = (platforms.value.minOfOrNull { it.y } ?: characterY) - 100
            )
        }
    }

    private fun getRandomPlatformType(): PlatformType {
        return when (Random.nextFloat()) {
            in 0f..0.6f -> PlatformType.NORMAL
            in 0.6f..0.75f -> PlatformType.MOVING
            in 0.75f..0.9f -> PlatformType.BREAKABLE
            else -> PlatformType.SPRING
        }
    }

    private fun getRandomBonus(): BonusType {
        return when (Random.nextInt(3)) {
            0 -> BonusType.SPRING
            1 -> BonusType.ROCKET
            else -> BonusType.SHIELD
        }
    }

    private fun isColliding(
        x1: Float, y1: Float, w1: Float, h1: Float,
        x2: Float, y2: Float, w2: Float, h2: Float
    ): Boolean {
        return x1 < x2 + w2 && x1 + w1 > x2 && y1 < y2 + h2 && y1 + h1 > y2
    }
}
