package com.brickbreak.dao;

import com.brickbreak.entity.Score;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.List;

/**
 * Objeto de acceso a datos (DAO) para gestionar la persistencia y consulta
 * de entidades {@link Score} mediante JPA/Hibernate en SQLite.
 */
public class ScoreDAO extends AbstractDAO<Score> {

    /**
     * Crea una instancia de {@code ScoreDAO} con la fábrica de gestores de persistencia.
     *
     * @param factory fábrica de {@link EntityManagerFactory} configurada para el proyecto.
     */
    public ScoreDAO(EntityManagerFactory factory) {
        super(factory);
    }

    /**
     * Inserta una nueva puntuación dentro de una transacción.
     *
     * @param score entidad {@link Score} a persistir.
     */
    public void insert(Score score) {
        executeTransaction(em -> em.persist(score));
    }

    /**
     * Registra una puntuación con el nombre del jugador, puntaje y la fecha actual.
     *
     * @param playerName nombre del jugador.
     * @param score      puntaje obtenido.
     */
    public void registrarPuntuacion(String playerName, int score) {
        Score nuevo = new Score(playerName, score, LocalDate.now().toString());
        insert(nuevo);
    }

    /**
     * Obtiene las 5 puntuaciones más altas ordenadas de forma descendente.
     *
     * @return lista con hasta 5 registros {@link Score}.
     */
    public List<Score> getTop5Scores() {
        try (EntityManager em = factory.createEntityManager()) {
            TypedQuery<Score> query = em.createQuery(
                    "SELECT s FROM Score s ORDER BY s.score DESC", Score.class);
            query.setMaxResults(5);
            return query.getResultList();
        }
    }

    /**
     * Obtiene todas las puntuaciones registradas ordenadas de mayor a menor puntaje.
     *
     * @return lista completa de registros {@link Score}.
     */
    public List<Score> getAllScores() {
        try (EntityManager em = factory.createEntityManager()) {
            TypedQuery<Score> query = em.createQuery(
                    "SELECT s FROM Score s ORDER BY s.score DESC", Score.class);
            return query.getResultList();
        }
    }

    /**
     * Actualiza una puntuación existente dentro de una transacción.
     *
     * @param score entidad {@link Score} con los datos modificados.
     */
    public void actualizarPuntuacion(Score score) {
        executeTransaction(em -> em.merge(score));
    }

    /**
     * Elimina todos los registros de puntuaciones usando una consulta directa.
     */
    public void limpiarScores() {
        executeTransaction(em -> em.createQuery("DELETE FROM Score").executeUpdate());
    }

    /**
     * Vacía completamente la tabla de puntuaciones dentro de una transacción.
     */
    public void truncateScores() {
        executeTransaction(em -> em.createQuery("DELETE FROM Score s").executeUpdate());
    }
}