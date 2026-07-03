package com.atleatas.proyecto.repository.impl;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import com.atleatas.proyecto.model.ObservacionTecnica;
import com.atleatas.proyecto.repository.ObservacionTecnicaRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.FirestoreCollections;

import java.util.ArrayList;
import java.util.List;

public class ObservacionTecnicaRepositoryImpl implements ObservacionTecnicaRepository {
    private final CollectionReference collection;

    public ObservacionTecnicaRepositoryImpl() {
        this(FirebaseFirestore.getInstance());
    }

    public ObservacionTecnicaRepositoryImpl(FirebaseFirestore firestore) {
        this.collection = firestore.collection(FirestoreCollections.OBSERVACIONES);
    }

    @Override
    public void create(ObservacionTecnica observacion, FirestoreCallback<String> callback) {
        collection.add(observacion)
                .addOnSuccessListener(doc -> callback.onSuccess(doc.getId()))
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getById(String id, FirestoreCallback<ObservacionTecnica> callback) {
        collection.document(id).get()
                .addOnSuccessListener(doc -> {
                    ObservacionTecnica obs = doc.toObject(ObservacionTecnica.class);
                    if (obs != null) {
                        obs.setId(doc.getId());
                    }
                    callback.onSuccess(obs);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByAtletaId(String atletaId, FirestoreCallback<List<ObservacionTecnica>> callback) {
        collection.whereEqualTo("atletaId", atletaId).get()
                .addOnSuccessListener(query -> {
                    List<ObservacionTecnica> observaciones = new ArrayList<>();
                    for (var doc : query) {
                        ObservacionTecnica o = doc.toObject(ObservacionTecnica.class);
                        if (o != null) {
                            o.setId(doc.getId());
                            observaciones.add(o);
                        }
                    }
                    callback.onSuccess(observaciones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getBySesionId(String sesionId, FirestoreCallback<List<ObservacionTecnica>> callback) {
        collection.whereEqualTo("sesionId", sesionId).get()
                .addOnSuccessListener(query -> {
                    List<ObservacionTecnica> observaciones = new ArrayList<>();
                    for (var doc : query) {
                        ObservacionTecnica o = doc.toObject(ObservacionTecnica.class);
                        if (o != null) {
                            o.setId(doc.getId());
                            observaciones.add(o);
                        }
                    }
                    callback.onSuccess(observaciones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<ObservacionTecnica>> callback) {
        collection.whereEqualTo("entrenadorId", entrenadorId).get()
                .addOnSuccessListener(query -> {
                    List<ObservacionTecnica> observaciones = new ArrayList<>();
                    for (var doc : query) {
                        ObservacionTecnica o = doc.toObject(ObservacionTecnica.class);
                        if (o != null) {
                            o.setId(doc.getId());
                            observaciones.add(o);
                        }
                    }
                    callback.onSuccess(observaciones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getAll(FirestoreCallback<List<ObservacionTecnica>> callback) {
        collection.get()
                .addOnSuccessListener(query -> {
                    List<ObservacionTecnica> observaciones = new ArrayList<>();
                    for (var doc : query) {
                        ObservacionTecnica o = doc.toObject(ObservacionTecnica.class);
                        if (o != null) {
                            o.setId(doc.getId());
                            observaciones.add(o);
                        }
                    }
                    callback.onSuccess(observaciones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void update(ObservacionTecnica observacion, FirestoreCallback<Void> callback) {
        collection.document(observacion.getId()).set(observacion, SetOptions.merge())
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
