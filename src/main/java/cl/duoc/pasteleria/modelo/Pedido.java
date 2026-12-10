package cl.duoc.pasteleria.modelo;

public abstract class Pedido {
    private String codigo;
    private String descripcion;
    private int cantidad;
    private String estado;
    private Cliente cliente;

    public Pedido(String codigo, String descripcion, int cantidad, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.estado = estado;
        this.cliente = cliente;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public abstract int calcularPrecio();
}
