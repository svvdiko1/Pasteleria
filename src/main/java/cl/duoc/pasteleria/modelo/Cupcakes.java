package cl.duoc.pasteleria.modelo;

public class Cupcakes extends Pedido implements Conservable {
    private String decoracion;
    private boolean cajaRegalo;

    public Cupcakes(String codigo, String descripcion, int cantidad, String estado, Cliente cliente, String decoracion, boolean cajaRegalo) {
        super(codigo, descripcion, cantidad, estado, cliente);
        this.decoracion = decoracion;
        this.cajaRegalo = cajaRegalo;
    }

    public String getDecoracion() { return decoracion; }
    public void setDecoracion(String decoracion) { this.decoracion = decoracion; }

    public boolean isCajaRegalo() { return cajaRegalo; }
    public void setCajaRegalo(boolean cajaRegalo) { this.cajaRegalo = cajaRegalo; }

    @Override
    public int calcularPrecio() {
        int valorUnidad = 1800;
        if ("tematica".equalsIgnoreCase(decoracion) || "temática".equalsIgnoreCase(decoracion)) {
            valorUnidad += 500;
        }
        int total = getCantidad() * valorUnidad;
        if (cajaRegalo) {
            total += 3000;
        }
        return total;
    }

    @Override
    public String instruccionesConservacion() {
        return "Mantener en lugar fresco y seco dentro de su caja. No exponer al sol directo.";
    }
}
