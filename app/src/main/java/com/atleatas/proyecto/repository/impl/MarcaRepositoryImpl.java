package com.atleatas.proyecto.repository.impl;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import com.atleatas.proyecto.model.Marca;
import com.atleatas.proyecto.repository.MarcaRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.FirestoreCollections;

import java.util.ArrayList;
import java.util.List;

public class MarcaRepositoryImpl implements MarcaRepository {
    private final CollectionReference collection;

    public MarcaRepositoryImpl() {
        this(FirebaseFirestore.getInstance());
    }

    public MarcaRepositoryImpl(FirebaseFirestore firestore) {
        this.collection = firestore.collection(FirestoreCollections.MARCAS);
    }

    @Override
    public void create(Marca marca, FirestoreCallback<String> callback) {
        collection.add(marca)
                .addOnSuccessListener(doc -> callback.onSuccess(doc.getId()))
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getById(String id, FirestoreCallback<Marca> callback) {
        collection.document(id).get()
                .addOnSuccessListener(doc -> {
                    Marca marca = doc.toObject(Marca.class);
                    if (marca != null) {
                        marca.setId(doc.getId());
                    }
                    callback.onSuccess(marca);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByAtletaId(String atletaId, FirestoreCallback<List<Marca>> callback) {
        collection.whereEqualTo("atletaId", atletaId).get()
                .addOnSuccessListener(query -> {
                    List<Marca> marcas = new ArrayList<>();
                    for (var doc : query) {
                        Marca m = doc.toObject(Marca.class);
                        if (m != null) {
                            m.setId(doc.getId());
                            marcas.add(m);
                        }
                    }
                    callback.onSuccess(marcas);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Marca>> callback) {
        collection.whereEqualTo("entrenadorId", entrenadorId).get()
                .addOnSuccessListener(query -> {
                    List<Marca> marcas = new ArrayList<>();
                    for (var doc : query) {
                        Marca m = doc.toObject(Marca.class);
                        if (m != null) {
                            m.setId(doc.getId());
                            marcas.add(m);
                        }
                    }
                    callback.onSuccess(marcas);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getAll(FirestoreCallback<List<Marca>> callback) {
        collection.get()
                .addOnSuccessListener(query -> {
                    List<Marca> marcas = new ArrayList<>();
                    for (var doc : query) {
                        Marca m = doc.toObject(Marca.class);
                        if (m != null) {
                            m.setId(doc.getId());
                            marcas.add(m);
                        }
                    }
                    callback.onSuccess(marcas);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void update(Marca marca, FirestoreCallback<Void> callback) {
        collection.document(marca.getId()).set(marca, SetOptions.merge())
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
