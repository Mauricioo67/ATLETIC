package com.atleatas.proyecto.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import com.atleatas.proyecto.model.Entrenador;
import com.atleatas.proyecto.service.EntrenadorService;

public class DefaultAccountInitializer {

    public static void crearSiNoExiste(FirebaseAuth firebaseAuth, FirebaseFirestore firestore,
                                        AuthManager authManager, EntrenadorService entrenadorService) {

        if (firebaseAuth.getCurrentUser() != null) return;

        String email = "admin@atletismo.com";
        String password = "admin123";

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    authManager.getSessionManager().cacheCoachCredentials(email, password);
                    String uid = authResult.getUser().getUid();
                    Entrenador admin = new Entrenador();
                    admin.setId(uid);
                    admin.setNombre("Admin");
                    admin.setEmail(email);
                    admin.setFechaCreacion(System.currentTimeMillis());
                    entrenadorService.crearEntrenador(admin, new FirestoreCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) { }

                        @Override
                        public void onError(Exception e) {
                            android.util.Log.e("DefaultAccount",
                                    "Error al crear entrenador admin", e);
                            authResult.getUser().delete();
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    if (e.getMessage() != null && e.getMessage().contains("EMAIL_EXISTS")) {
                        // La cuenta ya existe — primer inicio ya completado
                    } else {
                        android.util.Log.e("DefaultAccount",
                                "Error al verificar/crear cuenta admin", e);
                    }
                });
    }
}
