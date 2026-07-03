package com.atleatas.proyecto.model;

import com.google.firebase.firestore.DocumentId;

public class Entrenador {
    @DocumentId
    private String id;
    private String nombre;
    private String email;
    private long fechaCreacion;

    public Entrenador() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public long getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(long fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
