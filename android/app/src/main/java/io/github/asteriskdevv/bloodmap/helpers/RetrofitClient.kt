package io.github.asteriskdevv.bloodmap.helpers

import io.github.asteriskdevv.bloodmap.BuildConfig
import io.github.asteriskdevv.bloodmap.models.AuthService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    var retrofit: Retrofit? = null
    var authService: AuthService? = null

    fun getClient() : Retrofit {
        if(retrofit == null) {
            retrofit = Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return requireNotNull(retrofit)
    }

    fun getApiClient() : AuthService {
        if(authService == null) {
            authService = getClient().create(AuthService::class.java)
        }
        return requireNotNull(authService)
    }
}