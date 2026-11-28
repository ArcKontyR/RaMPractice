package ru.arckontyr.rampractice.domain.usecases

import ru.arckontyr.core.data.repository.FilterRepository
import ru.arckontyr.core.domain.model.filters.CharacterFilter

class SaveFiltersUseCase(private val repository: FilterRepository) {
    suspend operator fun invoke(filter: CharacterFilter) = repository.save(filter)
}