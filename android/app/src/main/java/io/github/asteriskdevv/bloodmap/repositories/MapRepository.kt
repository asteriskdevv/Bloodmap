package io.github.asteriskdevv.bloodmap.repositories

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import io.github.asteriskdevv.bloodmap.dtos.AssignedMarkerRequest
import io.github.asteriskdevv.bloodmap.dtos.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dtos.DonationResponse
import io.github.asteriskdevv.bloodmap.dtos.DonationUpdateRequest
import io.github.asteriskdevv.bloodmap.dtos.MarkerRequest
import io.github.asteriskdevv.bloodmap.dtos.MarkerResponse
import io.github.asteriskdevv.bloodmap.dtos.ShortageRequest
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.convertToProblemDetailsResponse
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.getMapClient
import io.github.asteriskdevv.bloodmap.helpers.TokenProvider
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.Marker
import retrofit2.Call
import javax.inject.Inject
import retrofit2.Callback
import retrofit2.Response
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class MapRepository @Inject constructor(
    private val tokenProvider: TokenProvider
) {
    private var auth = Firebase.auth

    fun getAllMarkers(
        onFailure: (String) -> Unit,
        onSuccess: (List<Marker>) -> Unit
    ) {
        tokenProvider.getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if(idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                val call = getMapClient().getAllMarkers(idToken)
                call.enqueue(object: Callback<List<Marker>> {
                    override fun onFailure(
                        call: Call<List<Marker>>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<List<Marker>>,
                        response: Response<List<Marker>>
                    ) {
                        if(response.isSuccessful) {
                            val body = response.body()
                            if(body == null) onFailure("An empty response was returned")
                            else onSuccess(body)
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

    fun applyDonation(
        id: Long,
        scheduledAt: Instant,
        onFailure: (String) -> Unit,
        onSuccess: () -> Unit
    ) {
        tokenProvider.getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if(idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                val call = getMapClient().postDonation(idToken, DonationCreateRequest(id, scheduledAt))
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

    fun createMarker(
        name: String,
        lat: Double,
        lng: Double,
        onFailure: (String) -> Unit,
        onSuccess: (Marker) -> Unit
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

                val call = getMapClient().postMarker(idToken, MarkerRequest(name, lat, lng))
                call.enqueue(object: Callback<MarkerResponse> {
                    override fun onFailure(
                        call: Call<MarkerResponse>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<MarkerResponse>,
                        response: Response<MarkerResponse>
                    ) {
                        if(response.isSuccessful) {
                            val body = response.body()
                            onSuccess(body!!.toMarker())
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

    fun updateMarker(
        id: Long,
        name: String,
        lat: Double,
        lng: Double,
        onFailure: (String) -> Unit,
        onSuccess: (Marker) -> Unit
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

                val call = getMapClient().updateMarker(idToken, id, MarkerRequest(name, lat, lng))
                call.enqueue(object: Callback<MarkerResponse> {
                    override fun onFailure(
                        call: Call<MarkerResponse>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<MarkerResponse>,
                        response: Response<MarkerResponse>
                    ) {
                        if(response.isSuccessful) {
                            val body = response.body()
                            onSuccess(body!!.toMarker())
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

    fun deleteMarker(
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

                val call = getMapClient().deleteMarker(idToken, id)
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

    fun assignMarker(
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

                val call = getMapClient().assignMarker(idToken, AssignedMarkerRequest(id))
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

    fun unassignMarker(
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

                val call = getMapClient().unassignMarker(idToken)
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

    fun modifyShortages(
        id: Long,
        shortages: Set<BloodType>,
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

                val call = getMapClient().putShortages(idToken, id, ShortageRequest(shortages))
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

    fun getReservations(
        id: Long,
        date: LocalDate,
        zone: ZoneId,
        onFailure: (String) -> Unit,
        onSuccess: (List<Donation>) -> Unit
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

                val call = getMapClient().getReservations(idToken, id, date, zone)
                call.enqueue(object: Callback<List<Donation>> {
                    override fun onFailure(
                        call: Call<List<Donation>>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<List<Donation>>,
                        response: Response<List<Donation>>
                    ) {
                        if(response.isSuccessful) {
                            val body = response.body()
                            if(body == null) onFailure("An empty response was returned")
                            else onSuccess(body)
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

    fun modifyReservation(
        id: Long,
        status: DonationStatus,
        type: BloodType?,
        donatedAt: Instant?,
        onFailure: (String) -> Unit,
        onSuccess: (Donation) -> Unit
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

                val call = getMapClient().modifyDonation(idToken, id,
                    DonationUpdateRequest(status, type, donatedAt))
                call.enqueue(object: Callback<DonationResponse> {
                    override fun onFailure(
                        call: Call<DonationResponse>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to connect to the server")
                    }
                    override fun onResponse(
                        call: Call<DonationResponse>,
                        response: Response<DonationResponse>
                    ) {
                        if(response.isSuccessful) {
                            val body = response.body()
                            onSuccess(body!!.toDonation())
                        } else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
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
