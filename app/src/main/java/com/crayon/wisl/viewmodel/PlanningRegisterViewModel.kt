package com.crayon.wisl.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crayon.wisl.data.response.Category
import com.crayon.wisl.repository.PlanningRepository
import com.crayon.wisl.util.asPdfPart
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlanningRegisterViewModel @Inject constructor(
    private val repo: PlanningRepository
) : ViewModel() {
    fun register(
        ctx: Context,
        title: String,
        content: String,
        category: Category,
        pdfUri: Uri,
        onDone: (Long) -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {
        runCatching {
            val pdfPart = pdfUri.asPdfPart(ctx, formKey = "pdf", fileName = "planning.pdf")
            repo.registerPlanning(title, content, category, pdfPart)
        }.onSuccess { onDone(it.id) }
            .onFailure { onError(it.message ?: "등록 실패") }
    }
}

