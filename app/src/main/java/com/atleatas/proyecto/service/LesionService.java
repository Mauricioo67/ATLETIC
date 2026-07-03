package com.atleatas.proyecto.service;

import com.atleatas.proyecto.model.Lesion;
import com.atleatas.proyecto.repository.LesionRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class LesionService {
    private final LesionRepository repository;

    public LesionService(LesionRepository repository) {
        this.repository = repository;
    }

    public void crearLesion(Lesion lesion, FirestoreCallback<String> callback) {
        repository.create(lesion, callback);
    }

    public void obtenerLesion(String id, FirestoreCallback<Lesion> callback) {
        repository.getById(id, callback);
    }

    public void listarConFiltro(String atletaId, String entrenadorId,
                                FirestoreCallback<List<Lesion>> callback) {
        if (atletaId != null) {
            repository.getByAtletaId(atletaId, callback);
        } else if (entrenadorId != null) {
            repository.getByEntrenadorId(entrenadorId, callback);
        } else {
            repository.getAll(callback);
        }
    }

    public void actualizarLesion(Lesion lesion, FirestoreCallback<Void> callback) {
        repository.update(lesion, callback);
    }

    public void eliminarLesion(String id, FirestoreCallback<Void> callback) {
        repository.delete(id, callback);
    }
}
