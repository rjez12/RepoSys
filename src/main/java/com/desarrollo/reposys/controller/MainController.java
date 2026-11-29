package com.desarrollo.reposys.controller;

import com.desarrollo.reposys.ReposysApplication;
import com.desarrollo.reposys.util.Alertas;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;

/** Ventana principal: menú lateral que carga cada módulo en el centro. */
public class MainController {

    @FXML private BorderPane raiz;
    @FXML private VBox menu;

    @FXML
    private void initialize() {
        abrir("inicio-view.fxml", "Inicio", null);
    }

    // Persona 1 (Jesser): pedidos, clientes y pagos
    @FXML private void irInicio(javafx.event.ActionEvent e) { abrir("inicio-view.fxml", "Inicio", e); }
    @FXML private void irPedidos(javafx.event.ActionEvent e) { abrir("pedidos-view.fxml", "Pedidos — Jesser", e); }
    @FXML private void irClientes(javafx.event.ActionEvent e) { abrir("clientes-view.fxml", "Clientes — Jesser", e); }
    @FXML private void irPagos(javafx.event.ActionEvent e) { abrir("pagos-view.fxml", "Pagos — Jesser", e); }

    // Persona 2 (Jimmy): producción e inventario
    @FXML private void irIngredientes(javafx.event.ActionEvent e) { abrir("ingredientes-view.fxml", "Ingredientes — Jimmy", e); }
    @FXML private void irProductos(javafx.event.ActionEvent e) { abrir("productos-view.fxml", "Productos y recetas — Jimmy", e); }
    @FXML private void irPlanificacion(javafx.event.ActionEvent e) { abrir("planificacion-view.fxml", "Planificación — Jimmy", e); }
    @FXML private void irCompras(javafx.event.ActionEvent e) { abrir("compras-view.fxml", "Lista de compras — Jimmy", e); }

    private void abrir(String fxml, String titulo, javafx.event.ActionEvent evento) {
        marcarActivo(evento);
        URL recurso = ReposysApplication.class.getResource("views/" + fxml);
        if (recurso == null) {
            raiz.setCenter(enConstruccion(titulo));
            return;
        }
        try {
            Node vista = FXMLLoader.load(recurso);
            raiz.setCenter(vista);
        } catch (Exception ex) {
            Alertas.error(ex);
        }
    }

    private void marcarActivo(javafx.event.ActionEvent evento) {
        List<Node> botones = menu.getChildren();
        botones.forEach(b -> b.getStyleClass().remove("activo"));
        if (evento != null && evento.getSource() instanceof Button b) {
            b.getStyleClass().add("activo");
        } else if (!botones.isEmpty()) {
            botones.stream().filter(b -> b instanceof Button).findFirst()
                    .ifPresent(b -> b.getStyleClass().add("activo"));
        }
    }

    private Node enConstruccion(String titulo) {
        Label t = new Label(titulo);
        t.getStyleClass().add("titulo");
        Label m = new Label("Módulo pendiente de desarrollar. Ver DIVISION_TRABAJO.md");
        VBox caja = new VBox(10, t, m);
        caja.setAlignment(Pos.CENTER);
        return caja;
    }
}
