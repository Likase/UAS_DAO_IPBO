// ImagePanel.java (NEW FILE)
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;

/**
 * A JPanel that tiles a background image.
 */
public class ImagePanel extends JPanel {
    private Image textureImage;

    public ImagePanel() {
        super();
        loadTexture();
    }

    public ImagePanel(LayoutManager layout) {
        super(layout);
        loadTexture();
    }

    private void loadTexture() {
        try {
            URL imageUrl = getClass().getResource("/reports/texture.png");
            if (imageUrl != null) {
                this.textureImage = ImageIO.read(imageUrl);
            } else {
                System.err.println("Could not find texture image: /reports/texture.png");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        // First, let the default painter clear the background
        super.paintComponent(g);

        // Now, draw the tiled texture image
        if (textureImage != null) {
            Graphics2D g2d = (Graphics2D) g;
            int w = getWidth();
            int h = getHeight();
            int imgW = textureImage.getWidth(this);
            int imgH = textureImage.getHeight(this);

            if (imgW > 0 && imgH > 0) { // Ensure image is loaded
                // Tile the image
                for (int x = 0; x < w; x += imgW) {
                    for (int y = 0; y < h; y += imgH) {
                        g2d.drawImage(textureImage, x, y, this);
                    }
                }
            }
        }
    }
}