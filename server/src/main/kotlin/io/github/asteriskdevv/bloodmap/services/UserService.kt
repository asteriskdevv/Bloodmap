package io.github.asteriskdevv.bloodmap.services

import io.github.asteriskdevv.bloodmap.dto.AssignedMarkerRequest
import io.github.asteriskdevv.bloodmap.dto.DonationResponse
import org.springframework.security.oauth2.jwt.Jwt
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.dto.UserUpdateRequest
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.exceptions.MarkerNotFoundException
import io.github.asteriskdevv.bloodmap.exceptions.UserAlreadyAppliedOrApprovedException
import io.github.asteriskdevv.bloodmap.exceptions.UserAlreadyAssignedException
import io.github.asteriskdevv.bloodmap.exceptions.UserAlreadyStaffORAdminException
import io.github.asteriskdevv.bloodmap.exceptions.UserInvalidDecisionException
import io.github.asteriskdevv.bloodmap.exceptions.UserNameRequiredException
import io.github.asteriskdevv.bloodmap.exceptions.UserNotAppliedOrApprovedException
import io.github.asteriskdevv.bloodmap.exceptions.UserNotAssignedException
import io.github.asteriskdevv.bloodmap.exceptions.UserNotFoundException
import io.github.asteriskdevv.bloodmap.helpers.RoleChecker
import io.github.asteriskdevv.bloodmap.repositories.DonationRepository
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.transaction.annotation.Transactional
import org.springframework.stereotype.Service

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository,
    private val markerRepository: MarkerRepository,
    private val donationRepository: DonationRepository,
    private val roleChecker: RoleChecker,
    @Value($$"${admin_email:}") private val adminEmail: String
) {
    // --- role: ANYONE --- //
    @Transactional(readOnly = false)
    fun getMe(jwt: Jwt) : UserResponse {
        val user = userRepository.findByFirebaseUidAndDeletedAtIsNull(requireNotNull(jwt.subject))
        val name = jwt.getClaimAsString("name") ?: throw UserNameRequiredException()
        if(user == null) {
            if(adminEmail.isBlank()) {
                return UserResponse.convertFrom(
                    userRepository.save(
                        User(
                            firebaseUid = requireNotNull(jwt.subject),
                            name = name
                        )
                    )
                )
            } else {
                return UserResponse.convertFrom(
                    userRepository.save(
                        User(
                            firebaseUid = requireNotNull(jwt.subject),
                            name = name,
                            role = if(jwt.getClaim<String>("email") == adminEmail) Role.ADMIN else Role.USER
                        )
                    )
                )
            }
        }
        else {
            if(user.name != name) user.name = name
            return UserResponse.convertFrom(user)
        }
    }

    fun getMeDonations(jwt: Jwt) : List<DonationResponse> {
        val user = roleChecker.requireAnyone(jwt)
        val donations = donationRepository.findAllByDonorOrderByScheduledAtAsc(user)

        return donations.map { donation -> DonationResponse.convertFrom(donation) }
    }

    // --- role: USER --- //
    @Transactional(readOnly = false)
    fun postStaffApplication(jwt: Jwt) {
        val user = roleChecker.requireUser(jwt)

        if(user.staffApplication != StaffApplication.PENDING) user.staffApplication = StaffApplication.PENDING
        else throw UserAlreadyAppliedOrApprovedException()
    }

    // --- role: STAFF --- //
    @Transactional(readOnly = false)
    fun putAssignedMarker(jwt: Jwt, assignedMarkerRequest: AssignedMarkerRequest) {
        val user = roleChecker.requireStaff(jwt)

        val marker = markerRepository.findByIdAndDeletedAtIsNull(assignedMarkerRequest.markerId) ?:
        throw MarkerNotFoundException(assignedMarkerRequest.markerId)
        if(user.assignedMarker == null) user.assignedMarker = marker
        else throw UserAlreadyAssignedException()
    }

    @Transactional(readOnly = false)
    fun deleteAssignedMarker(jwt: Jwt) {
        val user = roleChecker.requireStaff(jwt)

        if(user.assignedMarker != null) user.assignedMarker = null
        else throw UserNotAssignedException()
    }

    // --- role: ADMIN --- //
    fun getStaffApplications(jwt: Jwt, staffApplication: StaffApplication) : List<UserResponse> {
        roleChecker.requireAdmin(jwt)

        val users = userRepository.findAllByStaffApplicationAndDeletedAtIsNull(staffApplication)
        return users.map { user -> UserResponse.convertFrom(user) }
    }

    @Transactional(readOnly = false)
    fun patchStaffApplication(jwt: Jwt, id: Long, userUpdateRequest: UserUpdateRequest) {
        roleChecker.requireAdmin(jwt)

        val user = userRepository.findByIdAndDeletedAtIsNull(id) ?: throw UserNotFoundException()
        val decision = userUpdateRequest.applicationDecision
        if(decision != StaffApplication.PENDING) {
            if(user.staffApplication == StaffApplication.PENDING) {
                if(user.role == Role.USER) {
                    user.staffApplication = decision
                    if(decision == StaffApplication.APPROVED) user.role = Role.STAFF
                }
                else throw UserAlreadyStaffORAdminException()
            }
            else throw UserNotAppliedOrApprovedException()
        }
        else throw UserInvalidDecisionException()
    }
}
