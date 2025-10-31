package com.crayon.wisl.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.AlarmListResponse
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
    data class Success(val alarms: List<AlarmListResponse>) : GetAlarmsState()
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
                    val alarms = response.body() ?: emptyList()
                    Log.d("AlarmViewModel", "알림 ${alarms.size}개 로드 성공")

                    _getAlarmsState.value = GetAlarmsState.Success(alarms)
                } else {
                    Log.e("AlarmViewModel", "알림 조회 실패 - code: ${response.code()}")
                    _getAlarmsState.value = GetAlarmsState.Error("알림 조회에 실패했습니다.")
                }
            } catch (e: Exception) {
                Log.e("AlarmViewModel", "알림 조회 예외 발생", e)
                _getAlarmsState.value = GetAlarmsState.Error(
                    e.message ?: "네트워크 오류가 발생했습니다."
                )
            }
        }
    }

    fun markAlarmAsRead(notificationId: Int) {
        viewModelScope.launch {
            _markAsReadState.value = MarkAsReadState.Loading

            try {
                val response = alarmRepository.markAlarmAsRead(notificationId)

                if (response.isSuccessful) {
                    Log.d("AlarmViewModel", "알림 $notificationId 읽음 처리 성공")
                    _markAsReadState.value = MarkAsReadState.Success(notificationId)
                    // 읽음 처리 후 목록 새로고침
                    getAlarms()
                } else {
                    Log.e("AlarmViewModel", "읽음 처리 실패 - code: ${response.code()}")
                    _markAsReadState.value = MarkAsReadState.Error("읽음 처리에 실패했습니다.")
                }
            } catch (e: Exception) {
                Log.e("AlarmViewModel", "읽음 처리 예외 발생", e)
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
                    Log.d("AlarmViewModel", "알림 $notificationId 삭제 성공")
                    _deleteAlarmState.value = DeleteAlarmState.Success
                    // 삭제 후 목록 새로고침
                    getAlarms()
                } else {
                    Log.e("AlarmViewModel", "알림 삭제 실패 - code: ${response.code()}")
                    _deleteAlarmState.value = DeleteAlarmState.Error("알림 삭제에 실패했습니다.")
                }
            } catch (e: Exception) {
                Log.e("AlarmViewModel", "알림 삭제 예외 발생", e)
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
                    Log.d("AlarmViewModel", "전체 알림 삭제 성공")
                    _deleteAllAlarmsState.value = DeleteAllAlarmsState.Success
                    // 전체 삭제 후 목록 새로고침
                    getAlarms()
                } else {
                    Log.e("AlarmViewModel", "전체 삭제 실패 - code: ${response.code()}")
                    _deleteAllAlarmsState.value = DeleteAllAlarmsState.Error("전체 삭제에 실패했습니다.")
                }
            } catch (e: Exception) {
                Log.e("AlarmViewModel", "전체 삭제 예외 발생", e)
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