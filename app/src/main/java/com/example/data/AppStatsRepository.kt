package com.example.data

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AppStatsRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun observeInstallCount(): Flow<Long?> = flow {
        val path = "app_stats/global"
        emitAll(
            db.collection("app_stats").document("global")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.getLong("installCount") ?: 0L else null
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

    suspend fun registerInstallIfNeeded(installId: String): Result<Unit> {
        val docPath = "app_stats/global"
        return try {
            require(installId.length in 8..64) { "Invalid install ID" }
            val installRef = db.collection("installs").document(installId)
            val statsRef = db.collection("app_stats").document("global")

            db.runTransaction { tx ->
                // Note: /installs/{installId} has `allow get: if false` in security rules.
                // Never call tx.get(installRef); only read statsRef (`allow get: if true`).
                val statsSnap = tx.get(statsRef)
                tx.set(
                    installRef,
                    mapOf(
                        "installId" to installId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (statsSnap.exists()) {
                    val current = statsSnap.getLong("installCount") ?: 0L
                    tx.update(
                        statsRef,
                        mapOf(
                            "installCount" to current + 1L,
                            "lastInstallId" to installId,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        statsRef,
                        mapOf(
                            "installCount" to 1L,
                            "lastInstallId" to installId,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching {
                handleFirestoreError(e, OperationType.WRITE, docPath)
            }
            Result.failure(e)
        }
    }
}
