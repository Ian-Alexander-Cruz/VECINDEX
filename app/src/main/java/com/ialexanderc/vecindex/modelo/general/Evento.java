package com.ialexanderc.vecindex.modelo.general;

public class Evento {

    private int idEvento;
    private int idComunidad;
    private int idTipoEvento;
    private String titulo;
    private String descripcion;
    private String fechaEvento;
    private String fechaCreacion;


    public Evento() {
    }

    public Evento(int idComunidad, int idTipoEvento, String titulo, String descripcion, String fechaEvento) {
        this.idComunidad = idComunidad;
        this.idTipoEvento = idTipoEvento;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaEvento = fechaEvento;
    }

    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }

    public int getIdComunidad() { return idComunidad; }
    public void setIdComunidad(int idComunidad) { this.idComunidad = idComunidad; }

    public int getIdTipoEvento() { return idTipoEvento; }
    public void setIdTipoEvento(int idTipoEvento) { this.idTipoEvento = idTipoEvento; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getFechaEvento() { return fechaEvento; }
    public void setFechaEvento(String fechaEvento) { this.fechaEvento = fechaEvento; }

    public String getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(String fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}