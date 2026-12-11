package io.github.asteriskdevv.bloodmap.helpers

import android.util.Patterns

fun String.isValidEmailFormat() : Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.isLongerThanMinimumLength() : Boolean {
    return (this.length >= 6)
}

fun Double.isValidLatitude() : Boolean {
    return (this >= -90 && this <= 90)
}

fun Double.isValidLongitude() : Boolean {
    return (this >= -180 && this <= 180)
}

fun String.isExceedingLimit(limit: Int) : Boolean {
    return (this.length > limit)
}