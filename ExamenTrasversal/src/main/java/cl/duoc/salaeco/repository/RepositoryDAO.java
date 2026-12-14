package cl.duoc.salaeco.repository;

import cl.duoc.salaeco.dao.PersistenciaException;
import cl.duoc.salaeco.dao.ReservaDAO;
import cl.duoc.salaeco.model.Banda;
import cl.duoc.salaeco.model.Estado;
import cl.duoc.salaeco.model.Reserva;

import java.util.List;


public class RepositoryDAO {

    private  static final int MAXIMO_ENSAYOS = 20;
    private static final int MAXIMO_GRABACIONES = 6;
    private static final int MAXIMO_MEZCLAS = 10;

    private final ReservaDAO reservaDAO;

    public RepositoryDAO(ReservaDAO reservaDAO) {
        this.reservaDAO = reservaDAO;
    }
    public List<Reserva> listar () throws PersistenciaException {
        return reservaDAO.obtenerTodos();
    }
    public void agregar(Reserva reserva) throws PersistenciaException, CapacidadExcedida {
        validarCapacidad(reserva);
        reservaDAO.insertar(reserva);
    }
    public void actualizar(Reserva reserva) throws PersistenciaException, CapacidadExcedida {
        validarCapacidad(reserva);
        reservaDAO.actualizar(reserva);
    }
    public void eliminar(String id) throws PersistenciaException{
        reservaDAO.eliminar(id);
    }
    public List<Banda> obtenerBandas() throws PersistenciaException {
        return reservaDAO.obtenerBandas();
    }
    public void agregarBanda(Banda banda) throws PersistenciaException {
        reservaDAO.insertarBanda(banda);
    }
    public String existeID(String codigoTipo) throws PersistenciaException {
        int ultimo = 0;
        for(Reserva r : reservaDAO.obtenerTodos()){
            if(r.getCodigoTipo().equals(codigoTipo)){
                int numero = Integer.parseInt(r.getId().substring(4));
                if(numero > ultimo){
                    ultimo = numero;
                }
            }
        }
        return String.format("SE%s-%04d", codigoTipo, ultimo + 1);
    }
    public void validarCapacidad(Reserva reserva)
        throws PersistenciaException,  CapacidadExcedida {
        if(reserva.getEstado() == Estado.FACTURADA) {
            return;
        }
        int cantidad = 0;
        for(Reserva r : reservaDAO.obtenerTodos()){
            if(r.getCodigoTipo().equals(reserva.getCodigoTipo())
                && r.getEstado() != Estado.FACTURADA && !r.getId().equals(reserva.getId())){
                cantidad++;
            }
        }
        int maximo = maximoDelTipo(reserva.getCodigoTipo());
        if(cantidad >= maximo){
            throw new CapacidadExcedida("ya no se puede registrar: ya hay " + cantidad + " la reserva es tipo" + reserva.getTipo().toLowerCase() + "sin facturas y el maximo es de" + maximo + ".");

        }
    }
    private int maximoDelTipo(String codigoTipo) {
        if(codigoTipo.equals("E")) {
            return MAXIMO_ENSAYOS;
        }
        if(codigoTipo.equals("G")) {
            return MAXIMO_GRABACIONES;
        }
        return MAXIMO_MEZCLAS;
    }

}
