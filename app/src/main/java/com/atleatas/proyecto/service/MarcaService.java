package com.atleatas.proyecto.service;

import com.atleatas.proyecto.model.Marca;
import com.atleatas.proyecto.repository.MarcaRepository;
import com.atleatas.proyecto.utils.FirestoreCallback;

import java.util.List;

public class MarcaService {
    private final MarcaRepository repository;

    public MarcaService(MarcaRepository repository) {
        this.repository = repository;
    }

    public void crearMarca(Marca marca, FirestoreCallback<String> callback) {
        repository.create(marca, callback);
    }

    public void obtenerMarca(String id, FirestoreCallback<Marca> callback) {
        repository.getById(id, callback);
    }

    public void listarConFiltro(String atletaId, String entrenadorId,
                                FirestoreCallback<List<Marca>> callback) {
        if (atletaId != null) {
            repository.getByAtletaId(atletaId, callback);
        } else if (entrenadorId != null) {
            repository.getByEntrenadorId(entrenadorId, callback);
        } else {
            repository.getAll(callback);
        }
    }

    public void actualizarMarca(Marca marca, FirestoreCallback<Void> callback) {
        repository.update(marca, callback);
    }

    public void eliminarMarca(String id, FirestoreCallback<Void> callback) {
        repository.delete(id, callback);
    }
}
