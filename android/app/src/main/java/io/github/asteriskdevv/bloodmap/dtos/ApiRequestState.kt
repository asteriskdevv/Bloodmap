package io.github.asteriskdevv.bloodmap.dtos

import io.github.asteriskdevv.bloodmap.models.AccountModels

data class ApiRequestState(
    val result: Boolean,
    val signedAccount: AccountModels? = null,
    val errorMessage: String? = null
)
