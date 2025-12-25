package dcs.todoapp.model.data

import com.google.gson.annotations.SerializedName

data class TodoResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("code")
    val code: Int,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: TodoData?
)

data class TodoData(
    @SerializedName("id")
    val id: Int,

    @SerializedName("description")
    val description: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String,

    @SerializedName("started_at")
    val startedAt: String?,

    @SerializedName("completed_at")
    val completedAt: String?
)

data class TodoListResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("code")
    val code: Int,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: TodoListData?
)

data class TodoListData(
    @SerializedName("items")
    val items: List<TodoData>?,

    @SerializedName("pagination")
    val pagination: PaginationData?
)

data class PaginationData(
    @SerializedName("total")
    val total: Int,

    @SerializedName("page")
    val page: Int,

    @SerializedName("limit")
    val limit: Int,

    @SerializedName("totalPages")
    val totalPages: Int
)

data class CreateTodoRequest(
    @SerializedName("description")
    val description: String
)