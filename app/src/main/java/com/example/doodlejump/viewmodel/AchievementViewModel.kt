package com.example.doodlejump.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.doodlejump.data.Achievement
import com.example.doodlejump.data.createDefaultAchievements

class AchievementViewModel : ViewModel() {
    val achievements = mutableStateOf(createDefaultAchievements())

    fun updateAchievements(currentScore: Int) {
        achievements.value = achievements.value.map { achievement ->
            if (!achievement.isUnlocked && currentScore >= achievement.scoreRequirement) {
                achievement.copy(isUnlocked = true)
            } else {
                achievement
            }
        }
    }
}
