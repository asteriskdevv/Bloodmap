package io.github.asteriskdevv.bloodmap.exceptions

class UserInvalidDecisionException() : RuntimeException() {
    override val message = "Provided decision is not valid. decision should be REJECTED or APPROVED."
}