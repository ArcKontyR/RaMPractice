package ru.arckontyr.rampractice.domain.usecases

import ru.arckontyr.core.data.repository.CharacterRepository
import ru.arckontyr.core.extensions.runSuspendCatching
import ru.arckontyr.core.domain.model.Character

class GetCharactersByIDUseCase(
    private val repository: CharacterRepository
) {
    suspend operator fun invoke(id: Int): Result<Character> =
        runSuspendCatching { repository.getCharacterById(id) }
}