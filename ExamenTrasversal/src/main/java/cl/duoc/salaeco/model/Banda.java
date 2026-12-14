package cl.duoc.salaeco.model;

public class Banda {

    private int id;
    private String nombreArtistico;
    private String nombreContacto;
    private String telefono;

    public Banda(int id, String nombreArtistico, String nombreContacto, String telefono) {
        this.id = id;
        setNombreArtistico(nombreArtistico);
        setNombreContacto(nombreContacto);
        setTelefono(telefono);
    }
    public Banda(String nombreArtistico, String nombreContacto, String telefono) {
        this(0,nombreArtistico,nombreContacto,telefono);
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNombreArtistico() {
        return nombreArtistico;
    }
    public void setNombreArtistico(String nombreArtistico) {
        if(nombreArtistico == null ||  nombreArtistico.isBlank()) {
            throw new IllegalArgumentException("El nombre artistico no puede estar vacio");
        }
        this.nombreArtistico = nombreArtistico.trim();
    }
    public String getNombreContacto() {
        return nombreContacto;
    }
    public void setNombreContacto(String nombreContacto) {
        if(nombreContacto == null ||  nombreContacto.isBlank()) {
            throw new IllegalArgumentException("El nombre contacto no puede estar vacio");
        }
        this.nombreContacto = nombreContacto.trim();
    }
    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        if(telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El telefono no tiene que pasarse de nueve o sera nulo ");
        }
        this.telefono = telefono.trim();
    }
    @Override
    public String toString() {
        return nombreArtistico + " (" + telefono + ")";
    }
}

