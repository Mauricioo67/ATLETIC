package com.atleatas.proyecto.repository;

import com.atleatas.proyecto.model.Lesion;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public interface LesionRepository {
    void create(Lesion lesion, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<Lesion> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<Lesion>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Lesion>> callback);
    void getAll(FirestoreCallback<List<Lesion>> callback);
    void update(Lesion lesion, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
