package io.github.asteriskdevv.bloodmap.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class AnnouncementRequest(
    @NotBlank
    @Size(max = 100)
    val title: String,
    @NotBlank
    @Size(max = 300)
    val content: String
)
