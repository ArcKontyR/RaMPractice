package ru.arckontyr.profile.domain.usecases

import kotlinx.coroutines.flow.Flow
import ru.arckontyr.profile.repository.ProfileRepository
import ru.arckontyr.core.domain.model.Profile

class GetProfileUseCase(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<Profile> = repository.profile
}