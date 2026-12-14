package cl.duoc.salaeco.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public abstract class Reserva {

    public static final int HORA_INICIO = 9;
    public static final int HORA_FINAL = 22;
    public static final int HORA_RECARGA = 20;
    public static final double HORA_RECARGA_NOCHE = 0.10;

    private final String id;
    private String fecha;
    private int horaInicio;
    private String sala;
    private Estado estado;
    private Banda banda;

    protected Reserva(String id, String fecha, int horaInicio, String sala, Banda banda) {
        if (id == null || !id.matches("SE[EGM]-\\d{4}")) {
            throw new IllegalArgumentException("No se repite el digito y no se puede modificar y el formato debe ser SEG-0031");
        }
        this.id = id;
        setFecha(fecha);
        setHoraInicio(horaInicio);
        setSala(sala);
        setBanda(banda);
        this.estado = Estado.SOLICITADA;
    }

    public String getId() {
        return id;

    }

    public String getFecha() {
        return fecha;

    }

    public void setFecha(String fecha) {
        if (fecha == null || !fecha.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Se debe indicar la fecha correctamente 2026-12-11");
        }
        try {
            LocalDate.parse(fecha);
        }catch(DateTimeParseException e){
            throw new IllegalArgumentException("la fecha no es valida");
        }
        this.fecha = fecha;

    }
    public int getHoraInicio() {
        return horaInicio;

    }
    public void setHoraInicio(int horaInicio) {
        if (horaInicio < HORA_INICIO || horaInicio > HORA_FINAL) {
            throw new IllegalArgumentException("La hora de inicio no debe pasarse debe ser entre 9 y 22");
        }
        this.horaInicio = horaInicio;

    }
    public String getSala() {
        return sala;

    }
    public void setSala(String sala) {
        if (sala == null || !sala.matches("[ABC]")) {
            throw new IllegalArgumentException("La salas deben ser solo A, B o C ");
        }
        this.sala = sala;

    }
    public Estado getEstado() {
        return estado;
    }
    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Se debe indicar que estado tiene");
        }
        this.estado = estado;
    }
    public Banda getBanda() {
        return banda;
    }
    public void setBanda(Banda banda){
        if (banda == null) {
            throw new IllegalArgumentException("se debe identificar si es Banda o Artista");
        }
        this.banda = banda;
    }
    public abstract String getCodigoTipo();

    public abstract String getTipo();

    protected abstract double calcularCostoBase();

    public double calcularCosto() {
        double costo = calcularCostoBase();
        if (horaInicio >= HORA_RECARGA) {
            costo += costo * HORA_RECARGA_NOCHE;
        }
        return costo;
    }





}
