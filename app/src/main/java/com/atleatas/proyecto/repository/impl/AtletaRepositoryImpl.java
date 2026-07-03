package com.atleatas.proyecto.repository.impl;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import com.atleatas.proyecto.enums.Categoria;
import com.atleatas.proyecto.enums.Nivel;
import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.repository.AtletaRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.FirestoreCollections;

import java.util.ArrayList;
import java.util.List;

public class AtletaRepositoryImpl implements AtletaRepository {
    private final CollectionReference collection;

    public AtletaRepositoryImpl() {
        this(FirebaseFirestore.getInstance());
    }

    public AtletaRepositoryImpl(FirebaseFirestore firestore) {
        this.collection = firestore.collection(FirestoreCollections.ATLETAS);
    }

    @Override
    public void create(Atleta atleta, FirestoreCallback<String> callback) {
        collection.add(atleta)
                .addOnSuccessListener(doc -> callback.onSuccess(doc.getId()))
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getById(String id, FirestoreCallback<Atleta> callback) {
        collection.document(id).get()
                .addOnSuccessListener(doc -> {
                    Atleta atleta = doc.toObject(Atleta.class);
                    if (atleta != null) {
                        atleta.setId(doc.getId());
                    }
                    callback.onSuccess(atleta);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getAll(FirestoreCallback<List<Atleta>> callback) {
        collection.get()
                .addOnSuccessListener(query -> {
                    List<Atleta> atletas = new ArrayList<>();
                    for (var doc : query) {
                        Atleta a = doc.toObject(Atleta.class);
                        if (a != null) {
                            a.setId(doc.getId());
                            atletas.add(a);
                        }
                    }
                    callback.onSuccess(atletas);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void update(Atleta atleta, FirestoreCallback<Void> callback) {
        collection.document(atleta.getId()).set(atleta, SetOptions.merge())
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void delete(String id, FirestoreCallback<Void> callback) {
        collection.document(id).delete()
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByCategoria(Categoria categoria, FirestoreCallback<List<Atleta>> callback) {
        collection.whereEqualTo("categoria", categoria).get()
                .addOnSuccessListener(query -> {
                    List<Atleta> atletas = new ArrayList<>();
                    for (var doc : query) {
                        Atleta a = doc.toObject(Atleta.class);
                        if (a != null) {
                            a.setId(doc.getId());
                            atletas.add(a);
                        }
                    }
                    callback.onSuccess(atletas);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByNivel(Nivel nivel, FirestoreCallback<List<Atleta>> callback) {
        collection.whereEqualTo("nivel", nivel).get()
                .addOnSuccessListener(query -> {
                    List<Atleta> atletas = new ArrayList<>();
                    for (var doc : query) {
                        Atleta a = doc.toObject(Atleta.class);
                        if (a != null) {
                            a.setId(doc.getId());
                            atletas.add(a);
                        }
                    }
                    callback.onSuccess(atletas);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void createWithId(Atleta atleta, FirestoreCallback<Void> callback) {
        collection.document(atleta.getId()).set(atleta)
                .addOnSuccessListener(callback::onSuccess)
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Atleta>> callback) {
        collection.whereEqualTo("entrenadorId", entrenadorId).get()
                .addOnSuccessListener(query -> {
                    List<Atleta> atletas = new ArrayList<>();
                    for (var doc : query) {
                        Atleta a = doc.toObject(Atleta.class);
                        if (a != null) {
                            a.setId(doc.getId());
                            atletas.add(a);
                        }
                    }
                    callback.onSuccess(atletas);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void searchByNombre(String query, FirestoreCallback<List<Atleta>> callback) {
        collection.orderBy("nombre").startAt(query).endAt(query + "\uf8ff").get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Atleta> atletas = new ArrayList<>();
                    for (var doc : querySnapshot) {
                        Atleta a = doc.toObject(Atleta.class);
                        if (a != null) {
                            a.setId(doc.getId());
                            atletas.add(a);
                        }
                    }
                    callback.onSuccess(atletas);
                })
                .addOnFailureListener(callback::onError);
    }
}
