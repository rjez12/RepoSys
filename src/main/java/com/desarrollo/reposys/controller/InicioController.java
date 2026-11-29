package com.desarrollo.reposys.controller;

import com.desarrollo.reposys.api.TipoCambio;
import com.desarrollo.reposys.api.TipoCambioApiClient;
import com.desarrollo.reposys.service.InventarioService;
import com.desarrollo.reposys.service.PedidoService;
import com.desarrollo.reposys.service.ResumenPedido;
import com.desarrollo.reposys.util.Formato;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.beans.property.SimpleStringProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Panel de inicio: pendientes de hoy, saldo por cobrar, alertas de inventario y tipo de cambio (API). */
public class InicioController {

    private static final TipoCambioApiClient API = new TipoCambioApiClient();

    @FXML private Label lblPendientes;
    @FXML private Label lblHoy;
    @FXML private Label lblPorCobrar;
    @FXML private Label lblBajoMinimo;
    @FXML private Label lblTipoCambio;
    @FXML private TableView<ResumenPedido> tablaProximos;
    @FXML private TableColumn<ResumenPedido, String> colId;
    @FXML private TableColumn<ResumenPedido, String> colCliente;
    @FXML private TableColumn<ResumenPedido, String> colEntrega;
    @FXML private TableColumn<ResumenPedido, String> colEstado;
    @FXML private TableColumn<ResumenPedido, String> colSaldo;

    private final PedidoService pedidoService = new PedidoService();
    private final InventarioService inventarioService = new InventarioService();

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().id()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().cliente()));
        colEntrega.setCellValueFactory(c -> new SimpleStringProperty(Formato.fechaHora(c.getValue().fechaEntrega())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().estado().name()));
        colSaldo.setCellValueFactory(c -> new SimpleStringProperty(Formato.cordobas(c.getValue().saldo())));
        cargarResumen();
        cargarTipoCambio();
    }

    private void cargarResumen() {
        try {
            List<ResumenPedido> pendientes = pedidoService.listarPendientes();
            LocalDate hoy = LocalDate.now();
            lblPendientes.setText(String.valueOf(pendientes.size()));
            lblHoy.setText(String.valueOf(pendientes.stream()
                    .filter(p -> p.fechaEntrega().toLocalDate().equals(hoy)).count()));
            lblPorCobrar.setText(Formato.cordobas(pendientes.stream()
                    .map(ResumenPedido::saldo).reduce(BigDecimal.ZERO, BigDecimal::add)));
            lblBajoMinimo.setText(String.valueOf(inventarioService.listarBajoMinimo().size()));
            tablaProximos.getItems().setAll(pendientes.stream().limit(15).toList());
        } catch (Exception e) {
            lblPendientes.setText("—");
            tablaProximos.setPlaceholder(new Label("Sin conexión a la base de datos"));
        }
    }

    /** La API se consulta en segundo plano para no congelar la ventana. */
    private void cargarTipoCambio() {
        lblTipoCambio.setText("Consultando...");
        Task<TipoCambio> tarea = new Task<>() {
            @Override
            protected TipoCambio call() {
                return API.obtener();
            }
        };
        tarea.setOnSucceeded(e -> {
            TipoCambio tc = tarea.getValue();
            lblTipoCambio.setText("1 US$ = C$ " + tc.cordobasPorDolar()
                    + (tc.enLinea() ? "  (en línea)" : "  (sin conexión, valor de respaldo)"));
        });
        Thread hilo = new Thread(tarea, "tipo-cambio");
        hilo.setDaemon(true);
        hilo.start();
    }
}
