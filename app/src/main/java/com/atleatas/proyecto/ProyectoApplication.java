package com.atleatas.proyecto;

import android.app.Application;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import com.atleatas.proyecto.di.AppContainer;
import com.atleatas.proyecto.utils.DefaultAccountInitializer;

public class ProyectoApplication extends Application {
    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        container = new AppContainer(this, firestore);
        DefaultAccountInitializer.crearSiNoExiste(
                FirebaseAuth.getInstance(), firestore,
                container.authManager, container.entrenadorService);
    }

    public AppContainer getContainer() {
        return container;
    }
}
