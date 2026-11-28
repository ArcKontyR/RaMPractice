package ru.arckontyr.rampractice.domain.usecases

import ru.arckontyr.core.data.repository.FavoriteCharactersRepository
import ru.arckontyr.core.domain.model.Character

class ToggleFavoriteUseCase(private val repository: FavoriteCharactersRepository) {
    suspend operator fun invoke(character: Character) = repository.toggle(character)
}