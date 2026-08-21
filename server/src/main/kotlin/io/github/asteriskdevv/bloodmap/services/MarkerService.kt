package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.exceptions.MarkerAlreadyExistsException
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
        return markers.map { marker -> MarkerResponse.convertFrom(marker) }
    }

    fun getAllMarkersWithShortage(shortages: List<BloodType>?): List<MarkerResponse> {
        val markers = markerRepository.findAllByShortages(shortages)
        return markers.map { marker -> MarkerResponse.convertFrom(marker) }
    }

    fun getMarker(id: Long): MarkerResponse {
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        return MarkerResponse.convertFrom(marker)
    }

    @Transactional(readOnly = false)
    fun setMarker(markerRequest: MarkerRequest) : MarkerResponse {
        val marker = MarkerRequest.toEntity(markerRequest)
        if(markerRepository.existsByName(marker.name)) throw MarkerAlreadyExistsException(marker.name)
        else markerRepository.save(marker)
        return MarkerResponse.convertFrom(marker)
    }

//    fun getDeletedMarkers(): List<MarkerResponse> {
//        val markers = markerRepository.findAllByDeletedAtIsNotNull()
//        return markers.map { marker -> MarkerResponse.convertFrom(marker) }
//    }


}