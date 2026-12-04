package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.BuildConfig
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class AppReleaseDoc(
    val latestVersionCode: Int = 0,
    val latestVersionName: String = "",
    val downloadUrl: String = "",
    val releaseNotes: String = "",
    val forceUpdate: Boolean = false,
    val updatedByUid: String = "",
    val updatedAt: Timestamp? = null
) {
    fun toDomainOrNull(): AppRelease? {
        if (latestVersionCode < 1 || latestVersionName.isBlank()) return null
        val safeUrl = downloadUrl.trim().takeIf {
            it.startsWith("http://", ignoreCase = true) ||
                it.startsWith("https://", ignoreCase = true)
        } ?: AppReleaseRepository.DEFAULT_UPDATE_URL
        return AppRelease(
            latestVersionCode = latestVersionCode,
            latestVersionName = latestVersionName.trim(),
            downloadUrl = safeUrl,
            releaseNotes = releaseNotes.trim(),
            forceUpdate = forceUpdate,
            updatedByUid = updatedByUid,
            updatedAtMillis = updatedAt?.toDate()?.time ?: 0L
        )
    }
}

data class AppRelease(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val downloadUrl: String,
    val releaseNotes: String,
    val forceUpdate: Boolean,
    val updatedByUid: String,
    val updatedAtMillis: Long
) {
    fun isNewerThan(currentVersionCode: Int = BuildConfig.VERSION_CODE): Boolean =
        latestVersionCode > currentVersionCode
}

sealed class ReleaseLookupResult {
    data class Loaded(val release: AppRelease?) : ReleaseLookupResult()
    data object Error : ReleaseLookupResult()
}

class AppReleaseRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val COLLECTION_RELEASES = "app_releases"
        const val DOC_LATEST = "latest"
        const val ADMIN_EMAIL = "akm4312064@gmail.com"
        const val DEFAULT_UPDATE_URL = "https://t.me/slvytv"

        fun isAdminUser(user: FirebaseUser?): Boolean {
            if (user == null) return false
            val email = user.email?.trim() ?: return false
            return email.equals(ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
        }

        fun suggestedBroadcastVersionCode(
            currentVersionCode: Int = BuildConfig.VERSION_CODE,
            remoteVersionCode: Int? = null
        ): Int = maxOf(currentVersionCode, remoteVersionCode ?: 0) + 1

        fun shouldAutoSyncAdminBuild(
            currentVersionCode: Int,
            lookup: ReleaseLookupResult
        ): Boolean = when (lookup) {
            is ReleaseLookupResult.Error -> false
            is ReleaseLookupResult.Loaded ->
                currentVersionCode > (lookup.release?.latestVersionCode ?: 0)
        }

        fun buildPublishPayload(
            versionCode: Int,
            versionName: String,
            downloadUrl: String,
            releaseNotes: String,
            forceUpdate: Boolean,
            uid: String
        ): Map<String, Any> {
            val safeVersionCode = versionCode.coerceIn(1, 1_000_000)
            val safeVersionName = versionName.trim().take(32).ifEmpty { "1.0" }
            val trimmedUrl = downloadUrl.trim()
            val safeUrl = if (
                trimmedUrl.length in 8..2048 &&
                (trimmedUrl.startsWith("https://", ignoreCase = true) ||
                    trimmedUrl.startsWith("http://", ignoreCase = true))
            ) {
                trimmedUrl
            } else {
                DEFAULT_UPDATE_URL
            }
            val safeNotes = releaseNotes.trim().take(1_000)
            return mapOf(
                "latestVersionCode" to safeVersionCode,
                "latestVersionName" to safeVersionName,
                "downloadUrl" to safeUrl,
                "releaseNotes" to safeNotes,
                "forceUpdate" to forceUpdate,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        }
    }

    fun observeLatestRelease(): Flow<AppRelease?> = flow {
        val path = "$COLLECTION_RELEASES/$DOC_LATEST"
        emitAll(
            db.collection(COLLECTION_RELEASES).document(DOC_LATEST)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        AppReleaseDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDomainOrNull()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null) {
                        runCatching {
                            handleFirestoreError(exceptionToLog, OperationType.GET, path)
                        }
                    }
                    emit(null)
                }
        )
    }

    suspend fun fetchLatestReleaseResult(): ReleaseLookupResult {
        val path = "$COLLECTION_RELEASES/$DOC_LATEST"
        return try {
            val docRef = db.collection(COLLECTION_RELEASES).document(DOC_LATEST)
            val snapshot = try {
                docRef.get(Source.SERVER).await()
            } catch (_: Exception) {
                docRef.get().await()
            }
            val release = if (!snapshot.exists()) {
                null
            } else {
                snapshot.toObject(
                    AppReleaseDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.toDomainOrNull()
            }
            ReleaseLookupResult.Loaded(release)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching {
                handleFirestoreError(e, OperationType.GET, path)
            }
            ReleaseLookupResult.Error
        }
    }

    suspend fun fetchLatestRelease(): AppRelease? =
        (fetchLatestReleaseResult() as? ReleaseLookupResult.Loaded)?.release

    suspend fun syncAdminBuildIfNewer(
        currentVersionCode: Int = BuildConfig.VERSION_CODE,
        currentVersionName: String = BuildConfig.VERSION_NAME
    ): Boolean {
        val user = auth.currentUser
        if (!isAdminUser(user)) return false
        val lookup = fetchLatestReleaseResult()
        if (!shouldAutoSyncAdminBuild(currentVersionCode, lookup)) return false
        val existing = (lookup as ReleaseLookupResult.Loaded).release
        val targetUrl = existing?.downloadUrl?.takeIf { it.isNotBlank() } ?: DEFAULT_UPDATE_URL
        return publishRelease(
            versionCode = currentVersionCode,
            versionName = currentVersionName,
            downloadUrl = targetUrl,
            releaseNotes = "",
            forceUpdate = false
        ).isSuccess
    }

    suspend fun publishRelease(
        versionCode: Int,
        versionName: String,
        downloadUrl: String,
        releaseNotes: String,
        forceUpdate: Boolean
    ): Result<Unit> {
        val path = "$COLLECTION_RELEASES/$DOC_LATEST"
        return try {
            val user = auth.currentUser
            check(isAdminUser(user)) { "Admin verification required to broadcast updates." }
            val uid = user!!.uid
            val trimmedUrl = downloadUrl.trim()
            require(
                trimmedUrl.length in 8..2048 &&
                    (trimmedUrl.startsWith("https://", ignoreCase = true) ||
                        trimmedUrl.startsWith("http://", ignoreCase = true))
            ) {
                "Download URL must start with http:// or https://"
            }
            require(versionCode in 1..1_000_000) { "Version code must be between 1 and 1000000" }
            require(versionName.trim().length in 1..32) { "Version name is required" }

            val payload = buildPublishPayload(
                versionCode = versionCode,
                versionName = versionName,
                downloadUrl = trimmedUrl,
                releaseNotes = releaseNotes,
                forceUpdate = forceUpdate,
                uid = uid
            )
            db.collection(COLLECTION_RELEASES)
                .document(DOC_LATEST)
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching {
                handleFirestoreError(e, OperationType.WRITE, path)
            }
            Result.failure(e)
        }
    }
}
