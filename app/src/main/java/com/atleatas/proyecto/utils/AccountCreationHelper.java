package com.atleatas.proyecto.utils;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.atleatas.proyecto.R;

public class AccountCreationHelper {

    private final AppCompatActivity activity;
    private final AuthManager authManager;

    public AccountCreationHelper(AppCompatActivity activity, AuthManager authManager) {
        this.activity = activity;
        this.authManager = authManager;
    }

    public void finalizarCreacion(String email) {
        authManager.sendPasswordReset(email, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(com.google.firebase.auth.FirebaseUser user) {
                mostrarDialogoExito(email, true);
            }

            @Override
            public void onError(Exception e) {
                mostrarDialogoExito(email, false);
            }
        });
    }

    private void mostrarDialogoExito(String email, boolean resetEnviado) {
        if (activity.isFinishing()) return;
        String mensaje = resetEnviado
                ? "Cuenta creada. Se ha enviado un correo a " + email +
                  " para que el atleta establezca su contraseña."
                : "Cuenta creada. El atleta debe iniciar sesión con el correo: " + email;

        new AlertDialog.Builder(activity)
                .setTitle(R.string.cuenta_creada)
                .setMessage(mensaje)
                .setPositiveButton("Entendido", (d, w) -> activity.finish())
                .setOnDismissListener(d -> activity.finish())
                .show();
    }
}
