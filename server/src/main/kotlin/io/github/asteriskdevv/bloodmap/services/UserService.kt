package io.github.asteriskdevv.bloodmap.services

import org.springframework.security.oauth2.jwt.Jwt
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.StaffApplication
import io.github.asteriskdevv.bloodmap.exceptions.MarkerNotFoundException
import io.github.asteriskdevv.bloodmap.exceptions.UserAlreadyAppliedOrApprovedException
import io.github.asteriskdevv.bloodmap.exceptions.UserAlreadyAssignedException
import io.github.asteriskdevv.bloodmap.exceptions.UserNameRequiredException
import io.github.asteriskdevv.bloodmap.exceptions.UserNotAssignedException
import io.github.asteriskdevv.bloodmap.helpers.RoleChecker
import io.github.asteriskdevv.bloodmap.repositories.MarkerRepository
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.springframework.transaction.annotation.Transactional
import org.springframework.stereotype.Service

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository,
    private val markerRepository: MarkerRepository,
    private val roleChecker: RoleChecker
) {
    // --- role: ANYONE --- //
    @Transactional(readOnly = false)
    fun getMe(jwt: Jwt) : UserResponse {
        val user = userRepository.findByFirebaseUidAndDeletedAtIsNull(requireNotNull(jwt.subject))
        val name = jwt.getClaimAsString("name") ?: throw UserNameRequiredException()
        if(user == null) return UserResponse.convertFrom(userRepository.save(
                User(firebaseUid = requireNotNull(jwt.subject), name = name)))
        else {
            if(user.name != name) user.name = name
            return UserResponse.convertFrom(user)
        }
    }

    // --- role: USER --- //
    @Transactional(readOnly = false)
    fun setStaffApplication(jwt: Jwt) : UserResponse {
        val user = roleChecker.requireUser(jwt)

        if(user.staffApplication != StaffApplication.PENDING) user.staffApplication = StaffApplication.PENDING
        else throw UserAlreadyAppliedOrApprovedException()
        return UserResponse.convertFrom(user)
    }

    // --- role: STAFF --- //
    @Transactional(readOnly = false)
    fun putAssignedMarker(jwt: Jwt, markerId: Long) : UserResponse {
        val user = roleChecker.requireStaff(jwt)

        val marker = markerRepository.findByIdAndDeletedAtIsNull(markerId) ?: throw MarkerNotFoundException(markerId)
        if(user.assignedMarker == null) user.assignedMarker = marker
        else throw UserAlreadyAssignedException()
        return UserResponse.convertFrom(user)
    }

    @Transactional(readOnly = false)
    fun deleteAssignedMarker(jwt: Jwt, markerId: Long) : UserResponse {
        val user = roleChecker.requireStaff(jwt)

        val marker = markerRepository.findByIdAndDeletedAtIsNull(markerId) ?: throw MarkerNotFoundException(markerId)
        if(user.assignedMarker != null) user.assignedMarker = null
        else throw UserNotAssignedException()
        return UserResponse.convertFrom(user)
    }

    // --- role: ADMIN --- //
}
