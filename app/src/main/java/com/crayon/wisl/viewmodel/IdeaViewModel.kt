package com.crayon.wisl.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.data.response.IdeaRegisterResponse
import com.crayon.wisl.repository.IdeaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class IdeaRegisterState {
    object Idle : IdeaRegisterState()
    object Submitting : IdeaRegisterState()
    data class Success(val ideaId: Int) : IdeaRegisterState()
    data class Error(val message: String) : IdeaRegisterState()
}

@HiltViewModel
class IdeaRegisterViewModel @Inject constructor(
    private val ideaRepository: IdeaRepository
) : ViewModel() {

    private val _state = MutableStateFlow<IdeaRegisterState>(IdeaRegisterState.Idle)
    val state: StateFlow<IdeaRegisterState> = _state

    /**
     * 로컬 Uri -> 서버/스토리지 업로드 후 URL 변환하는 곳.
     * 현재는 스텁: 이미 URL이 있으면 그대로, 없으면 비워 보냄.
     * 나중에 실제 업로더(예: S3/Firebase/서버 업로드 API)로 교체.
     */
    private suspend fun resolveImageUrls(uris: List<Uri>): List<String> {
        // TODO: 업로드 로직으로 교체
        return emptyList()
    }

    fun registerIdea(
        title: String,
        content: String,
        category: String,
        selectedImageUris: List<Uri>
    ) {
        if (title.isBlank() || content.isBlank() || category.isBlank()) {
            _state.value = IdeaRegisterState.Error("필수 항목을 입력해 주세요.")
            return
        }

        viewModelScope.launch {
            _state.value = IdeaRegisterState.Submitting
            runCatching {
                val imageUrls = resolveImageUrls(selectedImageUris)
                val body = IdeaRegisterRequest(
                    title = title,
                    content = content,
                    category = category,
                    imageUrls = imageUrls
                )
                ideaRepository.createIdea(body)
            }.onSuccess { result ->
                result.onSuccess { resp: IdeaRegisterResponse ->
                    _state.value = IdeaRegisterState.Success(resp.ideaId)
                }.onFailure { e ->
                    _state.value = IdeaRegisterState.Error(e.message ?: "등록에 실패했습니다.")
                }
            }.onFailure { e ->
                _state.value = IdeaRegisterState.Error(e.message ?: "등록에 실패했습니다.")
            }
        }
    }

    fun reset() { _state.value = IdeaRegisterState.Idle }
}
