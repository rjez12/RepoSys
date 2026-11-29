package com.desarrollo.reposys.dao;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD comunes. Los DAO reciben el EntityManager desde el servicio,
 * que es quien decide dónde empieza y termina la transacción (ver JPAUtil).
 */
public abstract class GenericDAO<T, ID> {

    private final Class<T> clase;

    protected GenericDAO(Class<T> clase) {
        this.clase = clase;
    }

    public Optional<T> buscarPorId(EntityManager em, ID id) {
        return Optional.ofNullable(em.find(clase, id));
    }

    public List<T> listarTodos(EntityManager em) {
        return em.createQuery("SELECT e FROM " + clase.getSimpleName() + " e", clase).getResultList();
    }

    /** Inserta si es nuevo, actualiza si ya existe. Devuelve la instancia administrada. */
    public T guardar(EntityManager em, T entidad, boolean esNuevo) {
        if (esNuevo) {
            em.persist(entidad);
            return entidad;
        }
        return em.merge(entidad);
    }

    public void eliminar(EntityManager em, ID id) {
        T entidad = em.find(clase, id);
        if (entidad != null) {
            em.remove(entidad);
        }
    }
}
