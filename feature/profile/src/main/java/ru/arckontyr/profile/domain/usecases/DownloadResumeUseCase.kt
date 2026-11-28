package ru.arckontyr.profile.domain.usecases

import ru.arckontyr.profile.repository.ProfileRepository

class DownloadResumeUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(url: String) = repository.downloadResume(url)
}