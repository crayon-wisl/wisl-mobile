package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.AlarmItem
import com.crayon.wisl.repository.AlarmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GetAlarmsState {
    object Idle : GetAlarmsState()
    object Loading : GetAlarmsState()
    data class Success(val alarms: List<AlarmItem>) : GetAlarmsState()
    data class Error(val message: String) : GetAlarmsState()
}

sealed class MarkAsReadState {
    object Idle : MarkAsReadState()
    object Loading : MarkAsReadState()
    data class Success(val notificationId: Int) : MarkAsReadState()
    data class Error(val message: String) : MarkAsReadState()
}

sealed class DeleteAlarmState {
    object Idle : DeleteAlarmState()
    object Loading : DeleteAlarmState()
    object Success : DeleteAlarmState()
    data class Error(val message: String) : DeleteAlarmState()
}

sealed class DeleteAllAlarmsState {
    object Idle : DeleteAllAlarmsState()
    object Loading : DeleteAllAlarmsState()
    object Success : DeleteAllAlarmsState()
    data class Error(val message: String) : DeleteAllAlarmsState()
}

@HiltViewModel
class AlarmViewModel @Inject constructor(
    private val alarmRepository: AlarmRepository
) : ViewModel() {

    private val _getAlarmsState = MutableStateFlow<GetAlarmsState>(GetAlarmsState.Idle)
    val getAlarmsState: StateFlow<GetAlarmsState> = _getAlarmsState.asStateFlow()

    private val _markAsReadState = MutableStateFlow<MarkAsReadState>(MarkAsReadState.Idle)
    val markAsReadState: StateFlow<MarkAsReadState> = _markAsReadState.asStateFlow()

    private val _deleteAlarmState = MutableStateFlow<DeleteAlarmState>(DeleteAlarmState.Idle)
    val deleteAlarmState: StateFlow<DeleteAlarmState> = _deleteAlarmState.asStateFlow()

    private val _deleteAllAlarmsState = MutableStateFlow<DeleteAllAlarmsState>(DeleteAllAlarmsState.Idle)
    val deleteAllAlarmsState: StateFlow<DeleteAllAlarmsState> = _deleteAllAlarmsState.asStateFlow()

    fun getAlarms() {
        viewModelScope.launch {
            _getAlarmsState.value = GetAlarmsState.Loading

            try {
                val response = alarmRepository.getAlarms()

                if (response.isSuccessful) {
                    val alarms = response.body()?.alarms ?: emptyList()
                    _getAlarmsState.value = GetAlarmsState.Success(alarms)
                } else {
                    _getAlarmsState.value = GetAlarmsState.Error("알림 조회에 실패했습니다.")
                }
            } catch (e: Exception) {
                _getAlarmsState.value = GetAlarmsState.Error("네트워크 오류가 발생했습니다.")
            }
        }
    }

    fun markAlarmAsRead(notificationId: Int) {
        viewModelScope.launch {
            _markAsReadState.value = MarkAsReadState.Loading

            try {
                val response = alarmRepository.markAlarmAsRead(notificationId)

                if (response.isSuccessful) {
                    _markAsReadState.value = MarkAsReadState.Success(notificationId)
                } else {
                    _markAsReadState.value = MarkAsReadState.Error("읽음 처리에 실패했습니다.")
                }
            } catch (e: Exception) {
                _markAsReadState.value = MarkAsReadState.Error("네트워크 오류가 발생했습니다.")
            }
        }
    }

    fun deleteAlarm(notificationId: Int) {
        viewModelScope.launch {
            _deleteAlarmState.value = DeleteAlarmState.Loading

            try {
                val response = alarmRepository.deleteAlarm(notificationId)

                if (response.isSuccessful) {
                    _deleteAlarmState.value = DeleteAlarmState.Success
                } else {
                    _deleteAlarmState.value = DeleteAlarmState.Error("알림 삭제에 실패했습니다.")
                }
            } catch (e: Exception) {
                _deleteAlarmState.value = DeleteAlarmState.Error("네트워크 오류가 발생했습니다.")
            }
        }
    }

    fun deleteAllAlarms() {
        viewModelScope.launch {
            _deleteAllAlarmsState.value = DeleteAllAlarmsState.Loading

            try {
                val response = alarmRepository.deleteAllAlarms()

                if (response.isSuccessful) {
                    _deleteAllAlarmsState.value = DeleteAllAlarmsState.Success
                } else {
                    _deleteAllAlarmsState.value = DeleteAllAlarmsState.Error("전체 삭제에 실패했습니다.")
                }
            } catch (e: Exception) {
                _deleteAllAlarmsState.value = DeleteAllAlarmsState.Error("네트워크 오류가 발생했습니다.")
            }
        }
    }

    fun resetMarkAsReadState() {
        _markAsReadState.value = MarkAsReadState.Idle
    }

    fun resetDeleteState() {
        _deleteAlarmState.value = DeleteAlarmState.Idle
    }

    fun resetDeleteAllState() {
        _deleteAllAlarmsState.value = DeleteAllAlarmsState.Idle
    }
}