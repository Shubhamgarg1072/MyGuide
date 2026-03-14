package com.time.applauncher.myguide.data.model

/** Mirrors the Firestore document at  users/{uid} */
data class UserRecord(
    val uid: String = "",
    val email: String = "",
    val deviceAdminEnabled: Boolean = false,
    /** NONE | PENDING | GRANTED | DENIED */
    val uninstallStatus: String = UninstallStatus.NONE,
    val uninstallRequestedAt: Long? = null,
    val uninstallGrantedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastSeen: Long = System.currentTimeMillis(),
)

object UninstallStatus {
    const val NONE = "NONE"
    const val PENDING = "PENDING"
    const val GRANTED = "GRANTED"
    const val DENIED = "DENIED"
}
