package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StampStyle(val label: String) {
    STAR("별빛"),
    FLOWER("들꽃"),
    MOON("초승달"),
    HEART("마음"),
    ;

    companion object {
        fun fromRaw(raw: String): StampStyle =
            entries.firstOrNull { it.name == raw } ?: STAR
    }
}

enum class PaperTone(val label: String) {
    CREAM("크림 종이"),
    LAVENDER("라벤더 종이"),
    MOONLIGHT("달빛 종이"),
    ;

    companion object {
        fun fromRaw(raw: String): PaperTone =
            entries.firstOrNull { it.name == raw } ?: CREAM
    }
}

enum class DoodleStyle(val label: String) {
    CAT("고양이"),
    STAR("작은 별"),
    FLOWER("꽃송이"),
    NONE("없음"),
    ;

    companion object {
        fun fromRaw(raw: String): DoodleStyle =
            entries.firstOrNull { it.name == raw } ?: CAT
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val activeForestId: String? = null,
    val soundEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Forest(
    @DocumentId val id: String = "",
    val inviteCode: String = "",
    val title: String = "희망의 숲",
    val ownerUid: String = "",
    val ownerName: String = "",
    val friendUid: String? = null,
    val friendName: String? = null,
    val memberUids: List<String> = emptyList(),
    val welcomeNote: String? = null,
    val discoveredSecrets: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun friendDisplayNameFor(currentUid: String): String {
        return if (currentUid == ownerUid) {
            friendName?.takeIf { it.isNotBlank() } ?: "소중한 친구"
        } else {
            ownerName.takeIf { it.isNotBlank() } ?: "소중한 친구"
        }
    }

    fun myDisplayNameFor(currentUid: String): String {
        return if (currentUid == ownerUid) {
            ownerName.takeIf { it.isNotBlank() } ?: "나"
        } else {
            friendName?.takeIf { it.isNotBlank() } ?: "나"
        }
    }

    fun hasPartner(): Boolean = memberUids.size >= 2
}

@Keep
@IgnoreExtraProperties
data class Letter(
    @DocumentId val id: String = "",
    val forestId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val recipientName: String = "",
    val body: String = "",
    val stampStyle: String = StampStyle.STAR.name,
    val paperTone: String = PaperTone.CREAM.name,
    val doodleStyle: String = DoodleStyle.CAT.name,
    val memberUids: List<String> = emptyList(),
    val readByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStamp: StampStyle get() = StampStyle.fromRaw(stampStyle)
    val parsedPaper: PaperTone get() = PaperTone.fromRaw(paperTone)
    val parsedDoodle: DoodleStyle get() = DoodleStyle.fromRaw(doodleStyle)

    fun isUnreadFor(uid: String): Boolean =
        senderUid != uid && !readByUids.contains(uid)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ForestScreen {
    TITLE,
    EXPLORE,
    POST_OFFICE,
    LETTER_REVEAL,
    CLOSING,
}
