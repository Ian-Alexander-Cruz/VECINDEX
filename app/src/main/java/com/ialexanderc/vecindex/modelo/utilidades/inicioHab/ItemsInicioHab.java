package com.ialexanderc.vecindex.modelo.utilidades.inicioHab;

public interface ItemsInicioHab {
    int PUBLICACIONES = 0;
    int ENCUESTAS = 1;
    int PETICIONES = 2;

    int getTipoItem();
    String getTitulo();
}
