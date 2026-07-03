package com.atleatas.proyecto.repository;

import com.atleatas.proyecto.model.Entrenador;
import com.atleatas.proyecto.utils.FirestoreCallback;

public interface EntrenadorRepository {
    void getById(String id, FirestoreCallback<Entrenador> callback);
    void create(Entrenador entrenador, FirestoreCallback<Void> callback);
}
