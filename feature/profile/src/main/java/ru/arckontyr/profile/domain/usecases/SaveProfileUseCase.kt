package ru.arckontyr.profile.domain.usecases

import ru.arckontyr.core.domain.model.Profile
import ru.arckontyr.profile.repository.ProfileRepository

class SaveProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(profile: Profile) = repository.save(profile)
}