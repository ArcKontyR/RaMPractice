package ru.arckontyr.core.domain.model

data class Profile(
    val name: String = "",
    val job: String = "",
    val resumeUrl: String = "",
    val avatarUri: String = "",
    val lessonTime: String = ""
) {
    companion object {
        val Default = Profile()
    }
}