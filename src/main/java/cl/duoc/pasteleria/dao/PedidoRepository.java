package cl.duoc.pasteleria.dao;

import cl.duoc.pasteleria.modelo.Pedido;
import java.util.List;

public class PedidoRepository {
    private final PedidoDAO pedidoDAO;

    public PedidoRepository() {
        this.pedidoDAO = new PedidoDAOImpl();
    }

    public boolean guardarPedido(Pedido pedido) {
        return pedidoDAO.insertar(pedido);
    }

    public List<Pedido> obtenerTodos() {
        return pedidoDAO.listarTodos();
    }

    public boolean eliminarPedido(String codigo) {
        return pedidoDAO.eliminar(codigo);
    }

    public boolean actualizarPedido(Pedido pedido) {
        return pedidoDAO.actualizar(pedido);
    }
}