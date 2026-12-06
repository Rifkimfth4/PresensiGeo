package com.rifki.presensigeo.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rifki.presensigeo.data.local.AttendanceEntity
import com.rifki.presensigeo.data.repository.AttendanceRepository
import com.rifki.presensigeo.util.GeoStatus
import com.rifki.presensigeo.util.LocationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AttendanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AttendanceRepository(application)
    private val locationHelper = LocationHelper(application)

    val attendances: StateFlow<List<AttendanceEntity>> = repository.allAttendances
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _employeeName = MutableStateFlow("Ahmad Rifki Maftuh")
    val employeeName: StateFlow<String> = _employeeName.asStateFlow()

    private val _geoStatus = MutableStateFlow<GeoStatus?>(null)
    val geoStatus: StateFlow<GeoStatus?> = _geoStatus.asStateFlow()

    private val _isLoadingLocation = MutableStateFlow(false)
    val isLoadingLocation: StateFlow<Boolean> = _isLoadingLocation.asStateFlow()

    private val _locationError = MutableStateFlow<String?>(null)
    val locationError: StateFlow<String?> = _locationError.asStateFlow()

    private val _selectedAttendanceType = MutableStateFlow("CHECK_IN")
    val selectedAttendanceType: StateFlow<String> = _selectedAttendanceType.asStateFlow()

    fun updateEmployeeName(name: String) {
        _employeeName.value = name
    }

    fun selectAttendanceType(type: String) {
        _selectedAttendanceType.value = type
    }

    fun refreshLocation() {
        viewModelScope.launch {
            _isLoadingLocation.value = true
            _locationError.value = null
            try {
                val status = locationHelper.getCurrentGeoStatus()
                if (status != null) {
                    _geoStatus.value = status
                } else {
                    _locationError.value = "Gagal mendapatkan koordinat GPS. Pastikan GPS aktif."
                }
            } catch (e: Exception) {
                _locationError.value = "Error lokasi: ${e.localizedMessage ?: "Tidak diketahui"}"
            } finally {
                _isLoadingLocation.value = false
            }
        }
    }

    fun submitAttendance(photoBase64: String, onSuccess: () -> Unit) {
        val currentGeo = _geoStatus.value ?: return
        val name = _employeeName.value.trim()
        if (name.isEmpty()) return

        viewModelScope.launch {
            val entity = AttendanceEntity(
                employeeName = name,
                attendanceType = _selectedAttendanceType.value,
                latitude = currentGeo.latitude,
                longitude = currentGeo.longitude,
                distanceMeters = currentGeo.distanceMeters,
                photoBase64 = photoBase64
            )
            repository.submitAttendance(entity)
            onSuccess()
        }
    }

    fun triggerManualSync() {
        repository.triggerBackgroundSync()
    }
}