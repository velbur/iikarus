package com.locallifeadvisor.app.presentation.permissions

import androidx.lifecycle.ViewModel
import com.locallifeadvisor.app.domain.model.PermissionState
import com.locallifeadvisor.app.domain.repository.PermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val permissionRepository: PermissionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(permissionRepository.refreshPermissionState())
    val permissionState: StateFlow<PermissionState> = _state.asStateFlow()

    fun refresh() {
        _state.value = permissionRepository.refreshPermissionState()
    }
}
