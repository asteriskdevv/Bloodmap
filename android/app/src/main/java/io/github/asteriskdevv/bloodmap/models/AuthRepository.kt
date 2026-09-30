package io.github.asteriskdevv.bloodmap.models

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import io.github.asteriskdevv.bloodmap.dtos.Account
import io.github.asteriskdevv.bloodmap.dtos.AuthActivityState
import io.github.asteriskdevv.bloodmap.dtos.UserUpdateRequest
import io.github.asteriskdevv.bloodmap.enums.AuthResult
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.convertToProblemDetailsResponse
import io.github.asteriskdevv.bloodmap.helpers.RetrofitClient.getApiClient
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor() {
    private var auth = Firebase.auth
    private var account: Account? = null
    private var donations: List<Donation>? = null
    private var applications: List<User>? = null
//    private val authActivityState = MutableLiveData<AuthActivityState>()

//    fun getAuthState() : LiveData<AuthActivityState?> {
//        return authActivityState
//    }

    fun clearCache() {
        account = null
        donations = null
        applications = null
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
//                authActivityState.value = AuthActivityState(AuthResult.AUTHORIZED, null)
            } else {
                onFailure(task.exception!!.message)
//                authActivityState.value = AuthActivityState(AuthResult.LOGIN_FAILED, task.exception!!.message)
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
//                authActivityState.value =
//                    AuthActivityState(AuthResult.REGISTRATION_FAILED, task.exception!!.message)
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
                getToken(
                    forceRefresh = true,
                    onResult = { result ->
                        if(result.isSuccess) onSuccess()
                        else onForceRefreshFailure("An error occurred during force-refreshing the idToken")
                    })
//                onSuccess()
//                authActivityState.value = AuthActivityState(AuthResult.AUTHORIZED, null)
            } else {
                onFailure(task.exception!!.message)
//                authActivityState.value = AuthActivityState(AuthResult.UPDATE_FAILED, task.exception!!.message)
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
//                    authActivityState.value = AuthActivityState(AuthResult.AUTHORIZED, null)
                } else {
                    onFailure(task.exception!!.message)
//                    authActivityState.value = AuthActivityState(AuthResult.LOGIN_FAILED, task.exception!!.message)
                }
            }
    }

    fun getToken(forceRefresh: Boolean = false, onResult: (Result<String>) -> Unit) {
        val user = auth.currentUser
        if(user == null) {
            onResult(Result.failure(IllegalStateException("User not authenticated")))
            return
        }

        user.getIdToken(forceRefresh)
            .addOnCompleteListener { task ->
                if(task.isSuccessful) {
                    if(task.result.token == null) onResult(Result.failure(IllegalStateException("An empty idToken was returned")))
                    else {
                        val idToken = task.result.token
                        onResult(Result.success("Bearer $idToken"))
                    }
                } else {
                    onResult(Result.failure(task.exception ?: IllegalStateException("Failed to retrieve an ID token")))
                }
            }
    }


    fun getMyAccount(
        onSuccess: (Account) -> Unit,
        onFailure: (String) -> Unit
    ) {
        getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if(idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                if(account == null) {
                    val call = getApiClient().getMe(idToken)
                    call.enqueue(object: Callback<Account> {
                        override fun onFailure(
                            call: Call<Account>,
                            throwable: Throwable
                        ) {
                            onFailure(throwable.message ?: "Failed to connect to the server")
                        }
                        override fun onResponse(
                            call: Call<Account>,
                            response: Response<Account>
                        ) {
                            if(response.isSuccessful) {
                                val body = response.body()
                                if(body == null) onFailure("An empty response was returned")
                                else {
                                    account = body
                                    onSuccess(requireNotNull(account))
                                }
                            } else {
                                val problemDetailResponse = convertToProblemDetailsResponse(response)
                                onFailure(problemDetailResponse!!.detail)
                            }
                        }
                    })
                } else {
                    onSuccess(requireNotNull(account))
                }
            }
        }
    }

    fun getMyDonations(
        onSuccess: (List<Donation>) -> Unit,
        onFailure: (String) -> Unit
    ) {
        getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if(idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                if(donations == null) {
                    val call = getApiClient().getMeDonations(idToken)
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
                                else {
                                    donations = body
                                    onSuccess(requireNotNull(donations))
                                }
                            } else {
                                val problemDetailResponse = convertToProblemDetailsResponse(response)
                                onFailure(problemDetailResponse!!.detail)
                            }
                        }
                    })
                } else {
                    onSuccess(requireNotNull(donations))
                }
            }
        }
    }

    fun postStaffApplication(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if(idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                val call = getApiClient().postMeStaffApplication(idToken)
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
                            account = null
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
        getToken { result ->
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
                    val call = getApiClient().getStaffApplications(idToken, StaffApplication.PENDING)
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
        getToken { result ->
            if(result.isFailure) {
                val exception = result.exceptionOrNull()
                onFailure(exception?.message ?: "Failed to retrieve an ID Token")
            } else {
                val idToken = result.getOrNull()
                if(idToken == null) {
                    onFailure("Failed to retrieve an ID Token")
                    return@getToken
                }

                val call = getApiClient().patchStaffApplication(idToken, user.id, UserUpdateRequest(applicationDecision))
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