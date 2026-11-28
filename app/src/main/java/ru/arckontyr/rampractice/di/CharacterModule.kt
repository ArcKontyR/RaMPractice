package ru.arckontyr.rampractice.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.viewModel
import org.koin.core.qualifier.named
import org.koin.dsl.module
import ru.arckontyr.rampractice.domain.usecases.ToggleFavoriteUseCase
import ru.arckontyr.rampractice.domain.usecases.GetCharactersByIDUseCase
import ru.arckontyr.rampractice.domain.usecases.GetCharactersUseCase
import ru.arckontyr.rampractice.domain.usecases.GetFavoriteCharactersUseCase
import ru.arckontyr.rampractice.domain.usecases.GetFiltersUseCase
import ru.arckontyr.rampractice.domain.usecases.RemoveFavoriteUseCase
import ru.arckontyr.rampractice.domain.usecases.SaveFiltersUseCase
import ru.arckontyr.rampractice.ui.character.CharacterViewModel
import ru.arckontyr.rampractice.ui.favorite.FavoriteListViewModel
import ru.arckontyr.rampractice.ui.filters.FilterBadgeCache
import ru.arckontyr.rampractice.ui.filters.FilterViewModel
import ru.arckontyr.rampractice.ui.list.CharacterListViewModel

val characterModule = module {

    single(named("appScope")) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }

    viewModel { CharacterViewModel(get(), get()) }
    viewModel { CharacterListViewModel(get(), get(),get(), get(),get()) }
    viewModel { FilterViewModel(get(), get()) }
    viewModel { FavoriteListViewModel(get(), get()) }

    single { FilterBadgeCache(get(), get(named("appScope"))) }

    single { GetCharactersByIDUseCase(get()) }
    single { GetCharactersUseCase(get()) }
    single { GetFavoriteCharactersUseCase(get()) }
    single { GetFiltersUseCase(get()) }
    single { SaveFiltersUseCase(get()) }
    single { ToggleFavoriteUseCase(get()) }
    single { RemoveFavoriteUseCase(get()) }
}