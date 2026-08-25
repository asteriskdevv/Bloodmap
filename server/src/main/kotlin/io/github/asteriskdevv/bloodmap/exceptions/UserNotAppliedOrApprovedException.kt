package io.github.asteriskdevv.bloodmap.exceptions

class UserNotAppliedOrApprovedException() : RuntimeException() {
    override val message = "User is not applied or already approved for Staff."
}