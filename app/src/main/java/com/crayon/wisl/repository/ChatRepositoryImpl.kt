package com.crayon.wisl.repository

import android.util.Log
import com.crayon.wisl.api.ChatApi
import com.crayon.wisl.data.response.ChatMessageResponse
import com.crayon.wisl.data.response.ChatRoom
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val chatApi: ChatApi
) : ChatRepository {

    companion object {
        private const val TAG = "ChatRepository"
    }

    override suspend fun getChatRooms(): Result<List<ChatRoom>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "채팅방 목록 조회 시작")
            val response = chatApi.getChatRooms()
            Log.d(TAG, "채팅방 목록 조회 성공: ${response.size}개")
            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "채팅방 목록 조회 실패: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun exitChatRoom(roomId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "채팅방 나가기 시작: roomId=$roomId")
            chatApi.exitChatRoom(roomId)
            Log.d(TAG, "채팅방 나가기 성공: roomId=$roomId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "채팅방 나가기 실패: roomId=$roomId, ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * 채팅방 메시지 조회 (페이징)
     */
    override suspend fun getRoomMessages(roomId: Int, size: Int): Result<ChatMessageResponse> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "채팅 메시지 조회 시작: roomId=$roomId, size=$size")
            val response = chatApi.getRoomMessages(roomId, size)
            Log.d(TAG, "채팅 메시지 조회 성공: ${response.numberOfElements}개, hasNext=${response.hasNext}")
            Result.success(response)
        } catch (e: Exception) {
            Log.e(TAG, "채팅 메시지 조회 실패: roomId=$roomId, ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun markRoomAsRead(roomId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "채팅 읽음 처리 시작: roomId=$roomId")
            chatApi.markRoomAsRead(roomId)
            Log.d(TAG, "채팅 읽음 처리 성공: roomId=$roomId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "채팅 읽음 처리 실패: roomId=$roomId, ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun completeContract(roomId: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "계약 완료 요청: roomId=$roomId")
                chatApi.completeContract(roomId)
                Log.d(TAG, "계약 완료 성공: roomId=$roomId")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e(TAG, "계약 완료 실패: roomId=$roomId, ${e.message}")
                Result.failure(e)
            }
        }
}