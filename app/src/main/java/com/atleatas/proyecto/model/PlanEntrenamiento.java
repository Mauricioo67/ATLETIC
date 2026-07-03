package com.atleatas.proyecto.model;

import com.google.firebase.firestore.DocumentId;

import com.atleatas.proyecto.enums.Etapa;

public class PlanEntrenamiento {
    @DocumentId
    private String id;
    private String atletaId;
    private String nombre;
    private String descripcion;
    private Etapa etapa;
    private String fechaInicio;
    private String fechaFin;
    private String entrenadorId;
    private boolean activo;

    public PlanEntrenamiento() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAtletaId() { return atletaId; }
    public void setAtletaId(String atletaId) { this.atletaId = atletaId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Etapa getEtapa() { return etapa; }
    public void setEtapa(Etapa etapa) { this.etapa = etapa; }

    public String getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(String fechaInicio) { this.fechaInicio = fechaInicio; }

    public String getFechaFin() { return fechaFin; }
    public void setFechaFin(String fechaFin) { this.fechaFin = fechaFin; }

    public String getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(String entrenadorId) { this.entrenadorId = entrenadorId; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
