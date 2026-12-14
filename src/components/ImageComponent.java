package components;

import util.ImageCache;

import javax.swing.*;

/**
 * Componente visual genérico para representar elementos basados en imágenes.
 */
public class ImageComponent extends GameComponent {

    private final String imageName;

    public ImageComponent(int x, int y, int width, int height, String imageName, String imagePath) {
        super(x, y, width, height);
        this.imageName = imageName;
        setImage(imageName, imagePath);
    }

    @Override
    public ImageIcon getImage() {
        return ImageCache.getInstance().getImage(imageName);
    }
}