package io.github.asteriskdevv.bloodmap.helpers

import android.util.Patterns

fun String.isValidEmailFormat() : Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.isLongerThanMinimumLength() : Boolean {
    return (this.length >= 6)
}

class Extensions {
}