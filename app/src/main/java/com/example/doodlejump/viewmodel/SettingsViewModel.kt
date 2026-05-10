package com.example.doodlejump.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.doodlejump.data.SoundSettings

class SettingsViewModel : ViewModel() {
    val soundSettings = mutableStateOf(SoundSettings(musicEnabled = true, sfxEnabled = true))

    fun toggleMusic() {
        soundSettings.value = soundSettings.value.copy(musicEnabled = !soundSettings.value.musicEnabled)
    }

    fun toggleSfx() {
        soundSettings.value = soundSettings.value.copy(sfxEnabled = !soundSettings.value.sfxEnabled)
    }
}
