package cl.duoc.pasteleria.dao;

import cl.duoc.pasteleria.modelo.Pedido;
import java.util.List;

public interface PedidoDAO {
    boolean insertar(Pedido pedido);
    List<Pedido> listarTodos();
    boolean eliminar(String codigo);
    boolean actualizar(Pedido pedido);
}