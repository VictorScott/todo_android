package dcs.todoapp.api

import android.content.Context
import dcs.todoapp.preference.LocalPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip adding token for auth endpoints
        val url = originalRequest.url.toString()
        if (url.contains("/auth/")) {
            return chain.proceed(originalRequest)
        }

        return runBlocking {
            val localPreferences = LocalPreferences(context)
            val accessToken = localPreferences.accessToken.first()

            if (!accessToken.isNullOrEmpty()) {
                // Add token to request
                val authenticatedRequest = originalRequest.newBuilder()
                    .header("Authorization", "Bearer $accessToken")
                    .build()

                // Proceed with the authenticated request
                return@runBlocking chain.proceed(authenticatedRequest)
            } else {
                // No token, proceed with original request
                return@runBlocking chain.proceed(originalRequest)
            }
        }
    }
}