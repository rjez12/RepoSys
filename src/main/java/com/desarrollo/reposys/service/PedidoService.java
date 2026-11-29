package com.desarrollo.reposys.service;

import com.desarrollo.reposys.dao.PedidoDAO;
import com.desarrollo.reposys.database.JPAUtil;
import com.desarrollo.reposys.model.*;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Registro y ciclo de vida de pedidos.
 *
 * Flujo: registrar (PENDIENTE) → verificar → confirmar (descuenta insumos y reserva horno)
 *        → EN_PRODUCCION → LISTO → ENTREGADO.  Cancelar un pedido confirmado devuelve insumos.
 */
public class PedidoService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final InventarioService inventario = new InventarioService();
    private final PlanificacionService planificacion = new PlanificacionService();

    public Pedido registrar(Pedido pedido) {
        validarNuevo(pedido);
        return JPAUtil.transaccion(em -> {
            pedido.setCliente(em.find(Cliente.class, pedido.getCliente().getId()));
            for (DetallePedido d : pedido.getDetalles()) {
                d.setPedido(pedido);
                d.setProducto(em.find(Producto.class, d.getProducto().getId()));
            }
            pedido.setEstado(EstadoPedido.PENDIENTE);
            pedido.setFechaRegistro(LocalDateTime.now());
            em.persist(pedido);
            return pedido;
        });
    }

    public List<ResumenPedido> listar(Collection<EstadoPedido> estados) {
        return JPAUtil.consulta(em -> pedidoDAO.listarPorEstados(em, estados).stream()
                .map(p -> new ResumenPedido(p.getId(), p.getCliente().getNombre(), p.getFechaEntrega(),
                        p.getEstado(), p.getTotal(), p.getTotalPagado(), p.getSaldo()))
                .toList());
    }

    public List<ResumenPedido> listarPendientes() {
        return listar(List.of(EstadoPedido.PENDIENTE, EstadoPedido.CONFIRMADO,
                EstadoPedido.EN_PRODUCCION, EstadoPedido.LISTO));
    }

    /** Pedido con detalles, recetas y pagos cargados (para mostrar el detalle). */
    public Pedido buscarCompleto(Long id) {
        return JPAUtil.consulta(em -> cargar(em, id));
    }

    /** Revisa insumos y horario SIN modificar nada. */
    public VerificacionPedido verificar(Long pedidoId) {
        return JPAUtil.consulta(em -> verificar(em, cargar(em, pedidoId)));
    }

    /** Confirma sólo si hay insumos y horario; si no, lanza ReglaNegocioException con el motivo. */
    public VerificacionPedido confirmar(Long pedidoId) {
        return JPAUtil.transaccion(em -> {
            Pedido pedido = cargar(em, pedidoId);
            if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
                throw new ReglaNegocioException("Sólo se pueden confirmar pedidos pendientes.");
            }
            VerificacionPedido v = verificar(em, pedido);
            if (!v.faltantes().isEmpty()) {
                throw new ReglaNegocioException("Faltan ingredientes: " + v.faltantes().stream()
                        .map(r -> r.ingrediente().getNombre() + " (" + r.faltante().stripTrailingZeros().toPlainString()
                                + " " + r.ingrediente().getUnidad().getSimbolo() + ")")
                        .collect(Collectors.joining(", ")));
            }
            if (!v.planificacion().tieneHorario()) {
                String alternativas = v.planificacion().alternativas().isEmpty()
                        ? "No se encontraron horarios alternativos."
                        : "Horarios de entrega posibles: " + v.planificacion().alternativas().stream()
                                .map(FMT::format).collect(Collectors.joining(", "));
                throw new ReglaNegocioException(v.planificacion().mensaje() + "\n" + alternativas);
            }
            inventario.descontar(em, v.requerimientos());
            v.planificacion().tareas().forEach(em::persist);
            pedido.setEstado(EstadoPedido.CONFIRMADO);
            return v;
        });
    }

    /** Acepta una de las alternativas: cambia la fecha de entrega de un pedido pendiente. */
    public void reprogramarEntrega(Long pedidoId, LocalDateTime nuevaEntrega) {
        if (nuevaEntrega == null || nuevaEntrega.isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("La nueva fecha de entrega debe ser futura.");
        }
        JPAUtil.transaccionSinResultado(em -> {
            Pedido p = em.find(Pedido.class, pedidoId);
            if (p.getEstado() != EstadoPedido.PENDIENTE) {
                throw new ReglaNegocioException("Sólo se reprograman pedidos pendientes.");
            }
            p.setFechaEntrega(nuevaEntrega);
        });
    }

    public void cambiarEstado(Long pedidoId, EstadoPedido nuevo) {
        if (nuevo == EstadoPedido.CONFIRMADO) {
            confirmar(pedidoId);
            return;
        }
        JPAUtil.transaccionSinResultado(em -> {
            Pedido pedido = cargar(em, pedidoId);
            EstadoPedido actual = pedido.getEstado();
            if (!actual.puedePasarA(nuevo)) {
                throw new ReglaNegocioException("No se puede pasar de " + actual + " a " + nuevo + ".");
            }
            switch (nuevo) {
                case CANCELADO -> {
                    if (actual == EstadoPedido.CONFIRMADO) {
                        inventario.devolver(em, inventario.calcularRequerimientos(List.of(pedido)));
                    }
                    planificacion.eliminarTareasDe(em, pedido.getId());
                }
                case LISTO -> planificacion.completarTareasDe(pedido, em);
                case ENTREGADO -> {
                    if (pedido.getSaldo().signum() > 0) {
                        throw new ReglaNegocioException("El pedido tiene saldo pendiente de C$ "
                                + pedido.getSaldo() + ". Registre el pago antes de entregarlo.");
                    }
                }
                default -> { }
            }
            pedido.setEstado(nuevo);
        });
    }

    private VerificacionPedido verificar(EntityManager em, Pedido pedido) {
        List<RequerimientoIngrediente> req = inventario.calcularRequerimientos(List.of(pedido));
        BigDecimal costo = req.stream().map(RequerimientoIngrediente::costo).reduce(BigDecimal.ZERO, BigDecimal::add);
        ResultadoPlanificacion plan = planificacion.planificar(em, pedido, LocalDateTime.now());
        return new VerificacionPedido(pedido.getId(), pedido.getTotal(), costo, req, plan);
    }

    private Pedido cargar(EntityManager em, Long id) {
        return pedidoDAO.buscarCompleto(em, id)
                .orElseThrow(() -> new ReglaNegocioException("El pedido #" + id + " no existe."));
    }

    private void validarNuevo(Pedido p) {
        if (p.getCliente() == null || p.getCliente().getId() == null) {
            throw new ReglaNegocioException("Seleccione un cliente.");
        }
        if (p.getFechaEntrega() == null || p.getFechaEntrega().isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("La fecha de entrega debe ser futura.");
        }
        if (p.getDetalles().isEmpty()) {
            throw new ReglaNegocioException("Agregue al menos un producto al pedido.");
        }
        for (DetallePedido d : p.getDetalles()) {
            if (d.getCantidad() <= 0) {
                throw new ReglaNegocioException("Las cantidades deben ser mayores que cero.");
            }
        }
    }
}
