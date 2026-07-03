package com.atleatas.proyecto.model;

import com.google.firebase.firestore.DocumentId;

public class ObservacionTecnica {
    @DocumentId
    private String id;
    private String atletaId;
    private String sesionId;
    private String fecha;
    private String aspecto;
    private String observacion;
    private String entrenadorId;
    private String recomendacion;

    public ObservacionTecnica() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAtletaId() { return atletaId; }
    public void setAtletaId(String atletaId) { this.atletaId = atletaId; }

    public String getSesionId() { return sesionId; }
    public void setSesionId(String sesionId) { this.sesionId = sesionId; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getAspecto() { return aspecto; }
    public void setAspecto(String aspecto) { this.aspecto = aspecto; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public String getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(String entrenadorId) { this.entrenadorId = entrenadorId; }

    public String getRecomendacion() { return recomendacion; }
    public void setRecomendacion(String recomendacion) { this.recomendacion = recomendacion; }
}
