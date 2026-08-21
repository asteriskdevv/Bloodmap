package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.exceptions.MarkerNotFoundException
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class MarkerService(
    private val markerRepository: MarkerRepository
) {
    fun getAllMarkers(): List<MarkerResponse> {
        val markers = markerRepository.findAllByDeletedAtIsNull()
        return markers.map { marker -> MarkerResponse(requireNotNull(marker.id), marker.name, marker.lat, marker.lng) }
    }

    fun getAllMarkersWithShortage(shortages: List<BloodType>?): List<MarkerResponse> {
        val markers = markerRepository.findAllByShortages(shortages)
        return markers.map { marker -> MarkerResponse(requireNotNull(marker.id), marker.name, marker.lat, marker.lng) }
    }

    fun getMarker(id: Long): MarkerResponse {
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        return MarkerResponse(requireNotNull(marker.id), marker.name, marker.lat, marker.lng)
    }

//    fun getDeletedMarkers(): List<MarkerResponse> {
//        val markers = markerRepository.findAllByDeletedAtIsNotNull()
//        return markers.map { marker -> MarkerResponse(requireNotNull(marker.id), marker.name, marker.lat, marker.lng)}
//    }


}