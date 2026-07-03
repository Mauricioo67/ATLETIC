package com.atleatas.proyecto.repository;

import com.atleatas.proyecto.model.PlanEntrenamiento;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public interface PlanEntrenamientoRepository {
    void create(PlanEntrenamiento plan, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<PlanEntrenamiento> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<PlanEntrenamiento>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<PlanEntrenamiento>> callback);
    void getAll(FirestoreCallback<List<PlanEntrenamiento>> callback);
    void update(PlanEntrenamiento plan, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
