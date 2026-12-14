package cl.duoc.salaeco.model;

public class Grabacion extends Reserva implements GeneraArchivos {

    public static final String TIPO = "Grabacion";
    private static final double VALOR_HORA = 20000;
    private static final double VALOR_CANAl_EXTRA = 500;
    private static final double CANALES_INCLUIDOS = 8;

    private int horas;
    private int canales;

    public Grabacion(String id, String fecha, int horaInicio, String sala, Banda banda, int horas, int canales) {
        super(id, fecha, horaInicio, sala, banda);
        setHoras(horas);
        setCanales(canales);
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) {
        if (horas < 2 || horas > 12) {
            throw new IllegalArgumentException("Las horas de ensayos deben ser con las horas acordadas de 2 y 12");
        }
        this.horas = horas;
    }

    public int getCanales() {
        return canales;
    }

    public void setCanales(int canales) {
        if (canales < 1 || canales > 24) {
            throw new IllegalArgumentException("Los canales y microfonos deben ser de 1 y 24");
        }
        this.canales = canales;
    }


    @Override
    public String getCodigoTipo() {
        return "G";
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected double calcularCostoBase() {
        double hora = VALOR_HORA;
        if (canales > CANALES_INCLUIDOS) {
            int canalesExtras = (int) (canales - CANALES_INCLUIDOS);
            hora += canalesExtras * VALOR_CANAl_EXTRA;
        }
        return horas * hora;
    }

    @Override
    public String formatoEntrega() {
       if (canales > 8) {
           return "WAV multipista ";
       }
       return "WAV multipista";
    }
}
