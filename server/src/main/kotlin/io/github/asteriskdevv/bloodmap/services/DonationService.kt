package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.DonationCreateRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import io.github.asteriskdevv.bloodmap.dto.DonationUpdateRequest
import io.github.asteriskdevv.bloodmap.entities.Donation
import io.github.asteriskdevv.bloodmap.enums.DonationStatus
import io.github.asteriskdevv.bloodmap.exceptions.DonationAlreadyCancelledException
import io.github.asteriskdevv.bloodmap.exceptions.DonationAlreadyPendingException
import io.github.asteriskdevv.bloodmap.exceptions.DonationAlreadyProcessedException
import io.github.asteriskdevv.bloodmap.exceptions.DonationIncorrectAssignmentException
import io.github.asteriskdevv.bloodmap.exceptions.DonationIncorrectUserReferenceException
import io.github.asteriskdevv.bloodmap.exceptions.DonationInsufficientRequestException
import io.github.asteriskdevv.bloodmap.exceptions.DonationNotFoundException
import io.github.asteriskdevv.bloodmap.exceptions.DonationStatusMisassignmentException
import io.github.asteriskdevv.bloodmap.exceptions.MarkerNotFoundException
import io.github.asteriskdevv.bloodmap.helpers.RoleChecker
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class DonationService(
    private val donationRepository: DonationRepository,
    private val markerRepository: MarkerRepository,
    private val userRepository: UserRepository,
    private val roleChecker: RoleChecker
) {
    // --- role: ANYONE --- //

    // --- role: USER --- //
    @Transactional(readOnly = false)
    fun postDonation(jwt: Jwt, donationCreateRequest: DonationCreateRequest) : DonationResponse {
        val user = roleChecker.requireUser(jwt)
        val marker = markerRepository.findByIdAndDeletedAtIsNull(donationCreateRequest.markerId) ?: throw MarkerNotFoundException(donationCreateRequest.markerId)
        val donation = donationRepository.existsByDonorAndDonationStatus(user, DonationStatus.PENDING)

        if(!donation) return DonationResponse.convertFrom(donationRepository.save(Donation(donor = user, marker = marker, scheduledAt = donationCreateRequest.scheduledAt)))
        else throw DonationAlreadyPendingException()
    }

    @Transactional(readOnly = false)
    fun deleteDonation(jwt: Jwt, id: Long) {
        val user = roleChecker.requireUser(jwt)
        val donation = donationRepository.findByIdOrNull(id) ?: throw DonationNotFoundException()

        if(user.id != donation.donor.id) throw DonationIncorrectUserReferenceException()
        else {
            if(donation.donationStatus != DonationStatus.PENDING) throw DonationAlreadyProcessedException()
            else donation.donationStatus = DonationStatus.CANCELLED
        }
    }

    // --- role: STAFF --- //
    @Transactional(readOnly = false)
    fun patchDonation(jwt: Jwt, id: Long, donationUpdateRequest: DonationUpdateRequest) : DonationResponse {
        val user = roleChecker.requireStaff(jwt)
        val donation = donationRepository.findByIdOrNull(id) ?: throw DonationNotFoundException()

        if(user.assignedMarker?.id != donation.marker.id) throw DonationIncorrectAssignmentException()
        else {
            if(donation.donationStatus == DonationStatus.CANCELLED) throw DonationAlreadyCancelledException()
            else {
                val decision = donationUpdateRequest.donationStatus
                if(decision == DonationStatus.DONE) {
                    val bloodType = donationUpdateRequest.donorBloodType ?: throw DonationInsufficientRequestException()
                    val donatedAt = donationUpdateRequest.donatedAt ?: throw DonationInsufficientRequestException()

                    donation.donationStatus = DonationStatus.DONE
                    donation.donorBloodType = bloodType
                    donation.donatedAt = donatedAt
                    donation.recordedBy = user
                }
                else if(decision == DonationStatus.CANCELLED) {
                    donation.donationStatus = DonationStatus.CANCELLED
                    donation.donorBloodType = null
                    donation.donatedAt = null
                    donation.recordedBy = null
                }
                else if(decision == DonationStatus.NOT_SHOWN) {
                    donation.donationStatus = DonationStatus.NOT_SHOWN
                    donation.donorBloodType = null
                    donation.donatedAt = null
                    donation.recordedBy = null
                }
                else if(decision == DonationStatus.PENDING) throw DonationStatusMisassignmentException()
            }
        }
        return DonationResponse.convertFrom(donation)
    }

    // --- role: ADMIN --- //
}