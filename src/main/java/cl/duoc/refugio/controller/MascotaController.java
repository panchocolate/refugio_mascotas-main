package cl.duoc.refugio.controller;

import cl.duoc.refugio.model.Gato;
import cl.duoc.refugio.model.Mascota;
import cl.duoc.refugio.model.Perro;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

public class MascotaController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Mascota> tblMascotas;
    @FXML private TableColumn<Mascota, String> colCodigo;
    @FXML private TableColumn<Mascota, String> colNombre;
    @FXML private TableColumn<Mascota, String> colTipo;
    @FXML private TableColumn<Mascota, String> colResultado;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private VBox boxPerro;
    @FXML private TextField txtPesoPerro;

    @FXML private VBox boxGato;
    @FXML private TextField txtPesoGato;

    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;

    @FXML private Label lblMensaje;

    private final ObservableList<Mascota> listaMascotas = FXCollections.observableArrayList();
    private FilteredList<Mascota> listaFiltrada;
    private Mascota mascotaSeleccionada = null;
    private boolean confirmarEliminacion = false;
    private long secuencialId = 1L;

    @FXML
    public void initialize() {
        // 1. Configurar columnas de la tabla
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colNombre.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombre()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo_Mascota()));
        colResultado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().obtenerPlazoSeguimiento()));

        // 2. Datos iniciales de prueba (igual que en Main.java)
        listaMascotas.add(new Perro(secuencialId++, "A-01", "Firulais", new BigDecimal("12.5")));
        listaMascotas.add(new Gato(secuencialId++, "B-02", "Mimi", new BigDecimal("4.2")));

        // 3. Configurar búsqueda en tiempo real
        listaFiltrada = new FilteredList<>(listaMascotas, p -> true);
        tblMascotas.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            listaFiltrada.setPredicate(mascota -> {
                if (filtro.isEmpty()) return true;
                return mascota.getCodigo().toLowerCase().contains(filtro)
                        || mascota.getNombre().toLowerCase().contains(filtro);
            });
        });

        // 4. Configurar ComboBox y campos dinámicos
        cmbTipo.setItems(FXCollections.observableArrayList("Perro", "Gato"));
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarCamposDinamicos(newVal));

        // 5. Listener al seleccionar una fila en la tabla
        tblMascotas.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            confirmarEliminacion = false;
            if (newSel != null) {
                cargarMascotaEnFormulario(newSel);
            }
        });

        limpiarFormulario();
    }

    private void actualizarCamposDinamicos(String tipo) {
        boolean esPerro = "Perro".equals(tipo);
        boolean esGato = "Gato".equals(tipo);

        boxPerro.setVisible(esPerro);
        boxPerro.setManaged(esPerro);

        boxGato.setVisible(esGato);
        boxGato.setManaged(esGato);
    }

    private void cargarMascotaEnFormulario(Mascota mascota) {
        mascotaSeleccionada = mascota;
        txtCodigo.setText(mascota.getCodigo());
        txtNombre.setText(mascota.getNombre());
        cmbTipo.setValue(mascota.getTipo_Mascota());

        if (mascota instanceof Perro perro) {
            txtPesoPerro.setText(perro.getPesoKg().toPlainString());
            txtPesoGato.clear();
        } else if (mascota instanceof Gato gato) {
            txtPesoGato.setText(gato.getPesoKg().toPlainString());
            txtPesoPerro.clear();
        }
        mostrarMensaje("", false);
    }

    @FXML
    private void onNuevo() {
        tblMascotas.getSelectionModel().clearSelection();
        limpiarFormulario();
        txtCodigo.requestFocus();
    }

    @FXML
    private void onGuardar() {
        confirmarEliminacion = false;
        try {
            String codigo = txtCodigo.getText();
            String nombre = txtNombre.getText();
            String tipo = cmbTipo.getValue();

            if (tipo == null || tipo.isBlank()) {
                mostrarMensaje("Debe seleccionar un tipo de mascota.", true);
                return;
            }

            // Validar código duplicado
            for (Mascota m : listaMascotas) {
                if (m != mascotaSeleccionada && m.getCodigo().equalsIgnoreCase(codigo.trim())) {
                    mostrarMensaje("Ya existe una mascota con el código " + codigo.trim() + ".", true);
                    return;
                }
            }

            BigDecimal peso = leerPeso(tipo);

            if (mascotaSeleccionada == null) {
                // Crear nuevo registro
                Mascota nueva = crearInstanciaMascota(secuencialId++, codigo, nombre, tipo, peso);
                listaMascotas.add(nueva);
                limpiarFormulario();
                mostrarMensaje("Mascota registrada correctamente.", false);
            } else {
                // Actualizar registro existente
                int indice = listaMascotas.indexOf(mascotaSeleccionada);
                if (mascotaSeleccionada.getTipo_Mascota().equals(tipo)) {
                    mascotaSeleccionada.setCodigo(codigo);
                    mascotaSeleccionada.setNombre(nombre);
                    if (mascotaSeleccionada instanceof Perro p) p.setPesoKg(peso);
                    if (mascotaSeleccionada instanceof Gato g) g.setPesoKg(peso);
                    tblMascotas.refresh();
                } else {
                    // Si cambió de Perro a Gato o viceversa, se reemplaza la instancia
                    Mascota reemplazo = crearInstanciaMascota(mascotaSeleccionada.getId(), codigo, nombre, tipo, peso);
                    listaMascotas.set(indice, reemplazo);
                }
                tblMascotas.getSelectionModel().clearSelection();
                limpiarFormulario();
                mostrarMensaje("Mascota actualizada correctamente.", false);
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("El peso debe ser un número válido (ej: 12.5).", true);
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onCancelar() {
        tblMascotas.getSelectionModel().clearSelection();
        limpiarFormulario();
    }

    @FXML
    private void onEliminar() {
        if (mascotaSeleccionada == null) {
            mostrarMensaje("Seleccione una mascota de la tabla para eliminar.", true);
            return;
        }

        // Confirmación en la misma vista usando lblMensaje
        if (!confirmarEliminacion) {
            confirmarEliminacion = true;
            mostrarMensaje("Presione 'Eliminar' nuevamente para confirmar borrar a " + mascotaSeleccionada.getNombre() + ".", true);
            return;
        }

        listaMascotas.remove(mascotaSeleccionada);
        tblMascotas.getSelectionModel().clearSelection();
        limpiarFormulario();
        mostrarMensaje("Mascota eliminada.", false);
    }

    private BigDecimal leerPeso(String tipo) {
        String textoPeso = "Perro".equals(tipo) ? txtPesoPerro.getText() : txtPesoGato.getText();
        if (textoPeso == null || textoPeso.isBlank()) {
            throw new IllegalArgumentException("El peso es obligatorio.");
        }
        return new BigDecimal(textoPeso.trim().replace(",", "."));
    }

    private Mascota crearInstanciaMascota(long id, String codigo, String nombre, String tipo, BigDecimal peso) {
        if ("Perro".equals(tipo)) {
            return new Perro(id, codigo, nombre, peso);
        }
        return new Gato(id, codigo, nombre, peso);
    }

    private void limpiarFormulario() {
        mascotaSeleccionada = null;
        confirmarEliminacion = false;
        txtCodigo.clear();
        txtNombre.clear();
        cmbTipo.setValue(null);
        txtPesoPerro.clear();
        txtPesoGato.clear();
        actualizarCamposDinamicos(null);
        mostrarMensaje("", false);
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #27ae60;");
    }
}