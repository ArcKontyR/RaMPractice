package ru.arckontyr.profile.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.arckontyr.core.domain.model.Profile
import ru.arckontyr.core.extensions.runSuspendCatching
import ru.arckontyr.profile.R
import ru.arckontyr.profile.domain.usecases.DownloadResumeUseCase
import ru.arckontyr.profile.domain.usecases.GetProfileUseCase

class ProfileViewModel(
    getProfile: GetProfileUseCase,
    private val downloadResumeUseCase: DownloadResumeUseCase,
) : ViewModel() {

    private val _loadError = MutableStateFlow(false)
    val loadError = _loadError.asStateFlow()

    val profile: StateFlow<Profile?> = getProfile()
        .catch { _loadError.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _openPdf = MutableSharedFlow<Uri>(extraBufferCapacity = 1)
    val openPdf: SharedFlow<Uri> = _openPdf.asSharedFlow()

    private val _resumeMessages = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val resumeMessages: SharedFlow<Int> = _resumeMessages.asSharedFlow()
    private var resumeJob: Job? = null

    fun downloadResume(url: String) {
        if (resumeJob?.isActive == true) return
        resumeJob = viewModelScope.launch {
            runSuspendCatching { downloadResumeUseCase(url) }
                .onSuccess { uri ->
                    if (uri == null) _resumeMessages.emit(R.string.profile_resume_pending)
                    else _openPdf.emit(uri)
                }
                .onFailure { _resumeMessages.emit(R.string.profile_resume_error) }
        }
    }
}
