package com.desarrollo.reposys.service;

import com.desarrollo.reposys.dao.RecursoDAO;
import com.desarrollo.reposys.database.JPAUtil;
import com.desarrollo.reposys.model.Recurso;
import com.desarrollo.reposys.model.TipoRecurso;

import java.util.List;

public class RecursoService {

    private final RecursoDAO recursoDAO = new RecursoDAO();

    public List<Recurso> listar() {
        return JPAUtil.consulta(recursoDAO::listarTodos);
    }

    public Recurso guardar(Recurso recurso) {
        if (recurso.getNombre() == null || recurso.getNombre().isBlank()) {
            throw new ReglaNegocioException("El nombre del recurso es obligatorio.");
        }
        return JPAUtil.transaccion(em -> recursoDAO.guardar(em, recurso, recurso.getId() == null));
    }

    /** Datos iniciales: si la base está vacía crea dos hornos para poder probar. */
    public void crearRecursosPorDefecto() {
        JPAUtil.transaccionSinResultado(em -> {
            if (recursoDAO.contar(em) == 0) {
                em.persist(new Recurso("Horno 1", TipoRecurso.HORNO));
                em.persist(new Recurso("Horno 2", TipoRecurso.HORNO));
            }
        });
    }
}
