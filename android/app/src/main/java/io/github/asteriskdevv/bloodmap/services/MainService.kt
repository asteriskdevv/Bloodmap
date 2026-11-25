package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.models.Announcement
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header

interface MainService {
    @GET("/announcements")
    fun getAnnouncements(
        @Header("Authorization") authorization: String
    ) : Call<List<Announcement>>
}