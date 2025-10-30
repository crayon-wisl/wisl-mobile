// IdeaRegisterViewModel.kt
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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

sealed class IdeaRegisterState {
    object Idle : IdeaRegisterState()
    object Submitting : IdeaRegisterState()
    data class Success(val ideaId: Int) : IdeaRegisterState()
    data class Error(val message: String) : IdeaRegisterState()
}

@HiltViewModel
class IdeaRegisterViewModel @Inject constructor(
    private val ideaRepository: IdeaRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow<IdeaRegisterState>(IdeaRegisterState.Idle)
    val state: StateFlow<IdeaRegisterState> = _state

    private val _isUpdateSuccess = MutableStateFlow(false)
    val isUpdateSuccess: StateFlow<Boolean> = _isUpdateSuccess.asStateFlow()

    private val _updateError = MutableStateFlow<String?>(null)
    val updateError: StateFlow<String?> = _updateError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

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
            Log.e("IdeaRegisterVM", "Uri to File 변환 실패: ${e.message}")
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
                // ✅ JSON 데이터 객체
                val request = IdeaRegisterRequest(
                    title = title,
                    content = content,
                    category = category
                )

                // ✅ 이미지 파트 생성
                val imageParts = createImageParts(selectedImageUris)
                Log.d("IdeaRegisterVM", "📤 아이디어 등록 시작 (이미지 ${imageParts.size}개)")

                // ✅ request + images 전송
                ideaRepository.createIdea(request, imageParts)
            }.onSuccess { result ->
                result.onSuccess { resp ->
                    Log.d("IdeaRegisterVM", "✅ 등록 성공 (ideaId=${resp.ideaId})")
                    _state.value = IdeaRegisterState.Success(resp.ideaId)
                }.onFailure { e ->
                    Log.e("IdeaRegisterVM", "❌ 등록 실패: ${e.message}")
                    _state.value = IdeaRegisterState.Error(e.message ?: "등록에 실패했습니다.")
                }
            }.onFailure { e ->
                Log.e("IdeaRegisterVM", "❌ 등록 예외: ${e.message}")
                _state.value = IdeaRegisterState.Error(e.message ?: "등록에 실패했습니다.")
            }
        }
    }

    fun resetUpdateState() {
        _isUpdateSuccess.value = false
    }

    fun clearUpdateError() {
        _updateError.value = null
    }

    fun reset() {
        _state.value = IdeaRegisterState.Idle
    }
}