package io.github.asteriskdevv.bloodmap.models

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import javax.inject.Inject

class MapRepository @Inject constructor() {
    private var auth = Firebase.auth

    fun getAllMarkers(
        onFailure: (String) -> Unit,
        onSuccess: (List<Marker>) -> Unit
    ) {

    }
}