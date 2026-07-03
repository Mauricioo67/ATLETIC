package com.atleatas.proyecto.model;

import com.google.firebase.firestore.DocumentId;

import com.atleatas.proyecto.enums.EstadoLesion;
import com.atleatas.proyecto.enums.Gravedad;

public class Lesion {
    @DocumentId
    private String id;
    private String atletaId;
    private String entrenadorId;
    private String tipo;
    private String descripcion;
    private String fechaLesion;
    private String fechaRecuperacion;
    private Gravedad gravedad;
    private EstadoLesion estado;
    private String zonaCorporal;
    private String notas;
    private long fechaCreacion;

    public Lesion() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAtletaId() { return atletaId; }
    public void setAtletaId(String atletaId) { this.atletaId = atletaId; }

    public String getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(String entrenadorId) { this.entrenadorId = entrenadorId; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFechaLesion() { return fechaLesion; }
    public void setFechaLesion(String fechaLesion) { this.fechaLesion = fechaLesion; }

    public String getFechaRecuperacion() { return fechaRecuperacion; }
    public void setFechaRecuperacion(String fechaRecuperacion) { this.fechaRecuperacion = fechaRecuperacion; }

    public Gravedad getGravedad() { return gravedad; }
    public void setGravedad(Gravedad gravedad) { this.gravedad = gravedad; }

    public EstadoLesion getEstado() { return estado; }
    public void setEstado(EstadoLesion estado) { this.estado = estado; }

    public String getZonaCorporal() { return zonaCorporal; }
    public void setZonaCorporal(String zonaCorporal) { this.zonaCorporal = zonaCorporal; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public long getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(long fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}
