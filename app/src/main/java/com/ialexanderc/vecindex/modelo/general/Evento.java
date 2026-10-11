package com.ialexanderc.vecindex.modelo.general;

public class Evento {
    private final int id;
    private final String titulo, tipo, descripcion, fecha;
    private final boolean tieneChat;

    public Evento(int id, String titulo, String tipo, String descripcion, String fecha, boolean tieneChat) {
        this.id = id;
        this.titulo = titulo;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.tieneChat = tieneChat;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public String getFecha() { return fecha; }
    public boolean isTieneChat() { return tieneChat; }
}