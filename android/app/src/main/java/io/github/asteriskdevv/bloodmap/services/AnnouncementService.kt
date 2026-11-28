package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dtos.AnnouncementRequest
import io.github.asteriskdevv.bloodmap.models.Announcement
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface AnnouncementService {
    @GET("/announcements")
    fun getAnnouncements(
        @Header("Authorization") authorization: String
    ) : Call<List<Announcement>>

    @POST("/announcements")
    fun createAnnouncement(
        @Header("Authorization") authorization: String, @Body announcementRequest: AnnouncementRequest
    ) : Call<Announcement>

    @DELETE("/announcements/{id}")
    fun deleteAnnouncement(
        @Header("Authorization") authorization: String, @Path("id") id: Long
    ) : Call<Unit>
}