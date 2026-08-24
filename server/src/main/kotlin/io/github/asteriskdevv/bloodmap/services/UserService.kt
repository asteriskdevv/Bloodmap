package io.github.asteriskdevv.bloodmap.services

import org.springframework.security.oauth2.jwt.Jwt
import io.github.asteriskdevv.bloodmap.dto.UserResponse
import io.github.asteriskdevv.bloodmap.entities.User
import io.github.asteriskdevv.bloodmap.exceptions.UserNameRequiredException
import io.github.asteriskdevv.bloodmap.repositories.UserRepository
import org.springframework.transaction.annotation.Transactional
import org.springframework.stereotype.Service

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository
) {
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
}
