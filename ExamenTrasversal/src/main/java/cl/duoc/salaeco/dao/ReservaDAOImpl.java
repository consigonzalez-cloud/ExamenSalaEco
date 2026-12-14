package cl.duoc.salaeco.dao;

import cl.duoc.salaeco.conexion.ConexionBD;
import cl.duoc.salaeco.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAOImpl implements ReservaDAO {

    private static final String SQL_OBTENER_TODOS = "SELECT r.id, r.id_tipo, r.fecha, r.hora_inicio, r.sala, r.id_estado,"
            + "b.id_banda, b.nombre_artistico, b.nombre_contacto, b.telefono,"
            + "e.horas AS ensayo_horas, e.backlinecompleto AS backline_completo,"
            + "g.horas AS grabacion_horas, g.canales,"
            + "m.canciones, m.masterizacion "
            + "FROM reserva r JOIN banda b ON b.id_banda = r.id_banda "
            + "LEFT JOIN ensayo e ON e.id = r.id "
            + "LEFT JOIN grabacion g ON g.id = r.id "
            + "LEFT JOIN masterizacion m ON m.id = r.id ORDER BY r.id";

    private static final String SQL_INSETAR_RESERVA = "INSERT INTO reserva (id, id_tipo, fecha, hora_inicio, sala, id_estado, id_banda)" + "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_ENSAYO = "INSERT INTO ensayo (id, horas, backlinecompleto) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_GRABACIONES = "INSERT INTO grabacion (id, horas, canales) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_MEZCLA = "INSERT INTO masterizacion (id, canciones, masterizacion) VALUES (?, ?, ?)";

    private static final String SQL_ACTUALIZAR_RESERVA = "UPDATE reserva SET fecha = ?, hora_inicio = ?, sala = ?, id_estado = ?, id_banda = ? WHERE id = ?";
    private static final String SQL_ACTUALIZAR_ENSAYO = "UPDATE ensayo SET horas = ?, backlinecompleto = ? WHERE id = ?";
    private static final String SQL_ACTUALIZAR_GRABACIONES = "UPDATE grabacion SET horas = ?, canales = ? WHERE id = ?";
    private static final String SQL_ACTUALIZAR_MEZCLA = "UPDATE masterizacion SET canciones = ?, masterizacion = ?  WHERE id = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM reserva WHERE id = ?";
    private static final String SQL_OBTENER_BANDAS = "SELECT id_banda, nombre_artistico, nombre_contacto, telefono "
            + "FROM banda ORDER BY nombre_artistico";
    private static final String SQL_INSERTAR_BANDAS = "INSERT INTO banda (nombre_artistico, nombre_contacto, telefono) VALUES (?, ?, ?)";


    @Override
    public List<Reserva> obtenerTodos() throws PersistenciaException {
        List<Reserva> reservas = new ArrayList<>();
        try(Connection con = ConexionBD.getConnection();
            PreparedStatement ps = con.prepareStatement(SQL_OBTENER_TODOS);
            ResultSet rs = ps.executeQuery()){
           while (rs.next()) {
               reservas.add(crearDesdeFila(rs));
           }
           return reservas;
        }catch(SQLException e){
            throw new PersistenciaException("No fue posible tener la reservas" + "verifica con la base de datos",e);
        }


    }
    private Reserva crearDesdeFila(ResultSet rs) throws SQLException {
        Banda banda = new Banda(rs.getInt("id_banda"), rs.getString("nombre_artistico"), rs.getString("nombre_contacto"), rs.getString("telefono"));
        String id = rs.getString("id");
        String fecha = rs.getString("fecha");
        int horas = rs.getInt("hora_inicio");
        String sala = rs.getString("sala");
        String tipo = rs.getString("id_tipo");

        Reserva reserva;
        if (tipo.equals("E")) {
            reserva  = new Ensayo(id, fecha, horas, sala, banda, rs.getInt("ensayo_horas"), rs.getBoolean("backline_completo"));
        }else  if (tipo.equals("G")) {
            reserva = new Grabacion(id, fecha, horas, sala, banda, rs.getInt("grabacion_horas"), rs.getInt("canales"));
        }else   if (tipo.equals("M")) {
            reserva = new Mezcla(id, fecha, horas, sala, banda, rs.getInt("canciones"), rs.getBoolean("masterizacion"));
        }else {
            throw new SQLException("Tipo de reserva no verificada: " + tipo);
        }
        reserva.setEstado(Estado.desdeId(rs.getInt("id_estado")));
        return reserva;
    }


    @Override
    public void insertar(Reserva r) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()){
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(SQL_INSETAR_RESERVA)){
                ps.setString(1, r.getId());
                ps.setString(2, r.getCodigoTipo());
                ps.setString(3, r.getFecha());
                ps.setInt(4, r.getHoraInicio());
                ps.setString(5, r.getSala());
                ps.setInt(6, r.getEstado().getId());
                ps.setInt(7, r.getBanda().getId());
                verificarFila(ps.executeUpdate(), "Registrar");
                guardarDetalle(con, r, true);
                con.commit();
            }catch (SQLException | PersistenciaException e){
                con.rollback();
                throw e;
            }
        }catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la reserva " + r.getId() + ".", e);
        }

    }

    @Override
    public void actualizar(Reserva r) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_RESERVA)) {
                ps.setString(1, r.getFecha());
                ps.setInt(2, r.getHoraInicio());
                ps.setString(3, r.getSala());
                ps.setInt(4, r.getEstado().getId());
                ps.setInt(5, r.getBanda().getId());
                ps.setString(6, r.getId());
                verificarFila(ps.executeUpdate(), "Actualizar");
                guardarDetalle(con, r, false);
                con.commit();
            } catch (SQLException | PersistenciaException e) {
                con.rollback();
                throw e;
            }

            }catch (SQLException e) {
            throw new PersistenciaException("No es posible registrar su reserva" + r.getId() + ".", e);
        }
    }
    private void guardarDetalle(Connection con, Reserva r, boolean nueva) throws SQLException, PersistenciaException {
        if (r instanceof Ensayo en) {
           try (PreparedStatement ps = con.prepareStatement(nueva ? SQL_INSERTAR_ENSAYO : SQL_ACTUALIZAR_ENSAYO)) {
               asignarDetalle(ps, nueva, r.getId(), en.getHoras(), en.isBacklinecompleto());
               verificarFila(ps.executeUpdate(), "guardar cualquier detalle de");
           }
        }else if (r instanceof Grabacion gr) {
            try (PreparedStatement ps = con.prepareStatement(nueva ? SQL_INSERTAR_GRABACIONES : SQL_ACTUALIZAR_GRABACIONES)) {
                asignarDetalle(ps, nueva, r.getId(), gr.getHoras(), gr.getCanales());
                verificarFila(ps.executeUpdate(), "guardar cualquier detalle de");
            }
        }else if (r instanceof Mezcla me) {
            try (PreparedStatement ps = con.prepareStatement(nueva ? SQL_INSERTAR_MEZCLA : SQL_ACTUALIZAR_MEZCLA)) {
                asignarDetalle(ps, nueva, r.getId(), me.getCanciones(), me.getCanacionMesterizada());
                verificarFila(ps.executeUpdate(), "guardar cualquier detalle de");
            }
        }
    }
    private void asignarDetalle(PreparedStatement ps, boolean nueva, String id, int numero, boolean siNo)throws SQLException{
        if (nueva) {
            ps.setString(1, id);
            ps.setInt(2, numero);
            ps.setBoolean(3, siNo);
        }else {
            ps.setInt(1, numero);
            ps.setBoolean(2, siNo);
            ps.setString(3, id);
        }
    }
    private void asignarDetalle(PreparedStatement ps, boolean nueva, String id, int numero1, int numero2) throws SQLException{
        if (nueva) {
            ps.setString(1, id);
            ps.setInt(2, numero1);
            ps.setInt(3, numero2);
        }else{
            ps.setInt(1, numero1);
            ps.setInt(2, numero2);
            ps.setString(3, id);
        }
    }

    @Override
    public void eliminar(String id) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, id);
            verificarFila(ps.executeUpdate(), "eliminar");
        } catch (SQLException e) {
            throw new PersistenciaException("No es posible eliminar su reserva " + id + ".", e);
        }

    }

    @Override
    public List<Banda> obtenerBandas() throws PersistenciaException {
        List<Banda> bandas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OBTENER_BANDAS);
             ResultSet rs = ps.executeQuery()){
            while (rs.next()) {
                bandas.add(new Banda(rs.getInt("id_banda"), rs.getString("nombre_artistico"), rs.getString("nombre_contacto"), rs.getString("telefono")));
            }
            return bandas;
        }catch (SQLException e) {
            throw new PersistenciaException("No es posible obtener bandas", e);
        }
    }

    @Override
    public void insertarBanda(Banda banda) throws PersistenciaException {
        try (Connection con = ConexionBD.getConnection();
        PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_BANDAS, PreparedStatement.RETURN_GENERATED_KEYS)){
            ps.setString(1, banda.getNombreArtistico());
            ps.setString(2, banda.getNombreContacto());
            ps.setString(3, banda.getTelefono());
            verificarFila(ps.executeUpdate(), "Registra la banda");
            try (ResultSet claves = ps.getGeneratedKeys()){
                if (claves.next()){
                    banda.setId(claves.getInt(1));
                }
            }
        }catch (SQLException e){
            throw new PersistenciaException("No es posible insertar la banda" + banda.getNombreArtistico() + ".", e);
        }

    }
    private void verificarFila(int filas, String operacion) throws PersistenciaException {
        if (filas == 0) {
            throw new PersistenciaException("No fue posible" +  operacion + "ninguna fila salio afectada");
        }
    }
}
