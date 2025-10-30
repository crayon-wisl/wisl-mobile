package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.FundingPlanningResponse
import com.crayon.wisl.data.response.FundingPlanningStatus
import com.crayon.wisl.repository.FundingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

@HiltViewModel
class FundingRegisterViewModel @Inject constructor(
    private val repo: FundingRepository
) : ViewModel() {

    private val _contracted = MutableStateFlow<List<FundingPlanningResponse>>(emptyList())
    val contracted: StateFlow<List<FundingPlanningResponse>> = _contracted

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    /** 사용자가 바텀시트에서 고른 planningId (필수) */
    private val _selectedPlanning = MutableStateFlow<FundingPlanningResponse?>(null)
    val selectedPlanning: StateFlow<FundingPlanningResponse?> = _selectedPlanning

    fun loadContractedPlannings() = viewModelScope.launch {
        if (_contracted.value.isNotEmpty() || _loading.value) return@launch
        _loading.value = true
        runCatching { repo.getContractedPlannings() }
            .onSuccess { list ->
                val onlyAvailable = list.filter { it.status == FundingPlanningStatus.AVAILABLE }
                _contracted.value = onlyAvailable

                // 만약 이미 선택돼 있던 항목이 AVAILABLE이 아니면 선택 해제
                val sel = _selectedPlanning.value
                if (sel != null && sel.status != FundingPlanningStatus.AVAILABLE) {
                    _selectedPlanning.value = null
                }
            }
            .onFailure {
                _contracted.value = emptyList()
            }
        _loading.value = false
    }

    fun selectPlanning(item: FundingPlanningResponse) {
        _selectedPlanning.value = item
    }

    fun register(
        title: RequestBody,
        content: RequestBody,
        category: RequestBody,
        thumbnail: MultipartBody.Part,
        targetAmount: RequestBody,
        fundingFile: MultipartBody.Part,
        fundingStartDate: RequestBody,
        fundingEndDate: RequestBody,
        paymentDate: RequestBody,
        deliveryDate: RequestBody,
        onDone: (Long) -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        val sel = _selectedPlanning.value
        if (sel == null) {
            onError("계약된 기획안을 선택해주세요.")
            return@launch
        }

        val plannerIdRb = sel.plannerId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val planningIdRb = sel.planningId.toString().toRequestBody("text/plain".toMediaTypeOrNull())

        runCatching {
            repo.registerFunding(
                title, content, category, thumbnail, targetAmount, fundingFile,
                fundingStartDate, fundingEndDate, paymentDate, deliveryDate,
                plannerIdRb, planningIdRb
            )
        }.onSuccess { onDone(it.id) }
            .onFailure { onError(it.message ?: "등록 실패") }
    }

}

