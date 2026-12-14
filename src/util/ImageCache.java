package util;

import javax.swing.ImageIcon;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestor en memoria (Singleton) para almacenar y reutilizar imágenes cargadas.
 */
public class ImageCache {

    private static ImageCache instance;
    private final Map<String, ImageIcon> images;

    private ImageCache() {
        images = new HashMap<>();
    }

    public static synchronized ImageCache getInstance() {
        if (instance == null) {
            instance = new ImageCache();
        }
        return instance;
    }

    public void addImage(String name, ImageIcon image) {
        images.put(name, image);
    }

    public ImageIcon getImage(String name) {
        return images.get(name);
    }
}