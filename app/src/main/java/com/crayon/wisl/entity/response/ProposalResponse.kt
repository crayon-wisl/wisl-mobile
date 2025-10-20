package com.crayon.wisl.entity.response

data class Proposal(
    val id: Int,
    val category: String,
    val title: String,
    val content: String,
    val proposalCount: String,
    val matchingStatus: ProposalState,
    val date: String,
    val name: String
)

enum class ProposalState {
    WAITING,    // 응답 대기중
    ACCEPTED,   // 수락
    REJECTED    // 거절
}