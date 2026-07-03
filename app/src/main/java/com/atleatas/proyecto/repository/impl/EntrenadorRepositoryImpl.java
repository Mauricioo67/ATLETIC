package com.atleatas.proyecto.repository.impl;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import com.atleatas.proyecto.model.Entrenador;
import com.atleatas.proyecto.repository.EntrenadorRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.FirestoreCollections;

public class EntrenadorRepositoryImpl implements EntrenadorRepository {
    private final CollectionReference collection;

    public EntrenadorRepositoryImpl() {
        this(FirebaseFirestore.getInstance());
    }

    public EntrenadorRepositoryImpl(FirebaseFirestore firestore) {
        this.collection = firestore.collection(FirestoreCollections.ENTRENADORES);
    }

    @Override
    public void getById(String id, FirestoreCallback<Entrenador> callback) {
        collection.document(id).get()
                .addOnSuccessListener(doc -> {
                    Entrenador e = doc.toObject(Entrenador.class);
                    if (e != null) e.setId(doc.getId());
                    callback.onSuccess(e);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void create(Entrenador entrenador, FirestoreCallback<Void> callback) {
        collection.document(entrenador.getId()).set(entrenador)
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onError);
    }
}
