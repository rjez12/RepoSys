package com.desarrollo.reposys.database;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Punto único de acceso a la base de datos.
 *
 * Los servicios NO abren ni cierran EntityManager a mano: usan
 * {@link #transaccion(Function)} para operaciones que escriben y
 * {@link #consulta(Function)} para lecturas. Así una regla de negocio que toca
 * varias tablas (por ejemplo, confirmar un pedido) queda en una sola transacción.
 */
public final class JPAUtil {

    private static final String UNIDAD_PERSISTENCIA = "reposysPU";
    private static EntityManagerFactory emf;

    private JPAUtil() {
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory(UNIDAD_PERSISTENCIA, sobrescriturasDesdeEntorno());
        }
        return emf;
    }

    /** Permite que cada integrante use su propia contraseña sin editar persistence.xml. */
    private static Map<String, String> sobrescrituras;

    private static Map<String, String> sobrescriturasDesdeEntorno() {
        if (sobrescrituras == null) {
            sobrescrituras = new HashMap<>();
            copiar("REPOSYS_DB_URL", "jakarta.persistence.jdbc.url");
            copiar("REPOSYS_DB_USER", "jakarta.persistence.jdbc.user");
            copiar("REPOSYS_DB_PASSWORD", "jakarta.persistence.jdbc.password");
        }
        return sobrescrituras;
    }

    private static void copiar(String variable, String propiedad) {
        String valor = System.getenv(variable);
        if (valor != null && !valor.isBlank()) {
            sobrescrituras.put(propiedad, valor);
        }
    }

    /** Ejecuta un bloque de lectura y devuelve su resultado. */
    public static <T> T consulta(Function<EntityManager, T> bloque) {
        EntityManager em = getEntityManagerFactory().createEntityManager();
        try {
            return bloque.apply(em);
        } finally {
            em.close();
        }
    }

    /** Ejecuta un bloque dentro de una transacción; hace rollback si algo falla. */
    public static <T> T transaccion(Function<EntityManager, T> bloque) {
        EntityManager em = getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T resultado = bloque.apply(em);
            tx.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public static void transaccionSinResultado(Consumer<EntityManager> bloque) {
        transaccion(em -> {
            bloque.accept(em);
            return null;
        });
    }

    public static synchronized void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }
}
