package com.example.data.model

import androidx.annotation.Keep
import com.example.data.SeedChannels
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MediaKind(val apiValue: String) {
    LIVE("live"),
    MOVIE("movie"),
    SERIES("series")
}

sealed interface Source {
    val id: String
    val name: String
    val isBuiltIn: Boolean get() = id.startsWith("builtin-")

    data class M3u(
        override val id: String,
        override val name: String,
        val url: String,
        private val staticExtra: List<Channel> = emptyList(),
        private val extraProvider: (() -> List<Channel>)? = null,
        val extraUrls: List<String> = emptyList(),
        val extraPlaylistCategories: Map<String, String> = emptyMap(),
        val verifyExtraStreams: Boolean = false,
        val defaultCategory: String? = null,
        val organizeCategories: Boolean = false
    ) : Source {
        val extra: List<Channel>
            get() = extraProvider?.invoke() ?: staticExtra
    }

    data class Xtream(
        override val id: String,
        override val name: String,
        val server: String,
        val username: String,
        val password: String
    ) : Source
}

object BuiltInSources {
    const val KURDISTAN_IPTV_M3U_URL =
        "https://raw.githubusercontent.com/kurdishiptvchannels/KURDISTANIPTV/refs/heads/main/KURDISTAN%20IPTV.m3u"
    const val KARDO_KURDISH_M3U_URL =
        "https://kardovip.short.gy/KurdishServer.m3u"

    val list: List<Source> = listOf(
        Source.Xtream(
            id = "builtin-sanaz",
            name = "SANAZ",
            server = "http://188.72.5.30:8080",
            username = "ALSARD",
            password = "555666"
        ),
        Source.M3u(
            id = "builtin-kurdish",
            name = "Kurdish TV",
            url = "https://iptv-org.github.io/iptv/languages/kur.m3u",
            extraProvider = { SeedChannels.defaultChannels },
            extraUrls = listOf(KURDISTAN_IPTV_M3U_URL, KARDO_KURDISH_M3U_URL),
            verifyExtraStreams = true,
            defaultCategory = "Kürtçe TV",
            organizeCategories = true
        )
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    val userId: String = "",
    val displayName: String = "",
    val preferredLang: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedSourceDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "m3u",
    val name: String = "",
    val url: String? = null,
    val server: String? = null,
    val username: String? = null,
    val password: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomainOrNull(): Source? {
        if (id.isBlank() || name.isBlank()) return null
        return when (type.lowercase()) {
            "xtream" -> {
                val srv = server?.trim().orEmpty()
                val usr = username?.trim().orEmpty()
                val pwd = password.orEmpty()
                if (srv.isBlank() || usr.isBlank()) null
                else Source.Xtream(id = id, name = name, server = srv, username = usr, password = pwd)
            }
            "m3u" -> {
                val link = url?.trim().orEmpty()
                if (link.isBlank()) null
                else Source.M3u(id = id, name = name, url = link)
            }
            else -> null
        }
    }

    companion object {
        fun toCreateMap(userId: String, source: Source): Map<String, Any> {
            val base = mutableMapOf<String, Any?>(
                "userId" to userId,
                "name" to source.name.trim().take(120),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            when (source) {
                is Source.M3u -> {
                    base["type"] = "m3u"
                    base["url"] = source.url.trim().take(2048)
                }
                is Source.Xtream -> {
                    base["type"] = "xtream"
                    base["server"] = source.server.trim().trimEnd('/').take(512)
                    base["username"] = source.username.trim().take(128)
                    base["password"] = source.password.take(128)
                }
            }
            @Suppress("UNCHECKED_CAST")
            return base.filterValues { it != null } as Map<String, Any>
        }
    }
}
