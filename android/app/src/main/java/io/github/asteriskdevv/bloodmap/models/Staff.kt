package io.github.asteriskdevv.bloodmap.models

import io.github.asteriskdevv.bloodmap.enums.Role

data class Staff(
    override val id: Long,
    override val name: String,
    override val role: Role,
    val assignedMarkerName: String?
) : AccountModels
