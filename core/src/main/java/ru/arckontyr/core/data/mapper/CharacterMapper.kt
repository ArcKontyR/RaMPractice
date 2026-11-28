package ru.arckontyr.core.data.mapper

import ru.arckontyr.core.domain.model.Character
import ru.arckontyr.core.domain.model.enums.Gender
import ru.arckontyr.core.domain.model.enums.Status
import ru.arckontyr.core.data.local.entities.FavoriteCharacter
import ru.arckontyr.core.data.remote.dto.CharacterDTO
import ru.arckontyr.core.domain.model.Location

fun CharacterDTO.toDomain(): Character = Character(
    id = id,
    name = name,
    status = Status(status),
    species = species,
    type = type,
    gender = Gender(gender),
    origin = origin.toDomain(),
    location = location.toDomain(),
    imageUrl = imageUrl,
    episode = episode,
    url = url,
    created = created
)

fun Character.toEntity(): FavoriteCharacter = FavoriteCharacter(
    id = id,
    name = name,
    status = status.state,
    species = species,
    type = type,
    gender = gender.state,
    originName = origin.name,
    originUrl = origin.url,
    locationName = location.name,
    locationUrl = location.url,
    imageUrl = imageUrl,
    episode = episode.joinToString("|"),
    url = url,
    created = created
)

fun FavoriteCharacter.toDomain(): Character = Character(
    id = id,
    name = name,
    status = Status(status),
    species = species,
    type = type,
    gender = Gender(gender),
    origin = Location(originName, originUrl),
    location = Location(locationName, locationUrl),
    imageUrl = imageUrl,
    episode = if (episode.isBlank()) emptyList() else episode.split("|"),
    url = url,
    created = created
)
