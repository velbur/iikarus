package com.locallifeadvisor.app.domain.repository

import com.locallifeadvisor.app.domain.model.PermissionState
import kotlinx.coroutines.flow.Flow

interface PermissionRepository {
    fun observePermissionState(): Flow<PermissionState>

    fun refreshPermissionState(): PermissionState
}
