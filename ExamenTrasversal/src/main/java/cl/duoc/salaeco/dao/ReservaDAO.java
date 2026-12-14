package cl.duoc.salaeco.dao;

import cl.duoc.salaeco.model.Banda;
import cl.duoc.salaeco.model.Reserva;

import java.util.List;

public interface ReservaDAO {

    List<Reserva> obtenerTodos() throws PersistenciaException;

    void insertar(Reserva reserva) throws PersistenciaException;

    void actualizar(Reserva reserva) throws PersistenciaException;

    void eliminar(String id) throws PersistenciaException;

    List<Banda>obtenerBandas() throws PersistenciaException;

    void insertarBanda(Banda banda) throws PersistenciaException;
}
