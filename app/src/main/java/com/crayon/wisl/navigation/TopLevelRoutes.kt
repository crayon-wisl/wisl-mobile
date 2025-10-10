package com.crayon.wisl.navigation

import androidx.annotation.DrawableRes
import com.crayon.wisl.R

data class TopLevelRoute<T : Any>(
    val name: String,
    val route: T,
    @DrawableRes val icon: Int
)

val topLevelRoutes = listOf(
    TopLevelRoute("기획안", Proposal, R.drawable.ic_proposal),
    TopLevelRoute("펀딩", Funding, R.drawable.ic_funding),
    TopLevelRoute("홈", Home, R.drawable.ic_home),
    TopLevelRoute("채팅", Chat, R.drawable.ic_chat),
    TopLevelRoute("프로필", Profile, R.drawable.ic_profile),
)