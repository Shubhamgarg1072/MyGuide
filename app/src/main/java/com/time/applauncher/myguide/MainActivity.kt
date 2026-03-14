package com.time.applauncher.myguide

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.time.applauncher.myguide.admin.MyGuideAdminReceiver
import com.time.applauncher.myguide.data.model.UninstallStatus
import com.time.applauncher.myguide.data.repository.UninstallPermissionRepository
import com.time.applauncher.myguide.presentation.navigation.NavGraph
import com.time.applauncher.myguide.ui.theme.MyGuideTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var userRepository: UninstallPermissionRepository

    private val devicePolicyManager by lazy {
        getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
    }
    private val adminComponent by lazy {
        ComponentName(this, MyGuideAdminReceiver::class.java)
    }

    private val adminActivationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Persist the admin state in Firestore after the user responds
        syncAdminStateToFirestore()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyGuideTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
        observeUninstallPermission()
    }

    override fun onResume() {
        super.onResume()
        if (!devicePolicyManager.isAdminActive(adminComponent)) {
            requestAdminActivation()
        } else {
            syncAdminStateToFirestore()
        }
    }

    // ── Device admin helpers ──────────────────────────────────────────────────

    private fun requestAdminActivation() {
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "MyGuide requires device admin rights to protect your progress " +
                "and prevent accidental uninstallation.",
            )
        }
        adminActivationLauncher.launch(intent)
    }

    private fun syncAdminStateToFirestore() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val isActive = devicePolicyManager.isAdminActive(adminComponent)
        lifecycleScope.launch {
            runCatching { userRepository.setDeviceAdminEnabled(uid, isActive) }
        }
    }

    // ── Real-time uninstall permission listener ───────────────────────────────

    /**
     * Watches the user's Firestore document.
     * When an admin sets uninstallStatus = GRANTED the app automatically
     * removes its device-admin privilege, allowing the user to uninstall.
     */
    private fun observeUninstallPermission() {
        lifecycleScope.launch {
            FirebaseAuth.getInstance().addAuthStateListener { auth ->
                val uid = auth.currentUser?.uid ?: return@addAuthStateListener
                lifecycleScope.launch {
                    userRepository.observeUninstallStatus(uid).collect { status ->
                        if (status == UninstallStatus.GRANTED) {
                            removeDeviceAdmin(uid)
                        }
                    }
                }
            }
        }
    }

    private fun removeDeviceAdmin(uid: String) {
        if (devicePolicyManager.isAdminActive(adminComponent)) {
            devicePolicyManager.removeActiveAdmin(adminComponent)
        }
        lifecycleScope.launch {
            runCatching { userRepository.acknowledgeGranted(uid) }
        }
    }
}
