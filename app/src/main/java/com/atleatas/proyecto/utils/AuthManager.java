package com.atleatas.proyecto.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthManager {
    private final FirebaseAuth auth;
    private final CoachSessionManager sessionManager;

    public AuthManager(FirebaseAuth firebaseAuth, CoachSessionManager sessionManager) {
        this.auth = firebaseAuth;
        this.sessionManager = sessionManager;
    }

    public String getCurrentUserId() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public String getCurrentUserEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public void login(String email, String password, AuthCallback callback) {
        sessionManager.cacheCoachCredentials(email, password);
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(callback::onError);
    }

    public void register(String email, String password, AuthCallback callback) {
        sessionManager.cacheCoachCredentials(email, password);
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(callback::onError);
    }

    public void createUser(String email, String password, AuthCallback callback) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> callback.onSuccess(result.getUser()))
                .addOnFailureListener(callback::onError);
    }

    public void logout() {
        sessionManager.limpiarCredenciales();
        auth.signOut();
    }

    public void sendPasswordReset(String email, AuthCallback callback) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> callback.onSuccess(auth.getCurrentUser()))
                .addOnFailureListener(callback::onError);
    }

    public void updateEmail(String newEmail, AuthCallback callback) {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            user.updateEmail(newEmail)
                    .addOnSuccessListener(v -> callback.onSuccess(user))
                    .addOnFailureListener(callback::onError);
        } else {
            callback.onError(new Exception("No user logged in"));
        }
    }

    public CoachSessionManager getSessionManager() {
        return sessionManager;
    }

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onError(Exception e);
    }
}
