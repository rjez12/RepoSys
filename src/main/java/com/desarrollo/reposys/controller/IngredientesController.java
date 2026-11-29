package com.desarrollo.reposys.controller;

import com.desarrollo.reposys.model.Ingrediente;
import com.desarrollo.reposys.model.UnidadMedida;
import com.desarrollo.reposys.service.InventarioService;
import com.desarrollo.reposys.util.Alertas;
import com.desarrollo.reposys.util.Formato;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.math.BigDecimal;

/**
 * CRUD de ingredientes. Sirve de PLANTILLA para los demás módulos:
 * el controlador sólo lee el formulario, llama al servicio y muestra errores.
 * Ninguna regla de negocio vive aquí.
 */
public class IngredientesController {

    @FXML private TableView<Ingrediente> tabla;
    @FXML private TableColumn<Ingrediente, String> colNombre;
    @FXML private TableColumn<Ingrediente, String> colUnidad;
    @FXML private TableColumn<Ingrediente, String> colStock;
    @FXML private TableColumn<Ingrediente, String> colMinimo;
    @FXML private TableColumn<Ingrediente, String> colCosto;

    @FXML private TextField txtNombre;
    @FXML private ComboBox<UnidadMedida> cmbUnidad;
    @FXML private TextField txtStock;
    @FXML private TextField txtMinimo;
    @FXML private TextField txtCosto;
    @FXML private TextField txtEntrada;

    private final InventarioService servicio = new InventarioService();
    private Ingrediente seleccionado;

    @FXML
    private void initialize() {
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colUnidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUnidad().getSimbolo()));
        colStock.setCellValueFactory(c -> new SimpleStringProperty(Formato.cantidad(c.getValue().getStockActual())));
        colMinimo.setCellValueFactory(c -> new SimpleStringProperty(Formato.cantidad(c.getValue().getStockMinimo())));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(Formato.cordobas(c.getValue().getCostoUnitario())));

        // Resalta en rojo los que están por debajo del mínimo
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Ingrediente i, boolean vacio) {
                super.updateItem(i, vacio);
                getStyleClass().remove("fila-alerta");
                if (!vacio && i != null && i.estaBajoMinimo()) {
                    getStyleClass().add("fila-alerta");
                }
            }
        });

        cmbUnidad.getItems().setAll(UnidadMedida.values());
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, n) -> mostrar(n));
        limpiar();
        refrescar();
    }

    @FXML
    private void guardar() {
        try {
            Ingrediente i = seleccionado != null ? seleccionado : new Ingrediente();
            i.setNombre(txtNombre.getText());
            i.setUnidad(cmbUnidad.getValue());
            i.setStockActual(Formato.leerDecimal(txtStock.getText(), "Existencia"));
            i.setStockMinimo(Formato.leerDecimal(txtMinimo.getText(), "Mínimo"));
            i.setCostoUnitario(Formato.leerDecimal(txtCosto.getText(), "Costo"));
            servicio.guardar(i);
            limpiar();
            refrescar();
        } catch (Exception e) {
            Alertas.error(e);
            refrescar();
        }
    }

    @FXML
    private void registrarEntrada() {
        if (seleccionado == null) {
            Alertas.advertencia("Seleccione un ingrediente de la tabla.");
            return;
        }
        try {
            BigDecimal cantidad = Formato.leerDecimal(txtEntrada.getText(), "Cantidad comprada");
            servicio.registrarEntrada(seleccionado.getId(), cantidad, null);
            txtEntrada.clear();
            refrescar();
        } catch (Exception e) {
            Alertas.error(e);
        }
    }

    @FXML
    private void eliminar() {
        if (seleccionado == null) {
            Alertas.advertencia("Seleccione un ingrediente de la tabla.");
            return;
        }
        if (Alertas.confirmar("¿Eliminar \"" + seleccionado.getNombre() + "\"? Si una receta lo usa, sólo se desactivará.")) {
            try {
                servicio.eliminar(seleccionado.getId());
                limpiar();
                refrescar();
            } catch (Exception e) {
                Alertas.error(e);
            }
        }
    }

    @FXML
    private void limpiar() {
        seleccionado = null;
        tabla.getSelectionModel().clearSelection();
        txtNombre.clear();
        cmbUnidad.setValue(UnidadMedida.GRAMO);
        txtStock.setText("0");
        txtMinimo.setText("0");
        txtCosto.setText("0");
    }

    private void mostrar(Ingrediente i) {
        if (i == null) {
            return;
        }
        seleccionado = i;
        txtNombre.setText(i.getNombre());
        cmbUnidad.setValue(i.getUnidad());
        txtStock.setText(i.getStockActual().toPlainString());
        txtMinimo.setText(i.getStockMinimo().toPlainString());
        txtCosto.setText(i.getCostoUnitario().toPlainString());
    }

    private void refrescar() {
        try {
            tabla.getItems().setAll(servicio.listarActivos());
        } catch (Exception e) {
            tabla.setPlaceholder(new Label("Sin conexión a la base de datos"));
        }
    }
}
