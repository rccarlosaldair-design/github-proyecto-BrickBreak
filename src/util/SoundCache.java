package util;

import javafx.scene.media.AudioClip;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SoundCache {
    private static SoundCache instance;
    private final Map<String, AudioClip> cache;

    private SoundCache() {
        cache = new HashMap<>();
    }

    public static synchronized SoundCache getInstance() {
        if (instance == null) {
            instance = new SoundCache();
        }
        return instance;
    }

    public AudioClip getSound(String path) {
        return cache.computeIfAbsent(path, p -> {
            try {
                return new AudioClip(Objects.requireNonNull(getClass().getResource(p)).toExternalForm());
            } catch (Exception e) {
                System.err.println("No se pudo cargar el audio: " + p);
                return null;
            }
        });
    }
}