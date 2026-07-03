package com.atleatas.proyecto.repository;

import com.atleatas.proyecto.model.SesionEntrenamiento;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public interface SesionEntrenamientoRepository {
    void create(SesionEntrenamiento sesion, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<SesionEntrenamiento> callback);
    void getByPlanId(String planId, FirestoreCallback<List<SesionEntrenamiento>> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<SesionEntrenamiento>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<SesionEntrenamiento>> callback);
    void getAll(FirestoreCallback<List<SesionEntrenamiento>> callback);
    void update(SesionEntrenamiento sesion, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
