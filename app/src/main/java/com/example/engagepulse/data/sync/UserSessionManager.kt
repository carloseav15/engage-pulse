package com.example.engagepulse.data.sync

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserSessionManager
    @Inject
    constructor(
        private val auth: FirebaseAuth,
    ) {
        private val _uid = MutableStateFlow(auth.currentUser?.uid)
        val uidFlow: StateFlow<String?> = _uid.asStateFlow()

        private val listener =
            FirebaseAuth.AuthStateListener { firebaseAuth ->
                _uid.value = firebaseAuth.currentUser?.uid
            }

        init {
            auth.addAuthStateListener(listener)
        }

        suspend fun ensureSignedIn(): String {
            auth.currentUser?.uid?.let { return it }
            val result = auth.signInAnonymously().await()
            val uid = result.user?.uid
            if (uid.isNullOrBlank()) {
                throw IllegalStateException("Anonymous auth failed.")
            }
            return uid
        }
    }
