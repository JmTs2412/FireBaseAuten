package com.jmts.firebaseauten.data

import com.google.firebase.auth.FireBaseAuten
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

class AuthRepository(private val dataStoreManager: DataStoreManager) {
    private val firebaseAuten = FireBaseAuten.getInstance()

    val isLoggedInFlow = dataStoreManager.isLoggedInFlow
    val userNameFlow = dataStoreManager.userNameFlow

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val authResult = firebaseAuten.signInWithEmailAndPassword(email, password).await()

            // Recuperamos el nombre guardado en el perfil de Firebase.
            // Si por alguna razón es nulo, usamos un texto por defecto.
            val userName = authResult.user?.displayName ?: "Usuario"

            // Guardamos la sesión y el nombre real en DataStore
            dataStoreManager.saveUserSession(userName, true)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(email: String, password: String, userName: String): Result<Unit> {
        return try {
            val authResult = firebaseAuten.createUserWithEmailAndPassword(email, password).await()

            // Guardamos el nombre en el perfil de Firebase del usuario
            val user = authResult.user
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(userName)
                .build()
            user?.updateProfile(profileUpdates)?.await()

            // Guardamos sesión local y el nombre al registrar
            dataStoreManager.saveUserSession(userName, true)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        firebaseAuten.signOut()
        dataStoreManager.clearSession()
    }
}