package com.desarrollo.reposys.dao;

import com.desarrollo.reposys.model.Recurso;
import com.desarrollo.reposys.model.TipoRecurso;
import jakarta.persistence.EntityManager;

import java.util.List;

public class RecursoDAO extends GenericDAO<Recurso, Long> {

    public RecursoDAO() {
        super(Recurso.class);
    }

    public List<Recurso> listarActivosPorTipo(EntityManager em, TipoRecurso tipo) {
        return em.createQuery("""
                        SELECT r FROM Recurso r
                        WHERE r.activo = true AND r.tipo = :tipo
                        ORDER BY r.nombre""", Recurso.class)
                .setParameter("tipo", tipo)
                .getResultList();
    }

    public long contar(EntityManager em) {
        return em.createQuery("SELECT COUNT(r) FROM Recurso r", Long.class).getSingleResult();
    }
}
