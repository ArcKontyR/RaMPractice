package ru.arckontyr.core.data.repository

import kotlinx.coroutines.flow.Flow
import ru.arckontyr.core.data.datastore.FilterDatastore
import ru.arckontyr.core.domain.model.filters.CharacterFilter

class FilterRepository(
    private val dataStore: FilterDatastore
) {
    val filters: Flow<CharacterFilter> = dataStore.filters
    suspend fun save(filter: CharacterFilter) = dataStore.save(filter)
}