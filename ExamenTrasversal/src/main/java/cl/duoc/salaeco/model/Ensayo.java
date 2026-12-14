package cl.duoc.salaeco.model;

public class Ensayo extends Reserva {

    public static final String TIPO = "Ensayo";
    private static final double VALOR_HORA = 8000;
    private static final double VALOR_HORA_BACKLINE = 3000;

    private int horas;
    private boolean backlinecompleto;

    public Ensayo(String id, String fecha, int horaInicio, String sala, Banda banda, int horas, boolean backlinecompleto) {
        super(id, fecha, horaInicio, sala, banda);
        setHoras(horas);
        this.backlinecompleto = backlinecompleto;
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) {
        if (horas < 1 || horas > 6) {
            throw new IllegalArgumentException("Las horas de ensayos deben ser con las horas acordadas de 1 y 6");
        }
        this.horas = horas;
    }

    public boolean isBacklinecompleto() {
        return backlinecompleto;
    }

    public void setBacklinecompleto(boolean backlinecompleto) {
        this.backlinecompleto = backlinecompleto;
    }


    @Override
    public String getCodigoTipo() {
        return "E";
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    protected double calcularCostoBase() {
        double hora = VALOR_HORA;
        if (backlinecompleto) {
            hora += VALOR_HORA_BACKLINE;
        }
        return horas * hora;
    }
}