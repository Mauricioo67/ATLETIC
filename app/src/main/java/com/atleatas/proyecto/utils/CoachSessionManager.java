package com.atleatas.proyecto.utils;

import com.google.firebase.auth.FirebaseAuth;

public class CoachSessionManager {
    private final CredentialStore credentialStore;

    public CoachSessionManager(CredentialStore credentialStore) {
        this.credentialStore = credentialStore;
    }

    public void cacheCoachCredentials(String email, String password) {
        credentialStore.guardar(email, password);
    }

    public void limpiarCredenciales() {
        credentialStore.limpiar();
    }

    public void reAuthAsCoach(FirebaseAuth firebaseAuth, AuthManager.AuthCallback callback) {
        String email = credentialStore.getEmail();
        String password = credentialStore.getPassword();
        if (email == null || password == null) {
            callback.onError(new Exception("No cached coach credentials. Please login again."));
            return;
        }
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(callback::onError);
    }
}
