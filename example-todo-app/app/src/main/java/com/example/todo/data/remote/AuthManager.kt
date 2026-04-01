package com.example.todo.data.remote

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Suppress("TooGenericExceptionCaught")
@Singleton
class AuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val auth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(context)

    /**
     * Ensures the user is signed in anonymously (as a fallback).
     */
    suspend fun getUserId(): String? {
        val currentUser = auth.currentUser
        if (currentUser != null) return currentUser.uid

        return try {
            val result = auth.signInAnonymously().await()
            result.user?.uid
        } catch (e: com.google.firebase.FirebaseException) {
            Log.e("AuthManager", "Firebase error during anonymous sign-in: ${e.message}", e)
            null
        } catch (e: Exception) {
            Log.e("AuthManager", "Unexpected error during anonymous sign-in: ${e.message}", e)
            null
        }
    }

    /**
     * Modern Google Sign-In using Credential Manager.
     */
    suspend fun signInWithGoogle(): Boolean {
        Log.d("AuthManager", "Starting Sign-In with Web Client ID: ${com.example.todo.BuildConfig.WEB_CLIENT_ID}")
        return try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(com.example.todo.BuildConfig.WEB_CLIENT_ID)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            Log.d("AuthManager", "Requesting credential...")
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            Log.d("AuthManager", "Received credential of type: ${credential.type}")

            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                Log.d("AuthManager", "Valid GoogleIdToken found. Parsing...")
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                
                Log.d("AuthManager", "Handoff to Firebase...")
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                
                // If user is already anonymous, we "link" the credential
                val currentUser = auth.currentUser
                if (currentUser != null && currentUser.isAnonymous) {
                    currentUser.linkWithCredential(firebaseCredential).await()
                    Log.d("AuthManager", "Anonymous account linked successfully.")
                } else {
                    auth.signInWithCredential(firebaseCredential).await()
                    Log.d("AuthManager", "Firebase Sign-In with credential successful.")
                }
                true
            } else {
                Log.e("AuthManager", "Unexpected credential type: ${credential.type}")
                false
            }
        } catch (e: androidx.credentials.exceptions.GetCredentialException) {
            Log.e("AuthManager", "Credential Manager failed: ${e.message}", e)
            false
        } catch (e: com.google.firebase.FirebaseException) {
            Log.e("AuthManager", "Firebase Sign-In error: ${e.message}", e)
            false
        } catch (e: Exception) {
            Log.e("AuthManager", "Unexpected error during Sign-In: ${e.message}", e)
            false
        }
    }

    suspend fun signOut() {
        auth.signOut()
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
    }

    fun isUserSignedIn(): Boolean = auth.currentUser != null
    fun isAnonymous(): Boolean = auth.currentUser?.isAnonymous == true
    fun getUserEmail(): String? = auth.currentUser?.email
}
