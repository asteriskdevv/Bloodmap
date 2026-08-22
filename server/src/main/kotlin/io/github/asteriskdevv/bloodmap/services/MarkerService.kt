package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.dto.ShortageRequest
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

    fun getAllMarkersWithShortages(shortages: List<BloodType>): List<MarkerResponse> {
        val markers = markerRepository.findAllByShortages(shortages)
        return markers.map { marker -> MarkerResponse.convertFrom(marker) }
    }

    fun getMarker(id: Long): MarkerResponse {
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        return MarkerResponse.convertFrom(marker)
    }

    @Transactional(readOnly = false)
    fun setMarker(markerRequest: MarkerRequest) : MarkerResponse {
        val marker = markerRequest.toEntity()
        if(markerRepository.existsByName(marker.name)) throw MarkerAlreadyExistsException(marker.name)
        else return MarkerResponse.convertFrom(markerRepository.save(marker))
    }

    @Transactional(readOnly = false)
    fun putMarker(id: Long, markerRequest: MarkerRequest) : MarkerResponse {
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        if(markerRepository.existsByNameAndIdNot(markerRequest.name.trim(), id)) {
            throw MarkerAlreadyExistsException(markerRequest.name)
        } else {
            marker.name = markerRequest.name.trim()
            marker.lat = markerRequest.lat
            marker.lng = markerRequest.lng
        }
        return MarkerResponse.convertFrom(marker)
    }

    @Transactional(readOnly = false)
    fun putShortages(id: Long, shortageRequest: ShortageRequest) {
        // --- firebase uid authentication to be implemented --- //
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        marker.shortages = shortageRequest.fromListToSet()
    }

    @Transactional(readOnly = false)
    fun deleteMarker(id: Long) {
        // --- firebase uid authentication to be implemented --- //
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        marker.exclude()
    }



//    fun getDeletedMarkers(): List<MarkerResponse> {
//        val markers = markerRepository.findAllByDeletedAtIsNotNull()
//        return markers.map { marker -> MarkerResponse.convertFrom(marker) }
//    }


}