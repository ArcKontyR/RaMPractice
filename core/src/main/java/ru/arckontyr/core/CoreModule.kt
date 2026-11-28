package ru.arckontyr.core

import androidx.room.Room
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import ru.arckontyr.core.data.datastore.FilterDatastore
import ru.arckontyr.core.data.datastore.ProfileDatastore
import ru.arckontyr.core.data.local.FavoriteCharactersDatabase
import ru.arckontyr.core.data.repository.CharacterRepository
import ru.arckontyr.core.data.repository.FavoriteCharactersRepository
import ru.arckontyr.core.data.repository.FilterRepository
import ru.arckontyr.core.network.RaMApi

val coreModule = module {

    single { get<Retrofit>().create(RaMApi::class.java) }

    single {
        Room.databaseBuilder(
            androidContext(),
            FavoriteCharactersDatabase::class.java,
            "ram.db"
        ).build()
    }
    single { get<FavoriteCharactersDatabase>().favoriteDao() }

    single { FilterDatastore(androidContext()) }
    single { ProfileDatastore(androidContext()) }

    single { CharacterRepository(get(), get()) }
    single { FilterRepository(get()) }
    single { FavoriteCharactersRepository(get()) }

    single<CoroutineDispatcher> { Dispatchers.IO }
}
