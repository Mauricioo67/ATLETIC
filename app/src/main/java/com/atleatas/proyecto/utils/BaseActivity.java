package com.atleatas.proyecto.utils;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.atleatas.proyecto.ProyectoApplication;
import com.atleatas.proyecto.di.AppContainer;
import com.atleatas.proyecto.utils.AuthManager;
import com.google.android.material.appbar.MaterialToolbar;

public abstract class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            MaterialToolbar toolbar = findViewById(com.atleatas.proyecto.R.id.toolbar);
            if (toolbar != null) {
                toolbar.setPadding(0, top, 0, 0);
            }
            v.setPadding(0, 0, 0,
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom);
            return insets;
        });
    }

    protected AppContainer getContainer() {
        return ((ProyectoApplication) getApplication()).getContainer();
    }

    protected AuthManager getAuthManager() {
        return getContainer().authManager;
    }
}
