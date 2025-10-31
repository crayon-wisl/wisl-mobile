package com.crayon.wisl.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.request.IdeaRegisterRequest
import com.crayon.wisl.repository.IdeaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

sealed class IdeaEditState {
    object Idle : IdeaEditState()
    object Loading : IdeaEditState()
    object Success : IdeaEditState()
    data class Error(val message: String) : IdeaEditState()
}

@HiltViewModel
class IdeaEditViewModel @Inject constructor(
    private val ideaRepository: IdeaRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow<IdeaEditState>(IdeaEditState.Idle)
    val state: StateFlow<IdeaEditState> = _state

    private val _hasComments = MutableStateFlow(false)
    val hasComments: StateFlow<Boolean> = _hasComments

    private fun uriToFile(uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val fileName = "temp_image_${System.currentTimeMillis()}.jpg"
            val file = File(context.cacheDir, fileName)

            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }

            file
        } catch (e: Exception) {
            Log.e("IdeaEditVM", "Uri to File 변환 실패: ${e.message}")
            null
        }
    }

    private fun createImageParts(imageUris: List<Uri>): List<MultipartBody.Part> {
        return imageUris.mapNotNull { uri ->
            val file = uriToFile(uri) ?: return@mapNotNull null

            val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("images", file.name, requestBody)
        }
    }

    /**
     * 댓글 유무 확인
     */
    fun checkComments(ideaId: Int) {
        viewModelScope.launch {
            ideaRepository.getIdeaComments(ideaId)
                .onSuccess { response ->
                    _hasComments.value = response.isNotEmpty()
                }
                .onFailure { e ->
                    Log.e("IdeaEditViewModel", "댓글 확인 실패", e)
                    _hasComments.value = false
                }
        }
    }

    /**
     * 아이디어 수정 (이미지 포함)
     */
    fun updateIdea(
        ideaId: Int,
        title: String,
        content: String,
        category: String,
        newImages: List<Uri>,
        existingImageUrls: List<String>
    ) {
        viewModelScope.launch {
            try {
                _state.value = IdeaEditState.Loading

                // ✅ JSON 데이터 객체
                val request = IdeaRegisterRequest(
                    title = title,
                    content = content,
                    category = category
                )

                // ✅ 새 이미지 파트 생성
                val imageParts = createImageParts(newImages)
                Log.d("IdeaEditVM", "📤 아이디어 수정 시작 (새 이미지 ${imageParts.size}개)")

                // ✅ request + images 전송
                val result = ideaRepository.updateIdea(ideaId, request, imageParts)

                result.onSuccess {
                    Log.d("IdeaEditVM", "✅ 수정 성공")
                    _state.value = IdeaEditState.Success
                }.onFailure { e ->
                    Log.e("IdeaEditVM", "❌ 수정 실패: ${e.message}")
                    _state.value = IdeaEditState.Error(e.message ?: "수정에 실패했습니다.")
                }

            } catch (e: Exception) {
                Log.e("IdeaEditViewModel", "아이디어 수정 예외", e)
                _state.value = IdeaEditState.Error(e.message ?: "알 수 없는 오류가 발생했습니다.")
            }
        }
    }

    fun reset() {
        _state.value = IdeaEditState.Idle
        _hasComments.value = false
    }
}