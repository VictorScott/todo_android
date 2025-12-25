package dcs.todoapp.model.data

import com.google.gson.annotations.SerializedName

data class AuthData(
    @SerializedName("user")
    val user: User,

    @SerializedName("accessToken")
    val accessToken: String,

    @SerializedName("refreshToken")
    val refreshToken: String
)
