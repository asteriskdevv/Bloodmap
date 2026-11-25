package io.github.asteriskdevv.bloodmap.helpers

import com.google.gson.GsonBuilder
import io.github.asteriskdevv.bloodmap.BuildConfig
import io.github.asteriskdevv.bloodmap.dtos.ProblemDetailResponse
import io.github.asteriskdevv.bloodmap.services.AuthService
import io.github.asteriskdevv.bloodmap.services.MainService
import io.github.asteriskdevv.bloodmap.services.MapService
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.time.Instant

object RetrofitClient {
    var retrofit: Retrofit? = null
    var authService: AuthService? = null
    var mapService: MapService? = null
    var mainService: MainService? = null

    fun getClient() : Retrofit {
        if(retrofit == null) {
            val gson = GsonBuilder()
                .registerTypeAdapter(Instant::class.java, InstantTypeAdapter())
                .create()

            retrofit = Retrofit.Builder()
                .baseUrl(BuildConfig.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
        }
        return requireNotNull(retrofit)
    }

    fun getAuthClient() : AuthService {
        if(authService == null) {
            authService = getClient().create(AuthService::class.java)
        }
        return requireNotNull(authService)
    }

    fun getMapClient() : MapService {
        if(mapService == null) {
            mapService = getClient().create(MapService::class.java)
        }
        return requireNotNull(mapService)
    }

    fun getMainClient() : MainService {
        if(mainService == null) {
            mainService = getClient().create(MainService::class.java)
        }
        return requireNotNull(mainService)
    }

    fun convertToProblemDetailsResponse(response: Response<*>) : ProblemDetailResponse? {
        val problemDetailResponse = getClient().responseBodyConverter<ProblemDetailResponse>(
            ProblemDetailResponse::class.java,
            emptyArray()
        ).convert(response.errorBody())
        return problemDetailResponse
    }
}