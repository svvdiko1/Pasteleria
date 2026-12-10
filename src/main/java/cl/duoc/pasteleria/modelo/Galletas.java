package cl.duoc.pasteleria.modelo;

public class Galletas extends Pedido {
    private String tipoMasa;
    private int tamanoCm;

    public Galletas(String codigo, String descripcion, int cantidad, String estado, Cliente cliente, String tipoMasa, int tamanoCm) {
        super(codigo, descripcion, cantidad, estado, cliente);
        this.tipoMasa = tipoMasa;
        this.tamanoCm = tamanoCm;
    }

    public String getTipoMasa() { return tipoMasa; }
    public void setTipoMasa(String tipoMasa) { this.tipoMasa = tipoMasa; }

    public int getTamanoCm() { return tamanoCm; }
    public void setTamanoCm(int tamanoCm) { this.tamanoCm = tamanoCm; }

    @Override
    public int calcularPrecio() {
        int valorUnidad = 900;
        if (tamanoCm > 8) {
            valorUnidad += 400;
        }
        return getCantidad() * valorUnidad;
    }
}