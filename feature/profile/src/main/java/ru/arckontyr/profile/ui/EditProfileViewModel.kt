package ru.arckontyr.profile.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.arckontyr.core.common.isValidTime
import ru.arckontyr.profile.common.LessonReminderScheduler
import ru.arckontyr.core.domain.model.Profile
import ru.arckontyr.core.extensions.runSuspendCatching
import ru.arckontyr.profile.R
import ru.arckontyr.profile.domain.usecases.GetProfileUseCase
import ru.arckontyr.profile.domain.usecases.SaveProfileUseCase
import java.util.Calendar

class EditProfileViewModel(
    private val getProfile: GetProfileUseCase,
    private val saveProfile: SaveProfileUseCase,
    private val scheduler: LessonReminderScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(Profile.Default)
    val uiState: StateFlow<Profile> = _uiState.asStateFlow()

    private val _timeError = MutableStateFlow<Int?>(null)
    val timeError = _timeError.asStateFlow()

    private val _error = MutableStateFlow<Int?>(null)
    val error = _error.asStateFlow()
    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    private val loaded = MutableStateFlow(false)
    val canSave: StateFlow<Boolean> = combine(_uiState, loaded) { profile, isLoaded ->
        isLoaded && profile.lessonTime.isValidTime()
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        viewModelScope.launch {
            runSuspendCatching { getProfile().first() }
                .onSuccess { stored ->
                    _uiState.update { draft -> stored.copy(avatarUri = draft.avatarUri.ifBlank { stored.avatarUri }) }
                    loaded.value = true
                }
                .onFailure { _error.value = R.string.profile_load_error }
        }
    }

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v) }
    fun onJobChange(v: String) = _uiState.update { it.copy(job = v) }
    fun onAvatarChange(v: Uri) = _uiState.update { it.copy(avatarUri = v.toString()) }
    fun onResumeChange(v: String) = _uiState.update { it.copy(resumeUrl = v) }
    fun onLessonTimeChange(v: String) {
        _uiState.update { it.copy(lessonTime = v)}
        _timeError.value = if (v.isValidTime()) null else R.string.profile_time_format
    }

    fun onReset() { _uiState.value = Profile.Default }

    fun canScheduleExactAlarm() = scheduler.canScheduleExactAlarm()

    fun showError(message: Int) {
        _error.value = message
    }

    fun onApply(onDone: () -> Unit) {
        if (_saving.value || !loaded.value) return
        val current = _uiState.value
        if (!current.lessonTime.isValidTime()) {
            _timeError.value = R.string.profile_time_format
            return
        }
        if (!canScheduleExactAlarm()) {
            showError(R.string.profile_exact_alarm_required)
            return
        }
        _error.value = null
        _saving.value = true
        viewModelScope.launch {
            try {
                if (runSuspendCatching { saveProfile(current) }.isFailure) {
                    showError(R.string.profile_save_error)
                    return@launch
                }
                if (runSuspendCatching {
                    scheduler.schedule(current.name, nextLessonTime(current.lessonTime))
                }.isFailure) {
                    showError(R.string.profile_reminder_error)
                    return@launch
                }
                onDone()
            } finally {
                _saving.value = false
            }
        }
    }

    private fun nextLessonTime(time: String): Long {
        val (hour, minute) = time.split(':').map(String::toInt)
        val now = System.currentTimeMillis()
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
    }
}
