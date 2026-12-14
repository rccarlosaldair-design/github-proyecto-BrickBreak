package util;

import javafx.scene.media.Media;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class MusicCache {
    private static MusicCache instance;
    private final Map<String, Media> cache;

    private MusicCache() {
        cache = new HashMap<>();
    }

    public static synchronized MusicCache getInstance() {
        if (instance == null) {
            instance = new MusicCache();
        }
        return instance;
    }

    public Media getMedia(String path) {
        return cache.computeIfAbsent(path, p -> {
            try {
                return new Media(Objects.requireNonNull(getClass().getResource(p)).toExternalForm());
            } catch (Exception e) {
                System.err.println("No se pudo cargar la pista de música: " + p);
                return null;
            }
        });
    }
}