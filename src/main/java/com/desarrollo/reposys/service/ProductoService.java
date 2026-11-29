package com.desarrollo.reposys.service;

import com.desarrollo.reposys.dao.ProductoDAO;
import com.desarrollo.reposys.database.JPAUtil;
import com.desarrollo.reposys.model.Ingrediente;
import com.desarrollo.reposys.model.ItemReceta;
import com.desarrollo.reposys.model.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Productos y sus recetas; calcula el costo estimado a partir de los ingredientes. */
public class ProductoService {

    private final ProductoDAO productoDAO = new ProductoDAO();

    public List<Producto> listarActivos() {
        return JPAUtil.consulta(productoDAO::listarActivosConReceta);
    }

    public Producto guardar(Producto producto) {
        validar(producto);
        return JPAUtil.transaccion(em -> {
            // Re-asocia los ingredientes con la sesión actual para evitar entidades "detached"
            for (ItemReceta item : producto.getReceta()) {
                item.setProducto(producto);
                item.setIngrediente(em.find(Ingrediente.class, item.getIngrediente().getId()));
            }
            return productoDAO.guardar(em, producto, producto.getId() == null);
        });
    }

    public void desactivar(Long id) {
        JPAUtil.transaccionSinResultado(em -> productoDAO.buscarPorId(em, id).ifPresent(p -> p.setActivo(false)));
    }

    /** Costo de ingredientes de UNA unidad del producto (requiere receta cargada). */
    public static BigDecimal costoUnitario(Producto producto) {
        return producto.getReceta().stream()
                .map(i -> i.getCantidad().multiply(i.getIngrediente().getCostoUnitario()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** Margen de ganancia en porcentaje sobre el precio de venta. */
    public static BigDecimal margenPorcentaje(Producto producto) {
        if (producto.getPrecioVenta().signum() == 0) {
            return BigDecimal.ZERO;
        }
        return producto.getPrecioVenta().subtract(costoUnitario(producto))
                .multiply(BigDecimal.valueOf(100))
                .divide(producto.getPrecioVenta(), 1, RoundingMode.HALF_UP);
    }

    private void validar(Producto p) {
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre del producto es obligatorio.");
        }
        if (p.getPrecioVenta() == null || p.getPrecioVenta().signum() < 0) {
            throw new ReglaNegocioException("El precio de venta no puede ser negativo.");
        }
        if (p.getMinutosPreparacion() < 0 || p.getMinutosHorno() < 0) {
            throw new ReglaNegocioException("Los tiempos no pueden ser negativos.");
        }
        if (p.getUnidadesPorHorneada() < 1) {
            throw new ReglaNegocioException("Debe caber al menos una unidad por horneada.");
        }
        if (p.getReceta().isEmpty()) {
            throw new ReglaNegocioException("La receta necesita al menos un ingrediente.");
        }
        Set<Long> vistos = new HashSet<>();
        for (ItemReceta item : p.getReceta()) {
            if (item.getCantidad() == null || item.getCantidad().signum() <= 0) {
                throw new ReglaNegocioException("Las cantidades de la receta deben ser mayores que cero.");
            }
            if (!vistos.add(item.getIngrediente().getId())) {
                throw new ReglaNegocioException(item.getIngrediente().getNombre() + " aparece dos veces en la receta.");
            }
        }
    }
}
