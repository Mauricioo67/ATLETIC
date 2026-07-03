package com.atleatas.proyecto.repository;

import com.atleatas.proyecto.model.Marca;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public interface MarcaRepository {
    void create(Marca marca, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<Marca> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<Marca>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Marca>> callback);
    void getAll(FirestoreCallback<List<Marca>> callback);
    void update(Marca marca, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
