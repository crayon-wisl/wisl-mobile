package com.crayon.wisl.data.response

import com.google.gson.annotations.SerializedName

data class PlanningsResponse(
    @SerializedName("content")
    val content: Content,
    @SerializedName("hasNext")
    val hasNext: Boolean,
    @SerializedName("nextCursor")
    val nextCursor: String
)

data class Content(
    @SerializedName("plannings")
    val plannings: List<Planning>
)

data class Planning(
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("proposalNum")
    val proposalNum: Int,
    @SerializedName("status")
    val status: String,
    @SerializedName("createdat")
    val createdAt: String,
    @SerializedName("planner")
    val planner: Planner
)

data class Planner(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("profile")
    val profile: String,
    @SerializedName("fcmToken")
    val fcmToken: String
)