package cl.duoc.pasteleria.dao;

import cl.duoc.pasteleria.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    private boolean insertarClienteSiNoExiste(Connection conn, Cliente cliente) throws SQLException {
        String sqlCheck = "SELECT rut FROM cliente WHERE rut = ?";
        try (PreparedStatement stmtCheck = conn.prepareStatement(sqlCheck)) {
            stmtCheck.setString(1, cliente.getRut());
            ResultSet rs = stmtCheck.executeQuery();
            if (!rs.next()) {
                String sqlInsert = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
                try (PreparedStatement stmtInsert = conn.prepareStatement(sqlInsert)) {
                    stmtInsert.setString(1, cliente.getRut());
                    stmtInsert.setString(2, cliente.getNombreCompleto());
                    stmtInsert.setString(3, cliente.getTelefono());
                    stmtInsert.executeUpdate();
                }
            }
        }
        return true;
    }

    @Override
    public boolean insertar(Pedido pedido) {
        String sql = "INSERT INTO pedido (codigo, tipo, descripcion, cantidad, estado, rut_cliente, pisos, cobertura, decoracion, caja_regalo, tipo_masa, tamano_cm) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConexion()) {
            insertarClienteSiNoExiste(conn, pedido.getCliente());
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, pedido.getCodigo());
                stmt.setString(3, pedido.getDescripcion());
                stmt.setInt(4, pedido.getCantidad());
                stmt.setString(5, pedido.getEstado());
                stmt.setString(6, pedido.getCliente().getRut());

                if (pedido instanceof Torta) {
                    Torta t = (Torta) pedido;
                    stmt.setString(2, "Torta");
                    stmt.setInt(7, t.getPisos());
                    stmt.setString(8, t.getCobertura());
                    stmt.setNull(9, Types.VARCHAR);
                    stmt.setNull(10, Types.BOOLEAN);
                    stmt.setNull(11, Types.VARCHAR);
                    stmt.setNull(12, Types.INTEGER);
                } else if (pedido instanceof Cupcakes) {
                    Cupcakes c = (Cupcakes) pedido;
                    stmt.setString(2, "Cupcakes");
                    stmt.setNull(7, Types.INTEGER);
                    stmt.setNull(8, Types.VARCHAR);
                    stmt.setString(9, c.getDecoracion());
                    stmt.setBoolean(10, c.isCajaRegalo());
                    stmt.setNull(11, Types.VARCHAR);
                    stmt.setNull(12, Types.INTEGER);
                } else if (pedido instanceof Galletas) {
                    Galletas g = (Galletas) pedido;
                    stmt.setString(2, "Galletas");
                    stmt.setNull(7, Types.INTEGER);
                    stmt.setNull(8, Types.VARCHAR);
                    stmt.setNull(9, Types.VARCHAR);
                    stmt.setNull(10, Types.BOOLEAN);
                    stmt.setString(11, g.getTipoMasa());
                    stmt.setInt(12, g.getTamanoCm());
                }
                return stmt.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Pedido> listarTodos() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre_completo, c.telefono FROM pedido p JOIN cliente c ON p.rut_cliente = c.rut";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String rut = rs.getString("rut_cliente");
                String nombre = rs.getString("nombre_completo");
                String telefono = rs.getString("telefono");
                Cliente cliente = new Cliente(rut, nombre, telefono);

                String codigo = rs.getString("codigo");
                String tipo = rs.getString("tipo");
                String descripcion = rs.getString("descripcion");
                int cantidad = rs.getInt("cantidad");
                String estado = rs.getString("estado");

                if ("Torta".equalsIgnoreCase(tipo)) {
                    int pisos = rs.getInt("pisos");
                    String cobertura = rs.getString("cobertura");
                    lista.add(new Torta(codigo, descripcion, cantidad, estado, cliente, pisos, cobertura));
                } else if ("Cupcakes".equalsIgnoreCase(tipo)) {
                    String decoracion = rs.getString("decoracion");
                    boolean cajaRegalo = rs.getBoolean("caja_regalo");
                    lista.add(new Cupcakes(codigo, descripcion, cantidad, estado, cliente, decoracion, cajaRegalo));
                } else if ("Galletas".equalsIgnoreCase(tipo)) {
                    String tipoMasa = rs.getString("tipo_masa");
                    int tamanoCm = rs.getInt("tamano_cm");
                    lista.add(new Galletas(codigo, descripcion, cantidad, estado, cliente, tipoMasa, tamanoCm));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM pedido WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, codigo);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean actualizar(Pedido pedido) {
        String sql = "UPDATE pedido SET descripcion = ?, cantidad = ?, estado = ?, pisos = ?, cobertura = ?, decoracion = ?, caja_regalo = ?, tipo_masa = ?, tamano_cm = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pedido.getDescripcion());
            stmt.setInt(2, pedido.getCantidad());
            stmt.setString(3, pedido.getEstado());

            if (pedido instanceof Torta) {
                Torta t = (Torta) pedido;
                stmt.setInt(4, t.getPisos());
                stmt.setString(5, t.getCobertura());
                stmt.setNull(6, Types.VARCHAR);
                stmt.setNull(7, Types.BOOLEAN);
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.INTEGER);
            } else if (pedido instanceof Cupcakes) {
                Cupcakes c = (Cupcakes) pedido;
                stmt.setNull(4, Types.INTEGER);
                stmt.setNull(5, Types.VARCHAR);
                stmt.setString(6, c.getDecoracion());
                stmt.setBoolean(7, c.isCajaRegalo());
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.INTEGER);
            } else if (pedido instanceof Galletas) {
                Galletas g = (Galletas) pedido;
                stmt.setNull(4, Types.INTEGER);
                stmt.setNull(5, Types.VARCHAR);
                stmt.setNull(6, Types.VARCHAR);
                stmt.setNull(7, Types.BOOLEAN);
                stmt.setString(8, g.getTipoMasa());
                stmt.setInt(9, g.getTamanoCm());
            }
            stmt.setString(10, pedido.getCodigo());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}