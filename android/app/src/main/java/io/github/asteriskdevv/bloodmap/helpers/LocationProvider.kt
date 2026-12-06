package io.github.asteriskdevv.bloodmap.helpers

import android.Manifest
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker.PERMISSION_GRANTED
import com.google.android.gms.location.LocationRequest.PRIORITY_HIGH_ACCURACY
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class LocationProvider @Inject constructor(
    @param:ApplicationContext
    private val context: Context
) {
    fun getLocation(onComplete: (LatLng?) -> Unit) {
        val permission = Manifest.permission.ACCESS_COARSE_LOCATION
        val result = ContextCompat.checkSelfPermission(context, permission)
        if(result != PERMISSION_GRANTED) {
            onComplete(null)
            return
        }

        val cancellationToken = CancellationTokenSource().token
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(PRIORITY_HIGH_ACCURACY, cancellationToken).addOnCompleteListener { task ->
                if(task.isSuccessful) {
                    if(task.result != null) {
                        onComplete(LatLng(task.result.latitude, task.result.longitude))
                    } else {
                        onComplete(null)
                    }
                } else {
                    onComplete(null)
                }
            }
    }
}