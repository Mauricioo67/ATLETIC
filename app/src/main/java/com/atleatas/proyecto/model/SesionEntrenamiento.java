package com.atleatas.proyecto.model;

import com.google.firebase.firestore.DocumentId;

public class SesionEntrenamiento {
    @DocumentId
    private String id;
    private String planId;
    private String atletaId;
    private String fecha;
    private int duracionMinutos;
    private String descripcion;
    private boolean completada;
    private String entrenadorId;
    private String notas;
    private String direccion;
    private double ubicacionLatitud;
    private double ubicacionLongitud;

    public SesionEntrenamiento() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }

    public String getAtletaId() { return atletaId; }
    public void setAtletaId(String atletaId) { this.atletaId = atletaId; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public boolean isCompletada() { return completada; }
    public void setCompletada(boolean completada) { this.completada = completada; }

    public String getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(String entrenadorId) { this.entrenadorId = entrenadorId; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public double getUbicacionLatitud() { return ubicacionLatitud; }
    public void setUbicacionLatitud(double ubicacionLatitud) { this.ubicacionLatitud = ubicacionLatitud; }

    public double getUbicacionLongitud() { return ubicacionLongitud; }
    public void setUbicacionLongitud(double ubicacionLongitud) { this.ubicacionLongitud = ubicacionLongitud; }
}
