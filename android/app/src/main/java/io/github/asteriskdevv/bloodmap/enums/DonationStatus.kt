package io.github.asteriskdevv.bloodmap.enums

enum class DonationStatus(
    val label: String
) {
    PENDING("Pending"),
    CANCELLED("Cancelled"),
    NOT_SHOWN("No show"),
    DONE("Done")
}