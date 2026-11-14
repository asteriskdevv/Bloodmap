package io.github.asteriskdevv.bloodmap.viewmodels

import androidx.lifecycle.ViewModel
import dagger.hilt.android.AndroidEntryPoint
import io.github.asteriskdevv.bloodmap.models.AuthRepository
import io.github.asteriskdevv.bloodmap.models.MapRepository
import javax.inject.Inject

@AndroidEntryPoint
class DonationHistoryViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val mapRepository: MapRepository
) : ViewModel() {

}