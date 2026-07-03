package com.atleatas.proyecto.di;

import android.content.Context;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import com.atleatas.proyecto.repository.AtletaRepository;
import com.atleatas.proyecto.repository.EntrenadorRepository;
import com.atleatas.proyecto.repository.LesionRepository;
import com.atleatas.proyecto.repository.MarcaRepository;
import com.atleatas.proyecto.repository.ObservacionTecnicaRepository;
import com.atleatas.proyecto.repository.PlanEntrenamientoRepository;
import com.atleatas.proyecto.repository.SesionEntrenamientoRepository;
import com.atleatas.proyecto.repository.impl.AtletaRepositoryImpl;
import com.atleatas.proyecto.repository.impl.EntrenadorRepositoryImpl;
import com.atleatas.proyecto.repository.impl.LesionRepositoryImpl;
import com.atleatas.proyecto.repository.impl.MarcaRepositoryImpl;
import com.atleatas.proyecto.repository.impl.ObservacionTecnicaRepositoryImpl;
import com.atleatas.proyecto.repository.impl.PlanEntrenamientoRepositoryImpl;
import com.atleatas.proyecto.repository.impl.SesionEntrenamientoRepositoryImpl;
import com.atleatas.proyecto.service.AtletaService;
import com.atleatas.proyecto.service.AuthService;
import com.atleatas.proyecto.service.EntrenadorService;
import com.atleatas.proyecto.service.LesionService;
import com.atleatas.proyecto.service.MarcaService;
import com.atleatas.proyecto.service.ObservacionTecnicaService;
import com.atleatas.proyecto.service.PlanEntrenamientoService;
import com.atleatas.proyecto.service.SesionEntrenamientoService;
import com.atleatas.proyecto.utils.AuthManager;
import com.atleatas.proyecto.utils.CoachSessionManager;
import com.atleatas.proyecto.utils.CredentialStore;

public class AppContainer {
    public final CredentialStore credentialStore;
    public final AuthManager authManager;
    public final AuthService authService;
    public final EntrenadorService entrenadorService;
    public final AtletaService atletaService;
    public final PlanEntrenamientoService planService;
    public final SesionEntrenamientoService sesionService;
    public final MarcaService marcaService;
    public final ObservacionTecnicaService observacionService;
    public final LesionService lesionService;

    public AppContainer(Context context, FirebaseFirestore firestore) {
        FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        CredentialStore cs = new CredentialStore(context);
        CoachSessionManager sessionManager = new CoachSessionManager(cs);
        AuthManager am = new AuthManager(firebaseAuth, sessionManager);

        EntrenadorRepository entrenadorRepo = new EntrenadorRepositoryImpl(firestore);
        AtletaRepository atletaRepo = new AtletaRepositoryImpl(firestore);
        PlanEntrenamientoRepository planRepo = new PlanEntrenamientoRepositoryImpl(firestore);
        SesionEntrenamientoRepository sesionRepo = new SesionEntrenamientoRepositoryImpl(firestore);
        MarcaRepository marcaRepo = new MarcaRepositoryImpl(firestore);
        ObservacionTecnicaRepository observacionRepo = new ObservacionTecnicaRepositoryImpl(firestore);
        LesionRepository lesionRepo = new LesionRepositoryImpl(firestore);

        credentialStore = cs;
        authManager = am;
        authService = new AuthService(atletaRepo, am, firebaseAuth);
        entrenadorService = new EntrenadorService(entrenadorRepo);
        atletaService = new AtletaService(atletaRepo);
        planService = new PlanEntrenamientoService(planRepo);
        sesionService = new SesionEntrenamientoService(sesionRepo);
        marcaService = new MarcaService(marcaRepo);
        observacionService = new ObservacionTecnicaService(observacionRepo);
        lesionService = new LesionService(lesionRepo);
    }
}
