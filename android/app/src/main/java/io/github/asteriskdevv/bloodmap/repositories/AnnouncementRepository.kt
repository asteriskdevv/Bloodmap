package io.github.asteriskdevv.bloodmap.repositories

import io.github.asteriskdevv.bloodmap.dtos.AnnouncementRequest
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.convertToProblemDetailsResponse
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.getAnnouncementClient
import io.github.asteriskdevv.bloodmap.helpers.TokenProvider
import io.github.asteriskdevv.bloodmap.models.Announcement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject

class AnnouncementRepository @Inject constructor(
    private val tokenProvider: TokenProvider
) {
    fun getAnnouncements(
        onFailure: (String) -> Unit,
        onSuccess: (List<Announcement>) -> Unit
    ) {
        tokenProvider.getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if (idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                val call = getAnnouncementClient().getAnnouncements(idToken)
                call.enqueue(object: Callback<List<Announcement>> {
                    override fun onFailure(
                        call: Call<List<Announcement>>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<List<Announcement>>,
                        response: Response<List<Announcement>>
                    ) {
                        if(response.isSuccessful) {
                            val body = response.body()
                            onSuccess(body!!)
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

    fun createAnnouncement(
        title: String,
        content: String,
        onFailure: (String) -> Unit,
        onSuccess: (Announcement) -> Unit
    ) {
        tokenProvider.getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if (idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                val call = getAnnouncementClient().createAnnouncement(idToken, AnnouncementRequest(title, content))
                call.enqueue(object: Callback<Announcement> {
                    override fun onFailure(
                        call: Call<Announcement>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<Announcement>,
                        response: Response<Announcement>
                    ) {
                        if(response.isSuccessful) {
                            val body = response.body()
                            onSuccess(body!!)
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

    fun deleteAnnouncement(
        id: Long,
        onFailure: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        tokenProvider.getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if (idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                val call = getAnnouncementClient().deleteAnnouncement(idToken, id)
                call.enqueue(object: Callback<Unit> {
                    override fun onFailure(
                        call: Call<Unit>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<Unit>,
                        response: Response<Unit>
                    ) {
                        if(response.isSuccessful) {
                            onSuccess()
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

// --- TokenProvider preset ---
//tokenProvider.getToken { result ->
//    if(result.isFailure) {
//        val exception = result.exceptionOrNull()
//        onFailure(exception?.message ?: "Failed to retrieve an ID Token")
//    } else {
//        val idToken = result.getOrNull()
//        if (idToken == null) {
//            onFailure("Failed to retrieve an ID Token")
//            return@getToken
//        }
//
//
//    }
//}
}