package com.brickbreak.dao;

import com.brickbreak.entity.Level;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class LevelDAO extends AbstractDAO<Level> {

    public LevelDAO(EntityManagerFactory factory) {
        super(factory);
    }

    public void insert(Level level) {
        executeTransaction(em -> em.persist(level));
    }

    public List<Level> getAllLevels() {
        try (EntityManager em = factory.createEntityManager()) {
            return em.createQuery("SELECT l FROM Level l ORDER BY l.id ASC", Level.class)
                    .getResultList();
        }
    }

    public Level getById(Object id) {
        try (EntityManager em = factory.createEntityManager()) {
            return em.find(Level.class, id);
        }
    }

    public Level getLevelById(long id) {
        return getById(id);
    }

    public void update(Level level) {
        executeTransaction(em -> em.merge(level));
    }

    public void delete(Object id) {
        executeTransaction(em -> {
            Level managedLevel = em.find(Level.class, id);
            if (managedLevel != null) {
                em.remove(managedLevel);
            }
        });
    }

    public void renumberLevels() {
        executeTransaction(em -> {
            List<Level> originalLevels = em.createQuery(
                    "SELECT l FROM Level l ORDER BY l.id", Level.class
            ).getResultList();

            em.createQuery("DELETE FROM Level").executeUpdate();
            em.flush();
            em.clear();

            int newId = 1;
            for (Level original : originalLevels) {
                original.setId(newId++);
                em.persist(original);
            }
        });
    }
}