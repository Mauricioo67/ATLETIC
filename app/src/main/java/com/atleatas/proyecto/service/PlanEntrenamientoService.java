package com.atleatas.proyecto.service;

import com.atleatas.proyecto.model.PlanEntrenamiento;
import com.atleatas.proyecto.repository.PlanEntrenamientoRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class PlanEntrenamientoService {
    private final PlanEntrenamientoRepository repository;

    public PlanEntrenamientoService(PlanEntrenamientoRepository repository) {
        this.repository = repository;
    }

    public void crearPlan(PlanEntrenamiento plan, FirestoreCallback<String> callback) {
        repository.create(plan, callback);
    }

    public void obtenerPlan(String id, FirestoreCallback<PlanEntrenamiento> callback) {
        repository.getById(id, callback);
    }

    public void listarConFiltro(String atletaId, String entrenadorId,
                                FirestoreCallback<List<PlanEntrenamiento>> callback) {
        if (atletaId != null) {
            repository.getByAtletaId(atletaId, callback);
        } else if (entrenadorId != null) {
            repository.getByEntrenadorId(entrenadorId, callback);
        } else {
            repository.getAll(callback);
        }
    }

    public void actualizarPlan(PlanEntrenamiento plan, FirestoreCallback<Void> callback) {
        repository.update(plan, callback);
    }

    public void eliminarPlan(String id, FirestoreCallback<Void> callback) {
        repository.delete(id, callback);
    }
}
