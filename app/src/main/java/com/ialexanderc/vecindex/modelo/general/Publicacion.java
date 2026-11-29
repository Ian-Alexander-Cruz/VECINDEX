package com.ialexanderc.vecindex.modelo.general;

import com.ialexanderc.vecindex.modelo.utilidades.inicioHab.ItemsInicioHab;

public class Publicacion implements ItemsInicioHab {
    private int idPublicacion;
    private int idComunidad;
    private String titulo;
    private String descripcion;
    private String imagen;
    private String fechaCreacion;

    public Publicacion() { }
    public Publicacion(int idComunidad, String titulo, String descripcion, String imagen, String fechaCreacion) {
        this.idComunidad = idComunidad;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.imagen = imagen;
        this.fechaCreacion = fechaCreacion;
    }
    @Override
    public int getTipoItem() {
        return PUBLICACIONES;
    }

    public int getIdPublicacion() {
        return idPublicacion;
    }

    public void setIdPublicacion(int idPublicacion) {
        this.idPublicacion = idPublicacion;
    }

    public int getIdComunidad() {
        return idComunidad;
    }

    public void setIdComunidad(int idComunidad) {
        this.idComunidad = idComunidad;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}