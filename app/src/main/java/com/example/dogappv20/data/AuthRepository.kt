package com.example.dogappv20.data

import com.google.firebase.auth.FirebaseAuth
import dagger.Lazy
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class AuthRepository @Inject constructor(private val auth: Lazy<FirebaseAuth>) {
    suspend fun login(email: String, password: String) {
        auth.get().signInWithEmailAndPassword(email, password).await()
    }

    suspend fun register(email: String, password: String) {
        auth.get().createUserWithEmailAndPassword(email, password).await()
    }
}
