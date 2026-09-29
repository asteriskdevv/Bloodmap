package io.github.asteriskdevv.bloodmap.models

import com.google.firebase.auth.FirebaseUser
import io.github.asteriskdevv.bloodmap.dtos.Account
import io.github.asteriskdevv.bloodmap.dtos.UserUpdateRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AuthService {
    @GET("/me")
    fun getMe(
        @Header("Authorization") authorization: String
    ) : Call<Account>

    @GET("/me/donations")
    fun getMeDonations(
        @Header("Authorization") authorization: String
    ) : Call<List<Donation>>

    @POST("/me/staff-application")
    fun postMeStaffApplication(
        @Header("Authorization") authorization: String
    ) : Call<Unit>

    @GET("/users")
    fun getStaffApplications(
        @Header("Authorization") authorization: String
    ) : Call<List<User>>

    @PATCH("/users/{id}")
    fun patchStaffApplication(
        @Header("Authorization") authorization: String, @Path("id") id: Long, @Body userUpdateRequest: UserUpdateRequest
    ) : Call<Unit>
}