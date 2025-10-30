package com.crayon.wisl.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.repository.FundingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class FundingRegisterViewModel @Inject constructor(
    private val repo: FundingRepository
) : ViewModel() {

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
        plannerId: RequestBody,
        planningId: RequestBody,
        onDone: (Long) -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        runCatching {
            repo.registerFunding(
                title,
                content,
                category,
                thumbnail,
                targetAmount,
                fundingFile,
                fundingStartDate,
                fundingEndDate,
                paymentDate,
                deliveryDate,
                plannerId,
                planningId
            )
        }.onSuccess { onDone(it.id) }
            .onFailure { onError(it.message ?: "등록 실패") }
    }
}

