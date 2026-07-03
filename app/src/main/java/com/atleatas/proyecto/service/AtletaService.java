package com.atleatas.proyecto.service;

import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.repository.AtletaRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class AtletaService {
    private final AtletaRepository repository;

    public AtletaService(AtletaRepository repository) {
        this.repository = repository;
    }

    public void crearAtleta(Atleta atleta, FirestoreCallback<String> callback) {
        atleta.setFechaCreacion(System.currentTimeMillis());
        repository.create(atleta, callback);
    }

    public void obtenerAtleta(String id, FirestoreCallback<Atleta> callback) {
        repository.getById(id, callback);
    }

    public void actualizarAtleta(Atleta atleta, FirestoreCallback<Void> callback) {
        repository.update(atleta, callback);
    }

    public void eliminarAtleta(String id, FirestoreCallback<Void> callback) {
        repository.delete(id, callback);
    }

    public void listarConFiltro(String entrenadorId, FirestoreCallback<List<Atleta>> callback) {
        if (entrenadorId != null) {
            repository.getByEntrenadorId(entrenadorId, callback);
        } else {
            repository.getAll(callback);
        }
    }
}
