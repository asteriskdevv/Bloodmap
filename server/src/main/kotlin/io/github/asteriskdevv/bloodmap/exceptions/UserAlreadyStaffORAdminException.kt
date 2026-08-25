package io.github.asteriskdevv.bloodmap.exceptions

class UserAlreadyStaffORAdminException() : RuntimeException() {
    override val message = "User is already Staff or Admin."
}