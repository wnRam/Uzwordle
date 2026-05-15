package uz.angrykitten.uzwordle.data.repository

import uz.angrykitten.uzwordle.data.local.PreferencesDataSource
import uz.angrykitten.uzwordle.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val preferencesDataSource: PreferencesDataSource
) {
    val settings: Flow<UserSettings> = preferencesDataSource.settingsFlow

    suspend fun setDarkMode(enabled: Boolean) =
        preferencesDataSource.updateDarkMode(enabled)

    suspend fun setHardMode(enabled: Boolean) =
        preferencesDataSource.updateHardMode(enabled)

    suspend fun setSoundEnabled(enabled: Boolean) =
        preferencesDataSource.updateSoundEnabled(enabled)

    suspend fun setHapticEnabled(enabled: Boolean) =
        preferencesDataSource.updateHapticEnabled(enabled)

    suspend fun setHighContrast(enabled: Boolean) =
        preferencesDataSource.updateHighContrast(enabled)
}
