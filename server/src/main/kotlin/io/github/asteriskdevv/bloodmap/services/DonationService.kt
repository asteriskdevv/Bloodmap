package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.entities.Donation
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.exceptions.DonationAlreadyPendingException
import io.github.asteriskdevv.bloodmap.exceptions.MarkerNotFoundException
import io.github.asteriskdevv.bloodmap.helpers.RoleChecker
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class DonationService(
    private val donationRepository: DonationRepository,
    private val markerRepository: MarkerRepository,
    private val roleChecker: RoleChecker
) {
    // --- role: ANYONE --- //

    // --- role: USER --- //
    @Transactional(readOnly = false)
    fun setDonation(jwt: Jwt, donationCreateRequest: DonationCreateRequest) : DonationResponse {
        val user = roleChecker.requireUser(jwt)
        val marker = markerRepository.findByIdAndDeletedAtIsNull(donationCreateRequest.markerId) ?: throw MarkerNotFoundException(donationCreateRequest.markerId)
        val donation = donationRepository.existsByDonorAndDonationStatus(user, DonationStatus.PENDING)

        if(!donation) return DonationResponse.convertFrom(donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = donationCreateRequest.scheduledAt)))
        else throw DonationAlreadyPendingException()
    }

    // --- role: STAFF --- //

    // --- role: ADMIN --- //
}