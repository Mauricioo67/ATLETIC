package com.atleatas.proyecto.service;

import com.atleatas.proyecto.model.SesionEntrenamiento;
import com.atleatas.proyecto.repository.SesionEntrenamientoRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class SesionEntrenamientoService {
    private final SesionEntrenamientoRepository repository;

    public SesionEntrenamientoService(SesionEntrenamientoRepository repository) {
        this.repository = repository;
    }

    public void crearSesion(SesionEntrenamiento sesion, FirestoreCallback<String> callback) {
        repository.create(sesion, callback);
    }

    public void obtenerSesion(String id, FirestoreCallback<SesionEntrenamiento> callback) {
        repository.getById(id, callback);
    }

    public void listarConFiltro(String atletaId, String entrenadorId,
                                FirestoreCallback<List<SesionEntrenamiento>> callback) {
        if (atletaId != null) {
            repository.getByAtletaId(atletaId, callback);
        } else if (entrenadorId != null) {
            repository.getByEntrenadorId(entrenadorId, callback);
        } else {
            repository.getAll(callback);
        }
    }

    public void actualizarSesion(SesionEntrenamiento sesion, FirestoreCallback<Void> callback) {
        repository.update(sesion, callback);
    }

    public void eliminarSesion(String id, FirestoreCallback<Void> callback) {
        repository.delete(id, callback);
    }
}
