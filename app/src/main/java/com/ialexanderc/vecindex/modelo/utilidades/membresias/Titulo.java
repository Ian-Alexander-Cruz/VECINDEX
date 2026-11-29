package com.ialexanderc.vecindex.modelo.utilidades.membresias;

public class Titulo implements ItemInicio{
    private String texto;

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    @Override
    public int gettipoItem() {
        return TIPO_TITULO;
    }
}
