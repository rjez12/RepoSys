package com.desarrollo.reposys.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PedidoTest {

    private Producto producto(String nombre, String precio, int porHorneada) {
        Producto p = new Producto();
        p.setNombre(nombre);
        p.setPrecioVenta(new BigDecimal(precio));
        p.setUnidadesPorHorneada(porHorneada);
        return p;
    }

    @Test
    void totalYSaldoSeCalculanConLosPagos() {
        Pedido pedido = new Pedido();
        pedido.agregarDetalle(producto("Pastel", "800", 1), 2, "Feliz cumpleaños");
        pedido.agregarDetalle(producto("Galletas", "25", 12), 10, null);
        pedido.getPagos().add(new Pago(pedido, new BigDecimal("500"), MetodoPago.EFECTIVO, null));

        assertEquals(0, new BigDecimal("1850").compareTo(pedido.getTotal()));
        assertEquals(0, new BigDecimal("1350").compareTo(pedido.getSaldo()));
    }

    @Test
    void horneadasRedondeanHaciaArriba() {
        Producto galletas = producto("Galletas", "25", 12);
        assertEquals(1, galletas.horneadasPara(12));
        assertEquals(2, galletas.horneadasPara(13));
    }

    @Test
    void transicionesDeEstado() {
        assertTrue(EstadoPedido.PENDIENTE.puedePasarA(EstadoPedido.CONFIRMADO));
        assertFalse(EstadoPedido.PENDIENTE.puedePasarA(EstadoPedido.ENTREGADO));
        assertFalse(EstadoPedido.ENTREGADO.puedePasarA(EstadoPedido.CANCELADO));
        assertFalse(EstadoPedido.EN_PRODUCCION.puedePasarA(EstadoPedido.CANCELADO));
    }
}
