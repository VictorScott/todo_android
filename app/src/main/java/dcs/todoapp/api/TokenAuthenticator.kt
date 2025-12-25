package dcs.todoapp.api

import android.content.Context
import dcs.todoapp.model.data.RefreshTokenRequest
import dcs.todoapp.preference.LocalPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val context: Context,
    private val apiService: ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Don't close the response! OkHttp needs it.

        return runBlocking {
            try {
                val localPreferences = LocalPreferences(context)
                val refreshToken = localPreferences.refreshToken.first()

                if (refreshToken.isNullOrEmpty()) {
                    return@runBlocking null
                }

                // Call refresh token API
                val refreshResponse = apiService.refreshToken(
                    RefreshTokenRequest(refreshToken)
                )

                if (refreshResponse.isSuccessful && refreshResponse.body()?.success == true) {
                    val newAccessToken = refreshResponse.body()?.data?.accessToken

                    if (!newAccessToken.isNullOrEmpty()) {
                        // Save new access token
                        val currentAccessToken = localPreferences.accessToken.first()
                        val currentName = localPreferences.userName.first()
                        val currentEmail = localPreferences.userEmail.first()
                        val currentUserId = localPreferences.userId.first()

                        if (!currentAccessToken.isNullOrEmpty() &&
                            !currentName.isNullOrEmpty() &&
                            !currentEmail.isNullOrEmpty() &&
                            !currentUserId.isNullOrEmpty()) {

                            localPreferences.saveUserData(
                                accessToken = newAccessToken,
                                refreshToken = refreshToken,
                                name = currentName,
                                email = currentEmail,
                                userId = currentUserId,
                                isLoggedIn = true
                            )

                            // Create new request with updated token
                            return@runBlocking response.request.newBuilder()
                                .removeHeader("Authorization")
                                .header("Authorization", "Bearer $newAccessToken")
                                .build()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            null
        }
    }
}