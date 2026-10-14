package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.models.Marker
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.Call

interface MapService {
    @GET("/markers")
    fun getAllMarkers(
        @Header("Authorization") authorization: String
    ) : Call<List<Marker>>
}