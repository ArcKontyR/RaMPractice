package ru.arckontyr.profile.repository

import kotlinx.coroutines.flow.Flow
import ru.arckontyr.core.data.datastore.ProfileDatastore
import ru.arckontyr.profile.common.ResumeDownloader
import ru.arckontyr.core.domain.model.Profile

class ProfileRepository(
    private val dataStore: ProfileDatastore,
    private val resumeDownloader: ResumeDownloader,
)  {

    val profile: Flow<Profile> = dataStore.profile

    suspend fun save(profile: Profile) = dataStore.save(profile)

    suspend fun downloadResume(url: String) = resumeDownloader.downloadOrOpen(url)
}