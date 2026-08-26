package io.github.asteriskdevv.bloodmap.helpers

import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.enums.Role
import io.github.asteriskdevv.bloodmap.exceptions.UserIncorrectRoleException
import io.github.asteriskdevv.bloodmap.exceptions.UserNotFoundException
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component

@Component
class RoleChecker(
    private val userRepository: UserRepository
) {
    fun requireAdmin(jwt: Jwt) : User {
        val user = userRepository.findByFirebaseUidAndDeletedAtIsNull(requireNotNull(jwt.subject))
        if(user == null) throw UserNotFoundException()
        if(user.role != Role.ADMIN) throw UserIncorrectRoleException(user.role, Role.ADMIN)
        else return user
    }

    fun requireStaff(jwt: Jwt) : User {
        val user = userRepository.findByFirebaseUidAndDeletedAtIsNull(requireNotNull(jwt.subject))
        if(user == null) throw UserNotFoundException()
        if(user.role != Role.STAFF) throw UserIncorrectRoleException(user.role, Role.STAFF)
        else return user
    }

    fun requireUser(jwt: Jwt) : User {
        val user = userRepository.findByFirebaseUidAndDeletedAtIsNull(requireNotNull(jwt.subject))
        if(user == null) throw UserNotFoundException()
        if(user.role != Role.USER) throw UserIncorrectRoleException(user.role, Role.USER)
        else return user
    }

    fun requireAnyone(jwt: Jwt) : User {
        val user = userRepository.findByFirebaseUidAndDeletedAtIsNull(requireNotNull(jwt.subject))
        if(user == null) throw UserNotFoundException()
        else return user
    }
}