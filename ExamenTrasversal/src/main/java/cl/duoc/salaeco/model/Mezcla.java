package cl.duoc.salaeco.model;

public class Mezcla extends Reserva implements GeneraArchivos {

    public static final String TIPO = "Mezcla";
    private static final double VALOR_CANCION = 45000;
    private static final double VALOR_CANCION_MASTERIZACION = 15000;

    private int canciones;
    private boolean Mesterizada;

    public Mezcla(String id, String fecha, int horaInicio, String sala, Banda banda, int canciones, boolean Mesterizada)  {
        super(id,fecha, horaInicio, sala, banda);
        setcanciones(canciones);
        this.Mesterizada = Mesterizada;
    }

    public int getCanciones() {
        return canciones;
    }

    public void setcanciones(int hora) {
        if (hora < 1 || hora > 15) {
            throw new IllegalArgumentException("Las canciones deben corresponder de 1 y 15");
        }
        this.canciones = canciones;
    }

    public boolean getCanacionMesterizada() {
        return Mesterizada;
    }

    public void setCanacionMesterizada(boolean canacionMesterizada) {
        this.Mesterizada = canacionMesterizada;
    }


    @Override
    public String formatoEntrega() {
        if (Mesterizada) {
            return "WAV 24 bits";
        }
        return "WAV 24 bits sin masterizada";
    }

    @Override
    public String getCodigoTipo() {
        return "M";
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected double calcularCostoBase() {
        double cancion = VALOR_CANCION;
        if (Mesterizada) {
            cancion += VALOR_CANCION_MASTERIZACION;
        }
        return canciones * cancion;
    }
}
