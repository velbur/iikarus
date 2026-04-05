package com.locallifeadvisor.app.data.repository

import android.app.AppOpsManager
import android.content.Context
import android.os.Build
import android.provider.Settings
import com.locallifeadvisor.app.domain.model.PermissionState
import com.locallifeadvisor.app.domain.repository.PermissionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : PermissionRepository {

    override fun observePermissionState(): Flow<PermissionState> = flow {
        emit(refreshPermissionState())
    }

    override fun refreshPermissionState(): PermissionState =
        PermissionState(
            usageAccessGranted = hasUsageAccess(),
            notificationListenerEnabled = isNotificationListenerEnabled(),
            batteryAvailable = true,
        )

    private fun hasUsageAccess(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun isNotificationListenerEnabled(): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?: return false
        return flat.split(":").any { it.contains(context.packageName, ignoreCase = true) }
    }
}
