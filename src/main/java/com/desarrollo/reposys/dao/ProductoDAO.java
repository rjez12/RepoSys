package com.desarrollo.reposys.dao;

import com.desarrollo.reposys.model.Producto;
import jakarta.persistence.EntityManager;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class ProductoDAO extends GenericDAO<Producto, Long> {

    public ProductoDAO() {
        super(Producto.class);
    }

    public List<Producto> listarActivosConReceta(EntityManager em) {
        return em.createQuery("""
                        SELECT DISTINCT p FROM Producto p
                        LEFT JOIN FETCH p.receta r
                        LEFT JOIN FETCH r.ingrediente
                        WHERE p.activo = true
                        ORDER BY p.nombre""", Producto.class)
                .getResultList();
    }

    public Optional<Producto> buscarConReceta(EntityManager em, Long id) {
        return em.createQuery("""
                        SELECT p FROM Producto p
                        LEFT JOIN FETCH p.receta r
                        LEFT JOIN FETCH r.ingrediente
                        WHERE p.id = :id""", Producto.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    /** Carga las recetas de varios productos en el contexto de persistencia actual. */
    public void cargarRecetas(EntityManager em, Collection<Long> ids) {
        if (ids.isEmpty()) {
            return;
        }
        em.createQuery("""
                        SELECT DISTINCT p FROM Producto p
                        LEFT JOIN FETCH p.receta r
                        LEFT JOIN FETCH r.ingrediente
                        WHERE p.id IN :ids""", Producto.class)
                .setParameter("ids", ids)
                .getResultList();
    }
}
