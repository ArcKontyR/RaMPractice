package ru.arckontyr.profile

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import ru.arckontyr.profile.common.LessonReminderScheduler
import ru.arckontyr.profile.common.ResumeDownloader
import ru.arckontyr.profile.domain.usecases.DownloadResumeUseCase
import ru.arckontyr.profile.domain.usecases.GetProfileUseCase
import ru.arckontyr.profile.domain.usecases.SaveProfileUseCase
import ru.arckontyr.profile.ui.ProfileViewModel
import ru.arckontyr.profile.ui.EditProfileViewModel
import ru.arckontyr.profile.repository.ProfileRepository

val profileModule = module {

    viewModel { ProfileViewModel(get(), get()) }
    viewModel { EditProfileViewModel(get(), get(), get()) }

    single { ResumeDownloader(androidContext()) }
    single { LessonReminderScheduler(androidContext()) }

    single { ProfileRepository(get(), get()) }

    single { GetProfileUseCase(get()) }
    single { SaveProfileUseCase(get()) }
    single { DownloadResumeUseCase(get()) }
}