package com.example.doodlejump.data

data class Achievement(
    val id: Int,
    val name: String,
    val tier: Int, // 1, 2, 3
    val isUnlocked: Boolean,
    val scoreRequirement: Int // Score needed to unlock
)

fun createDefaultAchievements(): List<Achievement> = listOf(
    Achievement(1, "Novice", 1, false, 100),
    Achievement(2, "Expert", 2, false, 1000),
    Achievement(3, "Legend", 3, false, 5000)
)
