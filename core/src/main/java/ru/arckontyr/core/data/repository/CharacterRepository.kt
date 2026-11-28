package ru.arckontyr.core.data.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import ru.arckontyr.core.domain.model.Character
import ru.arckontyr.core.data.mapper.toDomain
import ru.arckontyr.core.domain.model.filters.CharacterFilter
import ru.arckontyr.core.network.RaMApi

class CharacterRepository(
    private val api: RaMApi,
    private val ioDispatcher: CoroutineDispatcher
) {

    suspend fun getCharacters(filter: CharacterFilter): List<Character> =
        withContext(ioDispatcher) {
            api.getCharacters(
                LIMIT,
                name = filter.name.ifBlank { null },
                status = filter.status?.state,
                species = filter.species.ifBlank { null },
                type = filter.type.ifBlank { null },
                gender = filter.gender?.state
            ).results.map { it.toDomain() }
        }

    suspend fun getCharacterById(id: Int): Character =
        withContext(ioDispatcher) {
            api.getCharacter(id).toDomain()
        }

    companion object{
        const val LIMIT = 50
    }
}
