package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dtos.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.models.Marker
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface MapService {
    @GET("/markers")
    fun getAllMarkers(
        @Header("Authorization") authorization: String
    ) : Call<List<Marker>>

    @POST("/donations")
    fun postDonation(
        @Header("Authorization") authorization: String, @Body donationCreateRequest: DonationCreateRequest
    ) : Call<Unit>
}