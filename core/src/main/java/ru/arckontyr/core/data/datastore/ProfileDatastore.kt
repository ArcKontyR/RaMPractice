package ru.arckontyr.core.data.datastore

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.google.protobuf.CodedInputStream
import com.google.protobuf.CodedOutputStream
import com.google.protobuf.InvalidProtocolBufferException
import kotlinx.coroutines.flow.Flow
import ru.arckontyr.core.domain.model.Profile
import java.io.InputStream
import java.io.OutputStream

private val Context.profileStore by dataStore(
    fileName = "user_profile.pb",
    serializer = ProfileSerializer
)

class ProfileDatastore(private val context: Context) {
    val profile: Flow<Profile> = context.profileStore.data

    suspend fun save(profile: Profile) {
        context.profileStore.updateData { profile }
    }
}

private object ProfileSerializer : Serializer<Profile> {
    override val defaultValue = Profile.Default

    override suspend fun readFrom(input: InputStream): Profile {
        val source = CodedInputStream.newInstance(input)
        var profile = defaultValue
        try {
            while (true) {
                when (val tag = source.readTag()) {
                    0 -> return profile
                    10 -> profile = profile.copy(name = source.readStringRequireUtf8())
                    18 -> profile = profile.copy(job = source.readStringRequireUtf8())
                    26 -> profile = profile.copy(resumeUrl = source.readStringRequireUtf8())
                    34 -> profile = profile.copy(avatarUri = source.readStringRequireUtf8())
                    42 -> profile = profile.copy(lessonTime = source.readStringRequireUtf8())
                    else -> if (!source.skipField(tag)) {
                        throw CorruptionException("Unexpected end group in profile data")
                    }
                }
            }
        } catch (error: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot decode profile data", error)
        }
    }

    override suspend fun writeTo(t: Profile, output: OutputStream) {
        val sink = CodedOutputStream.newInstance(output)
        sink.writeString(1, t.name)
        sink.writeString(2, t.job)
        sink.writeString(3, t.resumeUrl)
        sink.writeString(4, t.avatarUri)
        sink.writeString(5, t.lessonTime)
        sink.flush()
    }
}
