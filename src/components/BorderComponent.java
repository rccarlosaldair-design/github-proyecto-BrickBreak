package components;

import util.ImageCache;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class BorderComponent extends GameComponent {

    private final ImageIcon topLeft;
    private final ImageIcon top;
    private final ImageIcon topRight;
    private final ImageIcon right;
    private final ImageIcon bottomRight;
    private final ImageIcon bottom;
    private final ImageIcon bottomLeft;
    private final ImageIcon left;
    private final int thickness;

    public BorderComponent(Rectangle bounds) {
        super(bounds.x, bounds.y, bounds.width, bounds.height);
        initImages();
        this.topLeft = makeTransparentIcon(requireIcon("top-left"));
        this.top = makeTransparentIcon(requireIcon("top"));
        this.topRight = makeTransparentIcon(requireIcon("top-right"));
        this.right = makeTransparentIcon(requireIcon("right"));
        this.bottomRight = makeTransparentIcon(requireIcon("bottom-right"));
        this.bottom = makeTransparentIcon(requireIcon("bottom"));
        this.bottomLeft = makeTransparentIcon(requireIcon("bottom-left"));
        this.left = makeTransparentIcon(requireIcon("left"));
        this.thickness = 25;
        setOpaque(false);
        setFocusable(false);
    }

    // Filtro ultra limpio para eliminar la cuadrícula y dejar transparencia real
    private ImageIcon makeTransparentIcon(ImageIcon icon) {
        if (icon == null || icon.getImage() == null) return icon;

        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        if (width <= 0 || height <= 0) return icon;

        BufferedImage bimage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bimage.createGraphics();
        g.drawImage(icon.getImage(), 0, 0, null);
        g.dispose();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = bimage.getRGB(x, y);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;

                // Si el color es blanco, gris claro o parte de la cuadrícula de ajedrez, lo hacemos transparente
                if ((red > 160 && green > 160 && blue > 160) || (Math.abs(red - green) < 10 && Math.abs(green - blue) < 10 && red > 120 && red < 240)) {
                    // Verificamos que no sea parte oscura del metal o ladrillo
                    if (red > 180 && green > 180 && blue > 180) {
                        bimage.setRGB(x, y, 0x00FFFFFF & rgb);
                    }
                }
            }
        }
        return new ImageIcon(bimage);
    }

    @Override
    public ImageIcon getImage() {
        return top;
    }

    private void initImages() {
        if (ImageCache.getInstance().getImage("top-left") == null) {
            setImage("top-left", "/image/top-left.png");
        }
        if (ImageCache.getInstance().getImage("top") == null) {
            setImage("top", "/image/top.png");
        }
        if (ImageCache.getInstance().getImage("top-right") == null) {
            setImage("top-right", "/image/top-right.png");
        }
        if (ImageCache.getInstance().getImage("right") == null) {
            setImage("right", "/image/right.png");
        }
        if (ImageCache.getInstance().getImage("bottom-right") == null) {
            setImage("bottom-right", "/image/bottom-right.png");
        }
        if (ImageCache.getInstance().getImage("bottom") == null) {
            setImage("bottom", "/image/bottom.png");
        }
        if (ImageCache.getInstance().getImage("bottom-left") == null) {
            setImage("bottom-left", "/image/bottom-left.png");
        }
        if (ImageCache.getInstance().getImage("left") == null) {
            setImage("left", "/image/left.png");
        }
    }

    private static ImageIcon requireIcon(String name) {
        return ImageCache.getInstance().getImage(name);
    }

    public Rectangle getInnerBounds() {
        return new Rectangle(
                getX() + thickness,
                getY() + thickness,
                getWidth() - (thickness * 2),
                getHeight() - (thickness * 2)
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
            );

            int width = getWidth();
            int height = getHeight();

            if (width < thickness * 2 || height < thickness * 2) {
                return;
            }

            // Usamos un tamaño de esquina proporcional de 80x80 píxeles
            int cornerSize = 80;

            // Cuatro esquinas acopladas exactamente a los extremos del panel
            drawIcon(g2, topLeft, 0, 0, cornerSize, cornerSize);
            drawIcon(g2, topRight, width - cornerSize, 0, cornerSize, cornerSize);
            drawIcon(g2, bottomLeft, 0, height - cornerSize, cornerSize, cornerSize);
            drawIcon(g2, bottomRight, width - cornerSize, height - cornerSize, cornerSize, cornerSize);

            // Lado superior e inferior
            drawTiles(g2, top, cornerSize, 0, width - (cornerSize * 2), thickness);
            drawTiles(g2, bottom, cornerSize, height - thickness, width - (cornerSize * 2), thickness);

            // Lado izquierdo y derecho
            drawTiles(g2, left, 0, cornerSize, thickness, height - (cornerSize * 2));
            drawTiles(g2, right, width - thickness, cornerSize, thickness, height - (cornerSize * 2));

        } catch (Exception e) {
            g2.dispose();
        }
        g2.dispose();
    }

    private void drawIcon(Graphics2D g2, ImageIcon icon, int x, int y, int w, int h) {
        if (icon != null && icon.getImage() != null) {
            g2.drawImage(icon.getImage(), x, y, w, h, this);
        }
    }

    private void drawTiles(Graphics2D g2, ImageIcon icon, int x, int y, int areaWidth, int areaHeight) {
        if (areaWidth <= 0 || areaHeight <= 0 || icon == null) {
            return;
        }

        int tileWidth = icon.getIconWidth();
        int tileHeight = icon.getIconHeight();

        Graphics2D edge = (Graphics2D) g2.create();
        edge.clipRect(x, y, areaWidth, areaHeight);

        try {
            if (tileWidth < tileHeight) {
                drawVerticalTiles(edge, icon, x, y, areaWidth, areaHeight, tileWidth, tileHeight);
            } else {
                drawHorizontalTiles(edge, icon, x, y, areaWidth, areaHeight, tileWidth, tileHeight);
            }
        } catch (Exception e) {
            edge.dispose();
        }
        edge.dispose();
    }

    private void drawHorizontalTiles(Graphics2D edge, ImageIcon icon, int x, int y, int areaWidth, int areaHeight, int tileWidth, int tileHeight) {
        for (int px = x; px < x + areaWidth; px += tileWidth) {
            edge.drawImage(
                    icon.getImage(),
                    px, y,
                    px + tileWidth, y + areaHeight,
                    0, 0, tileWidth, tileHeight,
                    this
            );
        }
    }

    private void drawVerticalTiles(Graphics2D edge, ImageIcon icon, int x, int y, int areaWidth, int areaHeight, int tileWidth, int tileHeight) {
        for (int py = y; py < y + areaHeight; py += tileHeight) {
            edge.drawImage(
                    icon.getImage(),
                    x, py,
                    x + areaWidth, py + tileHeight,
                    0, 0, tileWidth, tileHeight,
                    this
            );
        }
    }
}