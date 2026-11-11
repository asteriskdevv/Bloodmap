package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dtos.AssignedMarkerRequest
import io.github.asteriskdevv.bloodmap.dtos.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dtos.MarkerRequest
import io.github.asteriskdevv.bloodmap.dtos.MarkerResponse
import io.github.asteriskdevv.bloodmap.dtos.ShortageRequest
import io.github.asteriskdevv.bloodmap.models.Marker
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MapService {
    @GET("/markers")
    fun getAllMarkers(
        @Header("Authorization") authorization: String
    ) : Call<List<Marker>>

    @POST("/donations")
    fun postDonation(
        @Header("Authorization") authorization: String, @Body donationCreateRequest: DonationCreateRequest
    ) : Call<Unit>

    @PUT("/markers/{id}")
    fun updateMarker(
        @Header("Authorization") authorization: String, @Path("id") id: Long, @Body markerRequest: MarkerRequest
    ) : Call<MarkerResponse>

    @POST("/markers")
    fun postMarker(
        @Header("Authorization") authorization: String, @Body markerRequest: MarkerRequest
    ) : Call<MarkerResponse>

    @DELETE("/markers/{id}")
    fun deleteMarker(
        @Header("Authorization") authorization: String, @Path("id") id: Long
    ) : Call<Unit>

    @PUT("/me/assigned-marker")
    fun assignMarker(
        @Header("Authorization") authorization: String, @Body assignedMarkerRequest: AssignedMarkerRequest
    ) : Call<Unit>

    @DELETE("/me/assigned-marker")
    fun unassignMarker(
        @Header("Authorization") authorization: String
    ) : Call<Unit>

    @PUT("/markers/{id}/shortages")
    fun putShortages(
        @Header("Authorization") authorization: String, @Path("id") id: Long, @Body shortageRequest: ShortageRequest
    ) : Call<Unit>
}