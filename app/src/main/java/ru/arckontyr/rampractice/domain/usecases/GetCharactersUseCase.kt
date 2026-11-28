package ru.arckontyr.rampractice.domain.usecases

import ru.arckontyr.core.data.repository.CharacterRepository
import ru.arckontyr.core.extensions.runSuspendCatching
import ru.arckontyr.core.domain.model.Character
import ru.arckontyr.core.domain.model.filters.CharacterFilter

class GetCharactersUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(filter: CharacterFilter): Result<List<Character>> =
        runSuspendCatching { repository.getCharacters(filter) }
}