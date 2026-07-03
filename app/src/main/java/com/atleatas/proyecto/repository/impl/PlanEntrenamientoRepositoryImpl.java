package com.atleatas.proyecto.repository.impl;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import com.atleatas.proyecto.model.PlanEntrenamiento;
import com.atleatas.proyecto.repository.PlanEntrenamientoRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;
import com.atleatas.proyecto.utils.FirestoreCollections;

import java.util.ArrayList;
import java.util.List;

public class PlanEntrenamientoRepositoryImpl implements PlanEntrenamientoRepository {
    private final CollectionReference collection;

    public PlanEntrenamientoRepositoryImpl() {
        this(FirebaseFirestore.getInstance());
    }

    public PlanEntrenamientoRepositoryImpl(FirebaseFirestore firestore) {
        this.collection = firestore.collection(FirestoreCollections.PLANES);
    }

    @Override
    public void create(PlanEntrenamiento plan, FirestoreCallback<String> callback) {
        collection.add(plan)
                .addOnSuccessListener(doc -> callback.onSuccess(doc.getId()))
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getById(String id, FirestoreCallback<PlanEntrenamiento> callback) {
        collection.document(id).get()
                .addOnSuccessListener(doc -> {
                    PlanEntrenamiento plan = doc.toObject(PlanEntrenamiento.class);
                    if (plan != null) {
                        plan.setId(doc.getId());
                    }
                    callback.onSuccess(plan);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByAtletaId(String atletaId, FirestoreCallback<List<PlanEntrenamiento>> callback) {
        collection.whereEqualTo("atletaId", atletaId).get()
                .addOnSuccessListener(query -> {
                    List<PlanEntrenamiento> planes = new ArrayList<>();
                    for (var doc : query) {
                        PlanEntrenamiento p = doc.toObject(PlanEntrenamiento.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            planes.add(p);
                        }
                    }
                    callback.onSuccess(planes);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<PlanEntrenamiento>> callback) {
        collection.whereEqualTo("entrenadorId", entrenadorId).get()
                .addOnSuccessListener(query -> {
                    List<PlanEntrenamiento> planes = new ArrayList<>();
                    for (var doc : query) {
                        PlanEntrenamiento p = doc.toObject(PlanEntrenamiento.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            planes.add(p);
                        }
                    }
                    callback.onSuccess(planes);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void getAll(FirestoreCallback<List<PlanEntrenamiento>> callback) {
        collection.get()
                .addOnSuccessListener(query -> {
                    List<PlanEntrenamiento> planes = new ArrayList<>();
                    for (var doc : query) {
                        PlanEntrenamiento p = doc.toObject(PlanEntrenamiento.class);
                        if (p != null) {
                            p.setId(doc.getId());
                            planes.add(p);
                        }
                    }
                    callback.onSuccess(planes);
                })
                .addOnFailureListener(callback::onError);
    }

    @Override
    public void update(PlanEntrenamiento plan, FirestoreCallback<Void> callback) {
        collection.document(plan.getId()).set(plan, SetOptions.merge())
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
