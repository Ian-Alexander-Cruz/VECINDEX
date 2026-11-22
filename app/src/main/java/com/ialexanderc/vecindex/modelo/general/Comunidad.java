package com.ialexanderc.vecindex.modelo.general;

import android.os.Parcel;
import android.os.Parcelable;
import android.view.View;
import android.widget.TextView;

import com.ialexanderc.vecindex.R;
import com.ialexanderc.vecindex.modelo.utilidades.ItemLista;

import java.util.function.Consumer;

/**
 * Comunidad tal como la devuelve el API (GET /api/comunidad y el perfil del
 * representante).
 *
 * "integrantes" es el texto ya formateado para la tarjeta ("12 de 50
 * integrantes"); "integrantesNumero" guarda el conteo real que manda el API.
 */
public class Comunidad implements ItemLista, Parcelable {

    private int idComunidad;
    private String nombre;
    private String descripcion;
    private String integrantes;
    private Integer integrantesNumero;
    private String ubicacion;
    private String foto;

    /** NORMAL, PENDIENTE, SUSPENDIDO, ELIMINADO o RECHAZADO. */
    private String estado;

    private Integer maximoHabitantes;
    private String fechaSolicitud;
    private String fechaRevision;

    // Qué hacer al tocar la tarjeta. No viaja en el Parcel: una función no se
    // puede guardar ahí.
    private final Consumer<Comunidad> alAbrir;

    /** Constructor corto, para las pantallas que solo pintan datos de ejemplo. */
    public Comunidad(String nombre, String descripcion, String integrantes) {
        this(0, nombre, descripcion, integrantes, null, null);
    }

    /** Constructor completo: el que se usa con los datos que manda el API. */
    public Comunidad(int idComunidad, String nombre, String descripcion,
                     String integrantes, String ubicacion, Consumer<Comunidad> alAbrir) {
        this.idComunidad = idComunidad;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.integrantes = integrantes;
        this.ubicacion = ubicacion;
        this.alAbrir = alAbrir;
    }

    protected Comunidad(Parcel in) {
        idComunidad = in.readInt();
        nombre = in.readString();
        descripcion = in.readString();
        integrantes = in.readString();
        integrantesNumero = leerEntero(in);
        ubicacion = in.readString();
        foto = in.readString();
        estado = in.readString();
        maximoHabitantes = leerEntero(in);
        fechaSolicitud = in.readString();
        fechaRevision = in.readString();
        // Una función no se puede reconstruir desde el Parcel: quien reciba
        // esta comunidad tendrá que volver a decidir qué hacer al tocarla.
        alAbrir = null;
    }

    public int getIdComunidad() {
        return idComunidad;
    }

    public void setIdComunidad(int idComunidad) {
        this.idComunidad = idComunidad;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getIntegrantes() {
        return integrantes;
    }

    public void setIntegrantes(String integrantes) {
        this.integrantes = integrantes;
    }

    public Integer getIntegrantesNumero() {
        return integrantesNumero;
    }

    public void setIntegrantesNumero(Integer integrantesNumero) {
        this.integrantesNumero = integrantesNumero;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getMaximoHabitantes() {
        return maximoHabitantes;
    }

    public void setMaximoHabitantes(Integer maximoHabitantes) {
        this.maximoHabitantes = maximoHabitantes;
    }

    public String getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(String fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(String fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    @Override
    public int layout() {
        return R.layout.item_comunidad;
    }

    @Override
    public void enlazar(View v) {
        ((TextView) v.findViewById(R.id.txt_com_nombre)).setText(nombre);
        ((TextView) v.findViewById(R.id.txt_com_desc)).setText(descripcion);
        ((TextView) v.findViewById(R.id.txt_com_integrantes)).setText(integrantes);

        // El RecyclerView reutiliza las tarjetas, así que si esta comunidad no
        // tiene nada que hacer al tocarla hay que quitar el clic que le quedó
        // de la tarjeta anterior. Si no, se abriría el detalle equivocado.
        if (alAbrir != null) {
            v.setOnClickListener(x -> alAbrir.accept(this));
        } else {
            v.setOnClickListener(null);
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(idComunidad);
        dest.writeString(nombre);
        dest.writeString(descripcion);
        dest.writeString(integrantes);
        dest.writeInt(integrantesNumero == null ? -1 : integrantesNumero);
        dest.writeString(ubicacion);
        dest.writeString(foto);
        dest.writeString(estado);
        dest.writeInt(maximoHabitantes == null ? -1 : maximoHabitantes);
        dest.writeString(fechaSolicitud);
        dest.writeString(fechaRevision);
    }

    private static Integer leerEntero(Parcel in) {
        int valor = in.readInt();
        return valor < 0 ? null : valor;
    }

    public static final Parcelable.Creator<Comunidad> CREATOR = new Parcelable.Creator<Comunidad>() {
        @Override
        public Comunidad createFromParcel(Parcel in) {
            return new Comunidad(in);
        }

        @Override
        public Comunidad[] newArray(int size) {
            return new Comunidad[size];
        }
    };
}
