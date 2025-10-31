import com.crayon.wisl.data.response.AuthorInfo
import com.google.gson.annotations.SerializedName

data class CommentDto(
    @SerializedName("commentId")
    val commentId: Int,

    @SerializedName("authorInfo")
    val authorInfo: AuthorInfo,

    @SerializedName("content")
    val content: String,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("isMine")
    val isMine: Boolean
)

// 서버 응답이 [ { ... }, { ... } ] 형태이므로 그냥 List<CommentDto>로 받으면 됨
typealias IdeaDetailCommentResponse = List<CommentDto>