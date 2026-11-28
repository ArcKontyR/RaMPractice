package ru.arckontyr.core.data.mapper

import ru.arckontyr.core.domain.model.Location
import ru.arckontyr.core.data.remote.dto.LocationDTO

fun LocationDTO.toDomain(): Location = Location(
    name = name,
    url = url
)