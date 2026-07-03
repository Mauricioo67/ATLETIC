package com.atleatas.proyecto.service;

import com.atleatas.proyecto.model.Entrenador;
import com.atleatas.proyecto.repository.EntrenadorRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;

public class EntrenadorService {
    private final EntrenadorRepository repository;

    public EntrenadorService(EntrenadorRepository repository) {
        this.repository = repository;
    }

    public void obtenerEntrenador(String id, FirestoreCallback<Entrenador> callback) {
        repository.getById(id, callback);
    }

    public void crearEntrenador(Entrenador entrenador, FirestoreCallback<Void> callback) {
        entrenador.setFechaCreacion(System.currentTimeMillis());
        repository.create(entrenador, callback);
    }
}
