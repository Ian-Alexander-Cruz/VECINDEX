package com.ialexanderc.vecindex.modelo.general;

public class OpcionEncuesta {
    private int id_opcion;
    private String opcion;
    private int total_votos;

    public OpcionEncuesta() {
    }

    public OpcionEncuesta(int id_opcion, String opcion, int total_votos) {
        this.id_opcion = id_opcion;
        this.opcion = opcion;
        this.total_votos = total_votos;
    }

    public int getId_opcion() { return id_opcion; }
    public String getOpcion() { return opcion; }
    public int getTotal_votos() { return total_votos; }
}
