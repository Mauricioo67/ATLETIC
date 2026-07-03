package com.atleatas.proyecto.repository.impl;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import com.atleatas.proyecto.model.Lesion;
import com.atleatas.proyecto.repository.LesionRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.FirestoreCollections;

import java.util.ArrayList;
import java.util.List;

public class LesionRepositoryImpl implements LesionRepository {
    private final CollectionReference collection;

    public LesionRepositoryImpl() {
        this(FirebaseFirestore.getInstance());
    }

    public LesionRepositoryImpl(FirebaseFirestore firestore) {
        this.collection = firestore.collection(FirestoreCollections.LESIONES);
    }

    @Override
    public void create(Lesion lesion, FirestoreCallback<String> callback) {
        collection.add(lesion)
                .addOnSuccessListener(doc -> callback.onSuccess(doc.getId()))
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getById(String id, FirestoreCallback<Lesion> callback) {
        collection.document(id).get()
                .addOnSuccessListener(doc -> {
                    Lesion lesion = doc.toObject(Lesion.class);
                    if (lesion != null) {
                        lesion.setId(doc.getId());
                    }
                    callback.onSuccess(lesion);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByAtletaId(String atletaId, FirestoreCallback<List<Lesion>> callback) {
        collection.whereEqualTo("atletaId", atletaId).get()
                .addOnSuccessListener(query -> {
                    List<Lesion> lesiones = new ArrayList<>();
                    for (var doc : query) {
                        Lesion l = doc.toObject(Lesion.class);
                        if (l != null) {
                            l.setId(doc.getId());
                            lesiones.add(l);
                        }
                    }
                    callback.onSuccess(lesiones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Lesion>> callback) {
        collection.whereEqualTo("entrenadorId", entrenadorId).get()
                .addOnSuccessListener(query -> {
                    List<Lesion> lesiones = new ArrayList<>();
                    for (var doc : query) {
                        Lesion l = doc.toObject(Lesion.class);
                        if (l != null) {
                            l.setId(doc.getId());
                            lesiones.add(l);
                        }
                    }
                    callback.onSuccess(lesiones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getAll(FirestoreCallback<List<Lesion>> callback) {
        collection.get()
                .addOnSuccessListener(query -> {
                    List<Lesion> lesiones = new ArrayList<>();
                    for (var doc : query) {
                        Lesion l = doc.toObject(Lesion.class);
                        if (l != null) {
                            l.setId(doc.getId());
                            lesiones.add(l);
                        }
                    }
                    callback.onSuccess(lesiones);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void update(Lesion lesion, FirestoreCallback<Void> callback) {
        collection.document(lesion.getId()).set(lesion, SetOptions.merge())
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
