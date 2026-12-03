package cl.duoc.inmobiliaria.controller;

import cl.duoc.inmobiliaria.dao.PropiedadDAO;
import cl.duoc.inmobiliaria.dao.PropietarioDAO;
import cl.duoc.inmobiliaria.model.CasaUrbana;
import cl.duoc.inmobiliaria.model.Parcela;
import cl.duoc.inmobiliaria.model.Propiedad;
import cl.duoc.inmobiliaria.model.Propietario;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    private PropiedadDAO propiedadDAO = new PropiedadDAO();
    private PropietarioDAO propietarioDAO = new PropietarioDAO();

    private List<Propiedad> propiedades = new ArrayList<>();
    private Propiedad enEdicion;

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtHabitaciones;
    @FXML private TextField txtBanos;
    @FXML private ComboBox<String> cbGama;
    @FXML private ComboBox<String> cbEstado;

    @FXML private TextField txtPisos;
    @FXML private ComboBox<String> cbEstacionamiento;

    @FXML private TextField txtSuperficie;
    @FXML private CheckBox chkQuincho;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<Propiedad> tabla;
    @FXML private TableColumn<Propiedad, String> colCodigo;
    @FXML private TableColumn<Propiedad, String> colTipo;
    @FXML private TableColumn<Propiedad, String> colTitulo;
    @FXML private TableColumn<Propiedad, String> colPropietario;
    @FXML private TableColumn<Propiedad, String> colGama;
    @FXML private TableColumn<Propiedad, String> colEstado;
    @FXML private TableColumn<Propiedad, String> colPrecio;

    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(CasaUrbana.TIPO, Parcela.TIPO));
        cbGama.setItems(FXCollections.observableArrayList("Económica", "Media", "Alta", "Lujo"));
        cbEstacionamiento.setItems(FXCollections.observableArrayList("Sin estacionamiento", "Descubierto", "Techado"));
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", CasaUrbana.TIPO, Parcela.TIPO));
        cbFiltroTipo.setValue("Todos");

        cbTipo.valueProperty().addListener((obs, a, b) -> actualizarCamposPorTipo());
        txtBuscar.textProperty().addListener((obs, a, b) -> filtrarTabla());
        cbFiltroTipo.valueProperty().addListener((obs, a, b) -> filtrarTabla());
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, a, b) -> actualizarTotal());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTitulo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitulo()));
        colPropietario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario().toString()));
        colGama.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGama()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoFisico()));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatoPeso(calcularPrecioFinal(c.getValue()))));

        tabla.setPlaceholder(new Label("No hay propiedades para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Propiedad prop;
        try {
            prop = leerFormulario();
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
            return;
        }

        try {
            Propietario dueno = propietarioDAO.buscarPorRut(prop.getPropietario().getRut());
            if (dueno == null) {
                propietarioDAO.insertar(prop.getPropietario());
            } else {
                prop.setPropietario(dueno);
            }

            if (enEdicion == null) {
                if (propiedadDAO.existeCodigo(prop.getCodigo())) {
                    mostrarError("Ya existe una propiedad con ese código.");
                    return;
                }

                if (propietarioDAO.contarPropiedades(prop.getPropietario().getRut()) >= 4) {
                    mostrarError("El propietario ya tiene 4 propiedades registradas.");
                    return;
                }

                int activas = propiedadDAO.contarActivasPorTipo(prop.getTipo());
                if (prop.getTipo().equals(CasaUrbana.TIPO) && activas >= 15) {
                    mostrarError("Ya hay 15 Casas Urbanas activas.");
                    return;
                }
                if (prop.getTipo().equals(Parcela.TIPO) && activas >= 10) {
                    mostrarError("Ya hay 10 Parcelas activas.");
                    return;
                }

                propiedadDAO.insertar(prop);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(prop.getCodigo() + " (" + prop.getTipo() + ") registrada correctamente.");
            } else {
                // solo revisa el tope si cambia de propietario
                if (!enEdicion.getPropietario().getRut().equals(prop.getPropietario().getRut())) {
                    if (propietarioDAO.contarPropiedades(prop.getPropietario().getRut()) >= 4) {
                        mostrarError("El propietario ya tiene 4 propiedades registradas.");
                        return;
                    }
                }

                propiedadDAO.actualizar(prop);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(prop.getCodigo() + " (" + prop.getTipo() + ") actualizada correctamente.");
            }
        } catch (SQLException ex) {
            mostrarError(ex.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Propiedad sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Selecciona una propiedad de la tabla para editar.");
            return;
        }
        if (sel.getEstadoFisico().equals("Como Nueva")) {
            mostrarError("Una propiedad Como Nueva no se puede editar.");
            return;
        }

        enEdicion = sel;

        txtRut.setText(sel.getPropietario().getRut());
        txtNombre.setText(sel.getPropietario().getNombreCompleto());
        txtTelefono.setText(sel.getPropietario().getTelefono());
        txtCorreo.setText(sel.getPropietario().getCorreo());

        cbTipo.setValue(sel.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(sel.getCodigo());
        txtCodigo.setDisable(true);
        txtTitulo.setText(sel.getTitulo());
        txtHabitaciones.setText(String.valueOf(sel.getHabitaciones()));
        txtBanos.setText(String.valueOf(sel.getBanos()));
        cbGama.setValue(sel.getGama());

        String actual = sel.getEstadoFisico();
        String sig = siguienteEstado(actual);
        if (sig != null) {
            cbEstado.setItems(FXCollections.observableArrayList(actual, sig));
        } else {
            cbEstado.setItems(FXCollections.observableArrayList(actual));
        }
        cbEstado.setValue(actual);
        cbEstado.setDisable(false);

        if (sel instanceof CasaUrbana) {
            CasaUrbana c = (CasaUrbana) sel;
            txtPisos.setText(String.valueOf(c.getCantidadPisos()));
            cbEstacionamiento.setValue(c.getTipoEstacionamiento());
        } else if (sel instanceof Parcela) {
            Parcela p = (Parcela) sel;
            txtSuperficie.setText(String.valueOf(p.getSuperficieM2()));
            chkQuincho.setSelected(p.isTieneQuincho());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtTitulo.requestFocus();
        mostrarInfo("Editando " + sel.getCodigo() + " (" + sel.getTipo() + "). Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Propiedad sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Selecciona una propiedad de la tabla para eliminar.");
            return;
        }
        if (sel.getEstadoFisico().equals("Como Nueva")) {
            mostrarError("Una propiedad Como Nueva no se puede eliminar.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar");
        alert.setHeaderText(null);
        alert.setContentText("¿Eliminar " + sel.getCodigo() + " (" + sel.getTipo() + ")?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            propiedadDAO.eliminar(sel.getCodigo());
            if (enEdicion != null && enEdicion.getCodigo().equals(sel.getCodigo())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(sel.getCodigo() + " (" + sel.getTipo() + ") eliminada correctamente.");
        } catch (SQLException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            propiedades = propiedadDAO.obtenerTodos();
            filtrarTabla();
            actualizarTotal();
        } catch (SQLException ex) {
            propiedades.clear();
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + ex.getMessage());
        }
    }

    private void filtrarTabla() {
        String q = txtBuscar.getText().trim().toLowerCase();
        String tipo = cbFiltroTipo.getValue();

        ObservableList<Propiedad> res = FXCollections.observableArrayList();
        for (int i = 0; i < propiedades.size(); i++) {
            Propiedad p = propiedades.get(i);
            boolean okTipo = tipo.equals("Todos") || p.getTipo().equals(tipo);
            boolean okTexto = q.equals("")
                    || p.getCodigo().toLowerCase().contains(q)
                    || p.getPropietario().getRut().toLowerCase().contains(q)
                    || p.getPropietario().getNombreCompleto().toLowerCase().contains(q);

            if (okTipo && okTexto) {
                res.add(p);
            }
        }
        tabla.setItems(res);
    }

    private Propiedad leerFormulario() {
        Propietario dueno = new Propietario(
                txtRut.getText(),
                txtNombre.getText(),
                txtTelefono.getText(),
                txtCorreo.getText()
        );

        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }

        String codigo = txtCodigo.getText().trim();
        String titulo = txtTitulo.getText();
        int hab = parseEntero(txtHabitaciones.getText(), "Habitaciones: debe ser un número entero.");
        int ban = parseEntero(txtBanos.getText(), "Baños: debe ser un número entero.");
        String gama = cbGama.getValue();
        String estado = cbEstado.getValue();

        if (tipo.equals(CasaUrbana.TIPO)) {
            int pisos = parseEntero(txtPisos.getText(), "Pisos: debe ser un número entero.");
            String est = cbEstacionamiento.getValue();
            return new CasaUrbana(codigo, titulo, hab, ban, gama, estado, dueno, pisos, est);
        }

        int sup = parseEntero(txtSuperficie.getText(), "Superficie: debe ser un número entero.");
        return new Parcela(codigo, titulo, hab, ban, gama, estado, dueno, sup, chkQuincho.isSelected());
    }

    private int parseEntero(String val, String msg) {
        try {
            return Integer.parseInt(val.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(msg);
        }
    }

    private void actualizarCamposPorTipo() {
        String t = cbTipo.getValue();
        boolean casa = CasaUrbana.TIPO.equals(t);
        boolean parcela = Parcela.TIPO.equals(t);
        txtPisos.setDisable(!casa);
        cbEstacionamiento.setDisable(!casa);
        txtSuperficie.setDisable(!parcela);
        chkQuincho.setDisable(!parcela);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();

        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtCodigo.setDisable(false);
        txtCodigo.clear();
        txtTitulo.clear();
        txtHabitaciones.clear();
        txtBanos.clear();
        cbGama.setValue(null);

        cbEstado.setItems(FXCollections.observableArrayList("Para Remodelar", "En Reparación", "Buen Estado", "Como Nueva"));
        cbEstado.setValue("Para Remodelar");
        cbEstado.setDisable(true);

        txtPisos.clear();
        cbEstacionamiento.setValue(null);
        txtSuperficie.clear();
        chkQuincho.setSelected(false);

        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private double calcularPrecioFinal(Propiedad p) {
        int cant = 0;
        for (Propiedad item : propiedades) {
            if (item.getPropietario().getRut().equals(p.getPropietario().getRut())) {
                cant++;
            }
        }
        double total = p.calcularPrecioComercial();
        if (cant >= 3) {
            total = total * 0.90;
        }
        return total;
    }

    private void actualizarTotal() {
        double suma = 0;
        for (Propiedad p : propiedades) {
            suma = suma + calcularPrecioFinal(p);
        }
        String txt = "Total propiedades: " + propiedades.size() + " | Suma precios: " + formatoPeso(suma);

        Propiedad sel = tabla.getSelectionModel().getSelectedItem();
        if (sel != null) {
            double com = calcularPrecioFinal(sel) * 0.02;
            String apta = sel.verificarAptitudExhibicion() ? "Sí" : "No";
            txt = txt + " | Comisión: " + formatoPeso(com) + " | Apta exhibición: " + apta;
        }
        lblTotal.setText(txt);
    }

    private String siguienteEstado(String est) {
        if (est.equals("Para Remodelar")) return "En Reparación";
        if (est.equals("En Reparación")) return "Buen Estado";
        if (est.equals("Buen Estado")) return "Como Nueva";
        return null;
    }

    private String formatoPeso(double monto) {
        return String.format("$%,.0f", monto).replace(",", ".");
    }

    private void mostrarExito(String msg) {
        mostrarMensaje(msg, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String msg) {
        mostrarMensaje(msg, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String msg) {
        mostrarMensaje(msg, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String msg, String bg, String border, String color) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + bg
                + "; -fx-border-color: " + border + "; -fx-text-fill: " + color + ";");
        lblMensaje.setText(msg);
    }
}
