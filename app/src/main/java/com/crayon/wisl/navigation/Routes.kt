package com.crayon.wisl.navigation

import kotlinx.serialization.Serializable

// Bottom Navigation Routes
@Serializable
object Proposal
@Serializable
object Funding
@Serializable
object Home
@Serializable
object Chat
@Serializable
object Profile

// Other Routes
@Serializable
object Login
@Serializable
object SignUp
@Serializable
object CompanySignUp
@Serializable
object Onboarding
@Serializable
object ForgotPassword
@Serializable
object IdeaSearch
@Serializable
object IdeaRegister
@Serializable
data class ProposalDetail(val id: Long, val title: String)
@Serializable
object ProposalRegister
@Serializable
data class ProposalOffer(val id: String, val author: String)

@Serializable
data class IdeaDetail(
    val ideaId: Int,
    val title: String
)
@Serializable
object IdeaEdit
@Serializable
object Alarm
@Serializable
object ProfileEdit
@Serializable
object Point
@Serializable
object MyPost
@Serializable
object MyLikes
@Serializable
object MyComments
@Serializable
object MyFunding
@Serializable
object MyContracts
@Serializable
object UpdatePassword
@Serializable
data class FundingDetail(val id: String, val title: String)
@Serializable
object FundingRegister
@Serializable
object FundingCheckout

@Serializable
data class ChatRoom(
    val roomId: Int,
    val roomTitle: String = ""
)