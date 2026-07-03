package com.atleatas.proyecto.repository;

import com.atleatas.proyecto.model.ObservacionTecnica;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public interface ObservacionTecnicaRepository {
    void create(ObservacionTecnica observacion, FirestoreCallback<String> callback);
    void getById(String id, FirestoreCallback<ObservacionTecnica> callback);
    void getByAtletaId(String atletaId, FirestoreCallback<List<ObservacionTecnica>> callback);
    void getBySesionId(String sesionId, FirestoreCallback<List<ObservacionTecnica>> callback);
    void getByEntrenadorId(String entrenadorId, FirestoreCallback<List<ObservacionTecnica>> callback);
    void getAll(FirestoreCallback<List<ObservacionTecnica>> callback);
    void update(ObservacionTecnica observacion, FirestoreCallback<Void> callback);
    void delete(String id, FirestoreCallback<Void> callback);
}
