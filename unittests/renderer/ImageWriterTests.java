package renderer;

import org.junit.jupiter.api.Test;
import primitives.Color;

import static java.awt.Color.*;

/**
 * Tests for the ImageWriter class.
 */
class ImageWriterTests {

    @Test
    void testImageWriter() {
        int nX = 800;
        int nY = 500;
        int step = 50;

        Color gridColor = new Color(RED);
        Color bgColor = new Color(YELLOW);

        ImageWriter imageWriter = new ImageWriter(nX, nY);

        for (int i = 0; i < nY; i++) {
            for (int j = 0; j < nX; j++) {
                // Using ternary operator to color grid lines (every 'step' pixels) or background
                boolean isGrid = (i % step == 0) || (j % step == 0);
                imageWriter.writePixel(j, i, isGrid ? gridColor : bgColor);
            }
        }

        imageWriter.writeToImage("testImageWriter");
    }
}