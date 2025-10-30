package com.crayon.wisl.util

// utils/MultipartExt.kt
import android.content.Context
import android.net.Uri
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

private val mediaPdf = "application/pdf".toMediaType()
private val mediaText = "text/plain".toMediaType()

fun String.asPart(): RequestBody = this.toRequestBody(mediaText)

/** SAF Uri -> 캐시 파일로 복사 후 Multipart */
fun Uri.asPdfPart(ctx: Context, formKey: String = "pdf", fileName: String = "proposal.pdf"): MultipartBody.Part {
    val input = ctx.contentResolver.openInputStream(this)!!
    val cache = File(ctx.cacheDir, fileName)
    FileOutputStream(cache).use { out -> input.copyTo(out) }
    val body = cache.asRequestBody(mediaPdf)
    return MultipartBody.Part.createFormData(formKey, fileName, body)
}

fun Uri.asImagePart(ctx: Context, formKey: String = "thumbnail", fileName: String = "image.jpg"): MultipartBody.Part {
    val input = ctx.contentResolver.openInputStream(this)!!
    val cache = File(ctx.cacheDir, fileName)
    FileOutputStream(cache).use { out -> input.copyTo(out) }
    val mime: MediaType = (ctx.contentResolver.getType(this) ?: "image/jpeg").toMediaType()
    val body = cache.asRequestBody(mime)
    return MultipartBody.Part.createFormData(formKey, fileName, body)
}
