package io.github.asteriskdevv.bloodmap

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

class AuthRepository @Inject constructor() {
    fun loginFirebase(email: String, pw: String) {

    }

    fun registerFirebase(email: String, pw: String, name: String) {

    }
}