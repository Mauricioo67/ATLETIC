package com.atleatas.proyecto.utils;

import com.atleatas.proyecto.model.Entrenador;
import com.atleatas.proyecto.service.EntrenadorService;

public class CoachNameLoader {

    public interface CoachNameCallback {
        void onNombreObtenido(String nombre);
    }

    public static void cargarNombreEntrenador(EntrenadorService service, String entrenadorId,
                                              CoachNameCallback callback) {
        if (entrenadorId == null || entrenadorId.isEmpty()) return;
        service.obtenerEntrenador(entrenadorId, new FirestoreCallback<Entrenador>() {
            @Override
            public void onSuccess(Entrenador result) {
                if (result != null && result.getNombre() != null) {
                    callback.onNombreObtenido(result.getNombre());
                }
            }

            @Override
            public void onError(Exception e) {
                android.util.Log.w("CoachNameLoader", "Error loading coach name", e);
            }
        });
    }
}
