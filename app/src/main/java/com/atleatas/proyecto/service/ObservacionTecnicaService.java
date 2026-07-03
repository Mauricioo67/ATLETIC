package com.atleatas.proyecto.service;

import com.atleatas.proyecto.model.ObservacionTecnica;
import com.atleatas.proyecto.repository.ObservacionTecnicaRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class ObservacionTecnicaService {
    private final ObservacionTecnicaRepository repository;

    public ObservacionTecnicaService(ObservacionTecnicaRepository repository) {
        this.repository = repository;
    }

    public void crearObservacion(ObservacionTecnica observacion, FirestoreCallback<String> callback) {
        repository.create(observacion, callback);
    }

    public void obtenerObservacion(String id, FirestoreCallback<ObservacionTecnica> callback) {
        repository.getById(id, callback);
    }

    public void listarConFiltro(String atletaId, String entrenadorId,
                                FirestoreCallback<List<ObservacionTecnica>> callback) {
        if (atletaId != null) {
            repository.getByAtletaId(atletaId, callback);
        } else if (entrenadorId != null) {
            repository.getByEntrenadorId(entrenadorId, callback);
        } else {
            repository.getAll(callback);
        }
    }

    public void actualizarObservacion(ObservacionTecnica observacion, FirestoreCallback<Void> callback) {
        repository.update(observacion, callback);
    }

    public void eliminarObservacion(String id, FirestoreCallback<Void> callback) {
        repository.delete(id, callback);
    }
}
