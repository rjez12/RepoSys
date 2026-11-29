package com.desarrollo.reposys.dao;

import com.desarrollo.reposys.model.Ingrediente;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class IngredienteDAO extends GenericDAO<Ingrediente, Long> {

    public IngredienteDAO() {
        super(Ingrediente.class);
    }

    public List<Ingrediente> listarActivos(EntityManager em) {
        return em.createQuery("SELECT i FROM Ingrediente i WHERE i.activo = true ORDER BY i.nombre", Ingrediente.class)
                .getResultList();
    }

    public Optional<Ingrediente> buscarPorNombre(EntityManager em, String nombre) {
        return em.createQuery("SELECT i FROM Ingrediente i WHERE LOWER(i.nombre) = :n", Ingrediente.class)
                .setParameter("n", nombre.toLowerCase().trim())
                .getResultStream()
                .findFirst();
    }

    public List<Ingrediente> listarBajoMinimo(EntityManager em) {
        return em.createQuery("""
                        SELECT i FROM Ingrediente i
                        WHERE i.activo = true AND i.stockActual < i.stockMinimo
                        ORDER BY i.nombre""", Ingrediente.class)
                .getResultList();
    }

    /** ¿Alguna receta usa este ingrediente? (para no borrarlo, sólo desactivarlo) */
    public boolean estaEnUso(EntityManager em, Long ingredienteId) {
        Long total = em.createQuery("SELECT COUNT(r) FROM ItemReceta r WHERE r.ingrediente.id = :id", Long.class)
                .setParameter("id", ingredienteId)
                .getSingleResult();
        return total > 0;
    }
}
