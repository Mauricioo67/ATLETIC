package com.atleatas.proyecto.repository.impl;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import com.atleatas.proyecto.model.SesionEntrenamiento;
import com.atleatas.proyecto.repository.SesionEntrenamientoRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.FirestoreCollections;

import java.util.ArrayList;
import java.util.List;

public class SesionEntrenamientoRepositoryImpl implements SesionEntrenamientoRepository {
    private final CollectionReference collection;

    public SesionEntrenamientoRepositoryImpl() {
        this(FirebaseFirestore.getInstance());
    }

    public SesionEntrenamientoRepositoryImpl(FirebaseFirestore firestore) {
        this.collection = firestore.collection(FirestoreCollections.SESIONES);
    }

    @Override
    public void create(SesionEntrenamiento sesion, FirestoreCallback<String> callback) {
        collection.add(sesion)
                .addOnSuccessListener(doc -> callback.onSuccess(doc.getId()))
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getById(String id, FirestoreCallback<SesionEntrenamiento> callback) {
        collection.document(id).get()
                .addOnSuccessListener(doc -> {
                    SesionEntrenamiento sesion = doc.toObject(SesionEntrenamiento.class);
                    if (sesion != null) {
                        sesion.setId(doc.getId());
                    }
                    callback.onSuccess(sesion);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByPlanId(String planId, FirestoreCallback<List<SesionEntrenamiento>> callback) {
        collection.whereEqualTo("planId", planId).get()
                .addOnSuccessListener(query -> {
                    List<SesionEntrenamiento> sesiones = new ArrayList<>();
                    for (var doc : query) {
                        SesionEntrenamiento s = doc.toObject(SesionEntrenamiento.class);
                        if (s != null) {
                            s.setId(doc.getId());
                            sesiones.add(s);
                        }
                    }
                    callback.onSuccess(sesiones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByAtletaId(String atletaId, FirestoreCallback<List<SesionEntrenamiento>> callback) {
        collection.whereEqualTo("atletaId", atletaId).get()
                .addOnSuccessListener(query -> {
                    List<SesionEntrenamiento> sesiones = new ArrayList<>();
                    for (var doc : query) {
                        SesionEntrenamiento s = doc.toObject(SesionEntrenamiento.class);
                        if (s != null) {
                            s.setId(doc.getId());
                            sesiones.add(s);
                        }
                    }
                    callback.onSuccess(sesiones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<SesionEntrenamiento>> callback) {
        collection.whereEqualTo("entrenadorId", entrenadorId).get()
                .addOnSuccessListener(query -> {
                    List<SesionEntrenamiento> sesiones = new ArrayList<>();
                    for (var doc : query) {
                        SesionEntrenamiento s = doc.toObject(SesionEntrenamiento.class);
                        if (s != null) {
                            s.setId(doc.getId());
                            sesiones.add(s);
                        }
                    }
                    callback.onSuccess(sesiones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getAll(FirestoreCallback<List<SesionEntrenamiento>> callback) {
        collection.get()
                .addOnSuccessListener(query -> {
                    List<SesionEntrenamiento> sesiones = new ArrayList<>();
                    for (var doc : query) {
                        SesionEntrenamiento s = doc.toObject(SesionEntrenamiento.class);
                        if (s != null) {
                            s.setId(doc.getId());
                            sesiones.add(s);
                        }
                    }
                    callback.onSuccess(sesiones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void update(SesionEntrenamiento sesion, FirestoreCallback<Void> callback) {
        collection.document(sesion.getId()).set(sesion, SetOptions.merge())
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void delete(String id, FirestoreCallback<Void> callback) {
        collection.document(id).delete()
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onError);
    }
}
