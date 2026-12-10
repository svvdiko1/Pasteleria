package cl.duoc.pasteleria.modelo;

public class Torta extends Pedido implements Conservable {
    private int pisos;
    private String cobertura;

    public Torta(String codigo, String descripcion, int cantidad, String estado, Cliente cliente, int pisos, String cobertura) {
        super(codigo, descripcion, cantidad, estado, cliente);
        this.pisos = pisos;
        this.cobertura = cobertura;
    }

    public int getPisos() { return pisos; }
    public void setPisos(int pisos) { this.pisos = pisos; }

    public String getCobertura() { return cobertura; }
    public void setCobertura(String cobertura) { this.cobertura = cobertura; }

    @Override
    public int calcularPrecio() {
        int base = getCantidad() * 2500;
        int extraPisos = (pisos - 1) * 8000;
        int extraFondant = "fondant".equalsIgnoreCase(cobertura) ? 15000 : 0;
        return base + extraPisos + extraFondant;
    }

    @Override
    public String instruccionesConservacion() {
        return "Mantener refrigerada entre 2°C y 5°C. Retirar 30 minutos antes de consumir.";
    }
}