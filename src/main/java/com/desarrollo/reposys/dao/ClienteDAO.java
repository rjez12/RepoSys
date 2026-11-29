package com.desarrollo.reposys.dao;

import com.desarrollo.reposys.model.Cliente;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ClienteDAO extends GenericDAO<Cliente, Long> {

    public ClienteDAO() {
        super(Cliente.class);
    }

    public List<Cliente> buscar(EntityManager em, String texto) {
        return em.createQuery("""
                        SELECT c FROM Cliente c
                        WHERE LOWER(c.nombre) LIKE :t OR c.telefono LIKE :t
                        ORDER BY c.nombre""", Cliente.class)
                .setParameter("t", "%" + texto.toLowerCase().trim() + "%")
                .getResultList();
    }

    public List<Cliente> listarOrdenados(EntityManager em) {
        return em.createQuery("SELECT c FROM Cliente c ORDER BY c.nombre", Cliente.class).getResultList();
    }
}
