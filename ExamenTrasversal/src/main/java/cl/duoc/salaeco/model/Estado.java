package cl.duoc.salaeco.model;

import java.util.ArrayList;
import java.util.List;

public class Estado {

    public static final Estado SOLICITADA = new Estado (1, "Solicitada");
    public static final Estado CONFIRMADA = new Estado (2, "Confirmada");
    public static final Estado REALIZADA = new  Estado (3, "Realizada");
    public static final Estado FACTURADA = new Estado (4, "Facturada");

    private final int id;
    private final String descripcion;

    private Estado(int id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }
    public int getId() {
        return id;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public static List<Estado> todos() {
        List<Estado> lista = new ArrayList<>();
        lista.add(SOLICITADA);
        lista.add(CONFIRMADA);
        lista.add(REALIZADA);
        lista.add(FACTURADA);
        return lista;
    }

    public static Estado desdeId(int id) {
        for (Estado e : todos()) {
            if (e.getId() == id) {
                return e;
            }
        }
        throw new IllegalArgumentException("No existe el estado con el id: " + id);
    }
    @Override
    public String toString() {
        return descripcion;
    }



}
