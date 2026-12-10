package cl.duoc.pasteleria.controlador;

import cl.duoc.pasteleria.dao.PedidoRepository;
import cl.duoc.pasteleria.modelo.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox panelTorta;
    @FXML private TextField txtPisos;
    @FXML private ComboBox<String> cmbCobertura;

    @FXML private VBox panelCupcakes;
    @FXML private ComboBox<String> cmbDecoracion;
    @FXML private CheckBox chkCajaRegalo;

    @FXML private VBox panelGalletas;
    @FXML private TextField txtTipoMasa;
    @FXML private TextField txtTamano;

    @FXML private TextField txtFiltroEstado;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colDescripcion;
    @FXML private TableColumn<Pedido, Integer> colCantidad;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, Integer> colPrecio;

    private final PedidoRepository repository = new PedidoRepository();
    private final ObservableList<Pedido> listaObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Torta", "Cupcakes", "Galletas"));
        cmbEstado.setItems(FXCollections.observableArrayList("Pendiente", "En Preparacion", "Entregado"));
        cmbCobertura.setItems(FXCollections.observableArrayList("Crema", "Fondant", "Chocolate"));
        cmbDecoracion.setItems(FXCollections.observableArrayList("Simple", "Temática"));

        colCodigo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCodigo()));
        colCliente.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCliente().getNombreCompleto()));
        colTipo.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClass().getSimpleName()));
        colDescripcion.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDescripcion()));
        colCantidad.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCantidad()).asObject());
        colEstado.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEstado()));
        colPrecio.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().calcularPrecio()).asObject());

        cargarDatos();
    }

    @FXML
    private void onTipoChanged() {
        String seleccion = cmbTipo.getValue();
        panelTorta.setVisible("Torta".equals(seleccion));
        panelTorta.setManaged("Torta".equals(seleccion));

        panelCupcakes.setVisible("Cupcakes".equals(seleccion));
        panelCupcakes.setManaged("Cupcakes".equals(seleccion));

        panelGalletas.setVisible("Galletas".equals(seleccion));
        panelGalletas.setManaged("Galletas".equals(seleccion));
    }

    private void cargarDatos() {
        listaObservable.clear();
        listaObservable.addAll(repository.obtenerTodos());
        tablaPedidos.setItems(listaObservable);
    }

    @FXML
    private void onGuardar() {
        try {
            String rut = txtRut.getText().trim();
            String nombre = txtNombre.getText().trim();
            String fono = txtTelefono.getText().trim();

            if (rut.isEmpty() || nombre.isEmpty() || fono.isEmpty()) {
                mostrarAlerta("Error", "Debe completar todos los datos del cliente.");
                return;
            }

            Cliente cliente = new Cliente(rut, nombre, fono);
            String codigo = txtCodigo.getText().trim();
            String desc = txtDescripcion.getText().trim();
            int cant = Integer.parseInt(txtCantidad.getText().trim());
            String estado = cmbEstado.getValue();
            String tipo = cmbTipo.getValue();

            if (codigo.isEmpty() || desc.isEmpty() || estado == null || tipo == null) {
                mostrarAlerta("Error", "Debe completar los campos obligatorios del pedido.");
                return;
            }

            Pedido nuevoPedido = null;

            if ("Torta".equals(tipo)) {
                int pisos = Integer.parseInt(txtPisos.getText().trim());
                String cob = cmbCobertura.getValue();
                nuevoPedido = new Torta(codigo, desc, cant, estado, cliente, pisos, cob);
            } else if ("Cupcakes".equals(tipo)) {
                String dec = cmbDecoracion.getValue();
                boolean caja = chkCajaRegalo.isSelected();
                nuevoPedido = new Cupcakes(codigo, desc, cant, estado, cliente, dec, caja);
            } else if ("Galletas".equals(tipo)) {
                String masa = txtTipoMasa.getText().trim();
                int tam = Integer.parseInt(txtTamano.getText().trim());
                nuevoPedido = new Galletas(codigo, desc, cant, estado, cliente, masa, tam);
            }

            if (nuevoPedido != null && repository.guardarPedido(nuevoPedido)) {
                mostrarAlerta("Éxito", "Pedido guardado correctamente.");
                cargarDatos();
                limpiarFormulario();
            } else {
                mostrarAlerta("Error", "No se pudo guardar el pedido en la base de datos.");
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de Formato", "Ingrese números válidos para cantidad, pisos o tamaño.");
        }
    }

    @FXML
    private void onEliminar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Seleccione un pedido de la tabla para eliminar.");
            return;
        }

        if (repository.eliminarPedido(seleccionado.getCodigo())) {
            mostrarAlerta("Éxito", "Pedido eliminado.");
            cargarDatos();
        } else {
            mostrarAlerta("Error", "No se pudo eliminar el pedido.");
        }
    }

    @FXML
    private void onFiltrar() {
        String filtro = txtFiltroEstado.getText().trim();
        if (filtro.isEmpty()) {
            cargarDatos();
            return;
        }
        List<Pedido> filtrados = repository.obtenerTodos().stream()
                .filter(p -> p.getEstado().equalsIgnoreCase(filtro))
                .collect(Collectors.toList());
        listaObservable.setAll(filtrados);
    }

    @FXML
    private void onLimpiarFiltro() {
        txtFiltroEstado.clear();
        cargarDatos();
    }

    @FXML
    private void onVerConservacion() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Seleccione un pedido para ver instrucciones.");
            return;
        }

        if (seleccionado instanceof Conservable) {
            Conservable c = (Conservable) seleccionado;
            mostrarAlerta("Instrucciones de Conservación", c.instruccionesConservacion());
        } else {
            mostrarAlerta("Información", "Este tipo de producto (" + seleccionado.getClass().getSimpleName() + ") no requiere refrigeración especial.");
        }
    }

    private void limpiarFormulario() {
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCodigo.clear();
        txtDescripcion.clear();
        txtCantidad.clear();
        cmbTipo.getSelectionModel().clearSelection();
        cmbEstado.getSelectionModel().clearSelection();
        txtPisos.clear();
        cmbCobertura.getSelectionModel().clearSelection();
        cmbDecoracion.getSelectionModel().clearSelection();
        chkCajaRegalo.setSelected(false);
        txtTipoMasa.clear();
        txtTamano.clear();
        panelTorta.setVisible(false);
        panelCupcakes.setVisible(false);
        panelGalletas.setVisible(false);
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}