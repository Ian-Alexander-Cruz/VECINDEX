package com.ialexanderc.vecindex.modelo.utilidades.inicioHab;

public interface ItemsInicioHab {
    int PUBLICACIONES = 0;
    int ENCUESTAS = 1;
    int PETICIONES = 2;
    int COMUNIDAD = 3;
    int getTipoItem();
    String getFecha();

    static String fechaCorta(String fecha){
        if(fecha == null || fecha.length() < 10) return "";
        String[] partes = fecha.substring(0, 10).split("-");
        if(partes.length < 3) return fecha;
        return partes[2] + "/" + partes[1] + "/" + partes[0];
    }
}
