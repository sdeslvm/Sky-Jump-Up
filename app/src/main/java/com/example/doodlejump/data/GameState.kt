package com.example.doodlejump.data

data class GameState(
    val score: Int = 0,
    val height: Int = 0,
    val isGameOver: Boolean = false,
    val isWon: Boolean = false
)

data class Character(
    val x: Float = 540f,
    val y: Float = 1800f,
    val width: Float = 60f,
    val height: Float = 80f,
    val velocityX: Float = 0f,
    val velocityY: Float = 0f,
    val isJumping: Boolean = false,
    val shieldActive: Boolean = false
)

data class Platform(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float = 120f,
    val height: Float = 20f,
    val type: PlatformType,
    val isBreaking: Boolean = false,
    val breakingStartTime: Long = 0L,  // When breaking started (for animation delay)
    val bonus: BonusType? = null,
    val direction: Int = 1 // 1 for right, -1 for left (for moving platforms)
)

enum class PlatformType {
    NORMAL,
    MOVING,
    BREAKABLE,
    SPRING
}

enum class BonusType {
    SPRING,
    ROCKET,
    SHIELD
}

data class Monster(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float = 60f,
    val height: Float = 60f,
    val velocityX: Float = 3f
)
