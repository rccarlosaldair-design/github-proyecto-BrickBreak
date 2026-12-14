package com.brickbreak.service;

import com.brickbreak.dao.ScoreDAO;
import com.brickbreak.entity.Score;

import java.util.List;

/**
 * Servicio encargado de validar y gestionar las operaciones de negocio
 * relacionadas con la persistencia y consulta de puntuaciones en SQLite.
 */
public class ScoreService {

    private final ScoreDAO scoreDAO;

    /**
     * Construye el servicio inyectando el DAO de puntuaciones.
     *
     * @param scoreDAO instancia de {@link ScoreDAO} para acceder a la base de datos.
     */
    public ScoreService(ScoreDAO scoreDAO) {
        this.scoreDAO = scoreDAO;
    }

    /**
     * Valida los atributos obligatorios de una puntuación y la registra en SQLite.
     *
     * @param score entidad {@link Score} con nombre, puntaje y fecha válidos.
     * @throws IllegalArgumentException si la entidad o alguno de sus campos obligatorios es inválido.
     */
    public void saveScore(Score score) {
        if (score == null) {
            throw new IllegalArgumentException("La puntuación no puede ser nula.");
        }
        if (score.getPlayerName() == null || score.getPlayerName().isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio.");
        }
        if (score.getScore() < 0) {
            throw new IllegalArgumentException("El puntaje no puede ser negativo.");
        }
        if (score.getFecha() == null || score.getFecha().isBlank()) {
            throw new IllegalArgumentException("La fecha de la puntuación es obligatoria.");
        }
        scoreDAO.insert(score);
    }

    /**
     * Obtiene todas las puntuaciones ordenadas de mayor a menor puntaje.
     *
     * @return lista completa de registros {@link Score}.
     */
    public List<Score> getAllScores() {
        return scoreDAO.getAllScores();
    }

    /**
     * Elimina todos los registros de la tabla {@code scores}.
     */
    public void truncateScores() {
        scoreDAO.truncateScores();
    }

    /**
     * Crea y persiste una puntuación a partir del nombre del jugador y su puntaje usando la fecha actual.
     *
     * @param playerName nombre del jugador.
     * @param score      puntaje obtenido.
     */
    public void registrarPuntuacion(String playerName, int score) {
        scoreDAO.registrarPuntuacion(playerName, score);
    }

    /**
     * Consulta las 5 mejores puntuaciones registradas en la base de datos.
     *
     * @return lista con hasta 5 entidades {@link Score} ordenadas descendentemente.
     */
    public List<Score> getTop5Scores() {
        return scoreDAO.getTop5Scores();
    }
}