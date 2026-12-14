
package Game;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Chaser {

    private int x = 230;
    private int groundY = 270;
    private int y = groundY;

    private int velocityY = 0;
    private boolean jumping = false;

    private BufferedImage image;

    public Chaser(BufferedImage image) {
        this.image = image;
    }

    public void moveCloser() {
        x += 12;

        if (x > 470) {
            x = 470;
        }
    }

    public void jump() {
        if (!jumping) {
            jumping = true;
            velocityY = -19;
        }
    }

    public void update() {

        if (jumping) {
            y += velocityY;
            velocityY += 1;

            if (y >= groundY) {
                y = groundY;
                velocityY = 0;
                jumping = false;
            }
        }
    }

    public void draw(Graphics2D g2, int frame) {

        int drawY = y;

        if (!jumping && (frame / 8) % 2 == 0) {
            drawY -= 4;
        }

        if (image != null) {
            g2.drawImage(image, x, drawY, 100, 120, null);
        }
    }
}
