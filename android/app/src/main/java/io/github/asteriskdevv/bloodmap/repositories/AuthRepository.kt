package io.github.asteriskdevv.bloodmap.repositories

import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import io.github.asteriskdevv.bloodmap.dtos.AccountResponse
import io.github.asteriskdevv.bloodmap.dtos.UserUpdateRequest
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.convertToProblemDetailsResponse
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.getAuthClient
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.getMapClient
import io.github.asteriskdevv.bloodmap.helpers.TokenProvider
import io.github.asteriskdevv.bloodmap.models.Donation
import io.github.asteriskdevv.bloodmap.models.User
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val tokenProvider: TokenProvider
) {
    private var auth = Firebase.auth
    private var accountResponse: AccountResponse? = null
    private var applications: List<User>? = null

    fun clearAllCaches() {
        accountResponse = null
        applications = null
    }

    fun clearAccountCache() {
        accountResponse = null
    }

    fun loginFirebase(
        email: String,
        password: String,
        onFailure: (String?) -> Unit,
        onSuccess: () -> Unit,
        ) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                onSuccess()
            } else {
                onFailure(task.exception!!.message)
            }
        }
    }

    fun registerFirebase(
        email: String,
        password: String,
        name: String,
        onRegistrationFailure: (String?) -> Unit,
        onUpdateFailure: (String?) -> Unit,
        onForceRefreshFailure: (String?) -> Unit,
        onSuccess: () -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                updateNameFirebase(name, onUpdateFailure, onForceRefreshFailure, onSuccess)
            } else {
                onRegistrationFailure(task.exception!!.message)
            }
        }
    }

    fun updateNameFirebase(
        name: String,
        onFailure: (String?) -> Unit,
        onForceRefreshFailure: (String?) -> Unit,
        onSuccess: () -> Unit
        ) {
        auth.currentUser!!.updateProfile(
            UserProfileChangeRequest.Builder()
            .setDisplayName(name).build()).addOnCompleteListener { task ->
            if(task.isSuccessful) {
                tokenProvider.getToken(
                    forceRefresh = true,
                    onResult = { result ->
                        if(result.isSuccess) onSuccess()
                        else onForceRefreshFailure("An error occurred during force-refreshing the idToken")
                    })
            } else {
                onFailure(task.exception!!.message)
            }
        }
    }

    fun loginFirebaseViaGoogle(
        idToken: String,
        onFailure: (String?) -> Unit,
        onSuccess: () -> Unit
    ) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if(task.isSuccessful) {
                    onSuccess()
                } else {
                    onFailure(task.exception!!.message)
                }
            }
    }

    fun getMyAccount(
        onSuccess: (AccountResponse) -> Unit,
        onFailure: (String) -> Unit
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

                if(accountResponse == null) {
                    val call = getAuthClient().getMe(idToken)
                    call.enqueue(object: Callback<AccountResponse> {
                        override fun onFailure(
                            call: Call<AccountResponse>,
                            throwable: Throwable
                        ) {
                            onFailure(throwable.message ?: "Failed to connect to the server")
                        }
                        override fun onResponse(
                            call: Call<AccountResponse>,
                            response: Response<AccountResponse>
                        ) {
                            if(response.isSuccessful) {
                                val body = response.body()
                                if(body == null) onFailure("An empty response was returned")
                                else {
                                    accountResponse = body
                                    onSuccess(requireNotNull(accountResponse))
                                }
                            } else {
                                val problemDetailResponse = convertToProblemDetailsResponse(response)
                                onFailure(problemDetailResponse!!.detail)
                            }
                        }
                    })
                } else {
                    onSuccess(requireNotNull(accountResponse))
                }
            }
        }
    }

    fun getMyDonations(
        onSuccess: (List<Donation>) -> Unit,
        onFailure: (String) -> Unit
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

                val call = getAuthClient().getMeDonations(idToken)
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
                            if(body == null) onFailure("No donation was found")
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

    fun cancelDonation(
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

                val call = getMapClient().cancelDonation(idToken, id)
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

    fun postStaffApplication(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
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

                val call = getAuthClient().postMeStaffApplication(idToken)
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
                        }
                        else {
                            val problemDetailResponse = convertToProblemDetailsResponse(response)
                            onFailure(problemDetailResponse!!.detail)
                        }
                    }
                })
            }
        }
    }

    fun getStaffApplications(
        onSuccess: (List<User>) -> Unit,
        onFailure: (String) -> Unit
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

                if(applications == null) {
                    val call = getAuthClient().getStaffApplications(idToken, StaffApplication.PENDING)
                    call.enqueue(object: Callback<List<User>> {
                        override fun onFailure(
                            call: Call<List<User>>,
                            throwable: Throwable
                        ) {
                            onFailure(throwable.message ?: "Failed to connect to the server")
                        }
                        override fun onResponse(
                            call: Call<List<User>>,
                            response: Response<List<User>>
                        ) {
                            if(response.isSuccessful) {
                                val body = response.body()
                                if(body == null) onFailure("No application was found")
                                else {
                                    applications = body
                                    onSuccess(requireNotNull(applications))
                                }
                            } else {
                                val problemDetailResponse = convertToProblemDetailsResponse(response)
                                onFailure(problemDetailResponse!!.detail)
                            }
                        }
                    })
                } else {
                    onSuccess(requireNotNull(applications))
                }
            }
        }
    }

    fun patchStaffApplication(
        onSuccess: (List<User>) -> Unit,
        onFailure: (String) -> Unit,
        user: User,
        applicationDecision: StaffApplication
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

                val call = getAuthClient().patchStaffApplication(idToken, user.id, UserUpdateRequest(applicationDecision))
                call.enqueue(object: Callback<Unit> {
                    override fun onFailure(
                        call: Call<Unit>,
                        throwable: Throwable
                    ) {
                        onFailure(throwable.message ?: "Failed to update the application")
                    }
                    override fun onResponse(
                        call: Call<Unit>,
                        response: Response<Unit>
                    ) {
                        if(response.isSuccessful) {
                            applications = applications!!.filterNot { it.id == user.id }
                            onSuccess(requireNotNull(applications))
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

// --- idToken template --- //
//getToken { result ->
//    if(result.isFailure) {
//        val exception = result.exceptionOrNull()
//        onFailure(exception?.message ?: "Failed to retrieve an ID Token")
//    } else {
//        val idToken = result.getOrNull()
//        if(idToken == null) {
//            onFailure("Failed to retrieve an ID Token")
//            return@getToken
//        }
//    }
//}