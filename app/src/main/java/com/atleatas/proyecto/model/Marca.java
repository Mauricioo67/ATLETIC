package com.atleatas.proyecto.model;

import com.google.firebase.firestore.DocumentId;

import com.atleatas.proyecto.enums.TipoMarca;

public class Marca {
    @DocumentId
    private String id;
    private String atletaId;
    private String prueba;
    private String marca;
    private String fecha;
    private TipoMarca tipo;
    private String ubicacion;
    private double ubicacionLatitud;
    private double ubicacionLongitud;
    private String entrenadorId;
    private String notas;

    public Marca() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAtletaId() { return atletaId; }
    public void setAtletaId(String atletaId) { this.atletaId = atletaId; }

    public String getPrueba() { return prueba; }
    public void setPrueba(String prueba) { this.prueba = prueba; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public TipoMarca getTipo() { return tipo; }
    public void setTipo(TipoMarca tipo) { this.tipo = tipo; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public double getUbicacionLatitud() { return ubicacionLatitud; }
    public void setUbicacionLatitud(double ubicacionLatitud) { this.ubicacionLatitud = ubicacionLatitud; }

    public double getUbicacionLongitud() { return ubicacionLongitud; }
    public void setUbicacionLongitud(double ubicacionLongitud) { this.ubicacionLongitud = ubicacionLongitud; }

    public String getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(String entrenadorId) { this.entrenadorId = entrenadorId; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }
}
