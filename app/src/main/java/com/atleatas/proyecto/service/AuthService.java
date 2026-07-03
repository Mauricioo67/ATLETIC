package com.atleatas.proyecto.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.repository.AtletaRepository;
import com.atleatas.proyecto.utils.AuthManager;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class AuthService {
    private final AtletaRepository atletaRepository;
    private final AuthManager authManager;
    private final FirebaseAuth firebaseAuth;

    public AuthService(AtletaRepository atletaRepository, AuthManager authManager, FirebaseAuth firebaseAuth) {
        this.atletaRepository = atletaRepository;
        this.authManager = authManager;
        this.firebaseAuth = firebaseAuth;
    }

    public void crearAtletaConAuth(Atleta atleta, String email, String password,
                                   FirestoreCallback<String> callback) {
        authManager.createUser(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser authUser) {
                String uid = authUser.getUid();
                atleta.setId(uid);
                atleta.setEmail(email);
                atleta.setFechaCreacion(System.currentTimeMillis());
                atletaRepository.createWithId(atleta, new FirestoreCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        authManager.getSessionManager().reAuthAsCoach(firebaseAuth, new AuthManager.AuthCallback() {
                            @Override
                            public void onSuccess(FirebaseUser user) {
                                callback.onSuccess(uid);
                            }

                            @Override
                            public void onError(Exception e) {
                                callback.onError(new Exception(
                                        "Atleta creado pero no se pudo re-autenticar como entrenador. Vuelve a iniciar sesión."));
                            }
                        });
                    }

                    @Override
                    public void onError(Exception e) {
                        authUser.delete()
                                .addOnSuccessListener(v -> callback.onError(e))
                                .addOnFailureListener(e2 -> callback.onError(
                                        new Exception("Firestore: " + e.getMessage()
                                                + " | Cleanup: " + e2.getMessage())));
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                callback.onError(e);
            }
        });
    }
}
