package com.time.applauncher.myguide.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.time.applauncher.myguide.data.model.UninstallStatus
import com.time.applauncher.myguide.data.model.UserRecord
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UninstallPermissionRepository @Inject constructor() {

    private val firestore = FirebaseFirestore.getInstance()

    private fun userDoc(uid: String) =
        firestore.collection("users").document(uid)

    /** Create or refresh the user record on every login. */
    suspend fun createOrUpdateUser(uid: String, email: String) {
        val existing = userDoc(uid).get().await()
        if (!existing.exists()) {
            val record = UserRecord(
                uid = uid,
                email = email,
                createdAt = System.currentTimeMillis(),
                lastSeen = System.currentTimeMillis(),
            )
            userDoc(uid).set(record).await()
        } else {
            userDoc(uid).update(
                mapOf(
                    "email" to email,
                    "lastSeen" to System.currentTimeMillis(),
                )
            ).await()
        }
    }

    /** Persist whether device admin is currently active for this user. */
    suspend fun setDeviceAdminEnabled(uid: String, enabled: Boolean) {
        userDoc(uid).update("deviceAdminEnabled", enabled).await()
    }

    /** User requests permission to uninstall. */
    suspend fun requestUninstallPermission(uid: String) {
        userDoc(uid).update(
            mapOf(
                "uninstallStatus" to UninstallStatus.PENDING,
                "uninstallRequestedAt" to System.currentTimeMillis(),
                "uninstallGrantedAt" to null,
            )
        ).await()
    }

    /** User cancels a pending request. */
    suspend fun cancelUninstallRequest(uid: String) {
        userDoc(uid).update(
            mapOf(
                "uninstallStatus" to UninstallStatus.NONE,
                "uninstallRequestedAt" to null,
            )
        ).await()
    }

    /**
     * Called after the app has successfully removed device admin following a GRANTED status.
     * Resets the status so the cycle can begin again if needed.
     */
    suspend fun acknowledgeGranted(uid: String) {
        userDoc(uid).update(
            mapOf(
                "uninstallStatus" to UninstallStatus.NONE,
                "deviceAdminEnabled" to false,
                "uninstallGrantedAt" to System.currentTimeMillis(),
            )
        ).await()
    }

    /** Real-time stream of the user's uninstall status field. */
    fun observeUninstallStatus(uid: String): Flow<String> = callbackFlow {
        val listener = userDoc(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            val status = snapshot.getString("uninstallStatus") ?: UninstallStatus.NONE
            trySend(status)
        }
        awaitClose { listener.remove() }
    }

    /** One-shot fetch of the full user record. */
    suspend fun getUser(uid: String): UserRecord? {
        val doc = userDoc(uid).get().await()
        return if (doc.exists()) doc.toObject(UserRecord::class.java) else null
    }
}
