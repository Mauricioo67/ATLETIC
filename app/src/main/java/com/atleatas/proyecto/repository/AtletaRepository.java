package com.atleatas.proyecto.repository;

import com.atleatas.proyecto.enums.Categoria;
import com.atleatas.proyecto.enums.Nivel;
import com.atleatas.proyecto.model.Atleta;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public interface AtletaRepository {
    void create(Atleta atleta, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<Atleta> callback);
    void getAll(FirestoreCallback<List<Atleta>> callback);
    void update(Atleta atleta, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
    void getByCategoria(Categoria categoria, FirestoreCallback<List<Atleta>> callback);
    void getByNivel(Nivel nivel, FirestoreCallback<List<Atleta>> callback);
    void searchByNombre(String query, FirestoreCallback<List<Atleta>> callback);
    void createWithId(Atleta atleta, FirestoreCallback<Void> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<Atleta>> callback);
}
