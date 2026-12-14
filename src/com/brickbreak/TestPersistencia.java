package com.brickbreak;

import com.brickbreak.config.HibernateUtil;
import com.brickbreak.dao.LevelDAO;
import com.brickbreak.dao.ScoreDAO;
import com.brickbreak.entity.Level;
import com.brickbreak.entity.Score;
import jakarta.persistence.EntityManagerFactory;

public class TestPersistencia {
    public static void main(String[] args) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        LevelDAO levelDAO = new LevelDAO(emf);
        ScoreDAO scoreDAO = new ScoreDAO(emf);

        // Validar CRUD en Level
        if (levelDAO.getAllLevels().isEmpty()) {
            levelDAO.insert(new Level("1111111111\n2222222222", "/image/panel-test.jpg", "/sounds/level1.mp3"));
            levelDAO.insert(new Level("3333333333\n4444444444", "/image/panel-test.jpg", "/sounds/level2.mp3"));
        }
        System.out.println("=== NIVELES GUARDADOS ===");
        levelDAO.getAllLevels().forEach(System.out::println);

        // Validar Top 5 en Score (insertamos 6 para comprobar que solo devuelve 5 ordenados)
        scoreDAO.limpiarScores();
        scoreDAO.registrarPuntuacion("Ana", 1200);
        scoreDAO.registrarPuntuacion("Luis", 4500);
        scoreDAO.registrarPuntuacion("Carlos", 800);
        scoreDAO.registrarPuntuacion("Elena", 6600);
        scoreDAO.registrarPuntuacion("Sofía", 3800);
        scoreDAO.registrarPuntuacion("Mario", 5100);

        System.out.println("\n=== TOP 5 PUNTUACIONES ===");
        for (Score s : scoreDAO.getTop5Scores()) {
            System.out.println(s);
        }

        HibernateUtil.shutdown();
    }
}