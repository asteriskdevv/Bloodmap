package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.MarkerRequest
import io.github.asteriskdevv.bloodmap.dto.MarkerResponse
import io.github.asteriskdevv.bloodmap.dto.ShortageRequest
import io.github.asteriskdevv.bloodmap.enums.BloodType
import io.github.asteriskdevv.bloodmap.exceptions.MarkerAlreadyExistsException
import io.github.asteriskdevv.bloodmap.exceptions.MarkerIncorrectReferenceException
import io.github.asteriskdevv.bloodmap.exceptions.MarkerNotFoundException
import io.github.asteriskdevv.bloodmap.exceptions.UserNotAssignedException
import io.github.asteriskdevv.bloodmap.helpers.RoleChecker
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.ZoneId

@Service
@Transactional(readOnly = true)
class MarkerService(
    private val markerRepository: MarkerRepository,
    private val donationRepository: DonationRepository,
    private val userRepository: UserRepository,
    private val roleChecker: RoleChecker
) {
    // --- role: ANYONE --- //
    fun getMarkers(): List<MarkerResponse> {
        val markers = markerRepository.findAllByDeletedAtIsNull()
        return markers.map { marker -> MarkerResponse.convertFrom(marker) }
    }

    fun getMarkersWithShortages(shortages: List<BloodType>): List<MarkerResponse> {
        val markers = markerRepository.findAllByShortages(shortages)
        return markers.map { marker -> MarkerResponse.convertFrom(marker) }
    }

    fun getMarkerById(id: Long): MarkerResponse {
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        return MarkerResponse.convertFrom(marker)
    }

    // --- role: USER --- //


    // --- role: STAFF --- //
    @Transactional(readOnly = false)
    fun putShortages(jwt: Jwt, id: Long, shortageRequest: ShortageRequest) {
        val user = roleChecker.requireStaff(jwt)
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)

        user.assignedMarker ?: throw UserNotAssignedException()
        if(user.assignedMarker?.id == id) marker.shortages = shortageRequest.shortages
        else throw MarkerIncorrectReferenceException(marker.id)
    }

    fun getMarkersDonations(jwt: Jwt, id: Long, date: LocalDate, zone: ZoneId) : List<DonationResponse> {
        val user = roleChecker.requireStaff(jwt)
        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)

        user.assignedMarker ?: throw UserNotAssignedException()
        if(user.assignedMarker?.id != marker.id) throw MarkerIncorrectReferenceException(marker.id)
        else {
            val from = date.atStartOfDay(zone).toInstant()
            val to = date.plusDays(1).atStartOfDay(zone).toInstant()
            val donations = donationRepository.findDonationsByMarkersOfOneDay(marker, from, to)
            return donations.map { donation -> DonationResponse.convertFrom(donation) }
        }
    }

    // --- role: ADMIN --- //
    @Transactional(readOnly = false)
    fun postMarker(jwt: Jwt, markerRequest: MarkerRequest) : MarkerResponse {
        roleChecker.requireAdmin(jwt)

        val marker = markerRequest.toEntity()
        if(markerRepository.existsByName(marker.name)) throw MarkerAlreadyExistsException(marker.name)
        else return MarkerResponse.convertFrom(markerRepository.save(marker))
    }

    @Transactional(readOnly = false)
    fun putMarker(jwt: Jwt, id: Long, markerRequest: MarkerRequest) : MarkerResponse {
        roleChecker.requireAdmin(jwt)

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
    fun deleteMarker(jwt: Jwt, id: Long) {
        roleChecker.requireAdmin(jwt)

        val marker = markerRepository.findByIdAndDeletedAtIsNull(id) ?: throw MarkerNotFoundException(id)
        val staffs = userRepository.findAllByAssignedMarker(marker)
        for(staff in staffs) {
            staff.assignedMarker = null
        }
        marker.exclude()
    }
}