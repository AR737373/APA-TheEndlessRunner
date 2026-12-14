
package Game;

import java.awt.*;
import java.awt.image.BufferedImage;

public class Player {

    private int x = 550;
    private int groundY = 270;
    private int y = groundY;

    private int velocityY = 0;

    private boolean jumping = false;
    private boolean sliding = false;
    private boolean stumbling = false;

    private int stumbleTimer = 0;

    private BufferedImage image;

    public Player(BufferedImage image) {
        this.image = image;
    }

    public void jump() {

        if (!jumping && !sliding && !stumbling) {

            jumping = true;
            velocityY = -20;
        }
    }

    public void slide(boolean pressed) {

        if (pressed && !jumping && !stumbling) {
            sliding = true;
        } else {
            sliding = false;
        }
    }

    public void hitStumble() {

        if (!stumbling) {

            stumbling = true;
            stumbleTimer = 45;
            sliding = false;
        }
    }

    public void update() {

        if (jumping) {

            y += velocityY;
            velocityY++;

            if (y >= groundY) {

                y = groundY;
                velocityY = 0;
                jumping = false;
            }
        }

        if (stumbling) {

            stumbleTimer--;

            if (stumbleTimer <= 0) {
                stumbling = false;
            }
        }
    }

    public void draw(Graphics2D g2, int frame) {

        if (image == null) return;

        if (sliding) {

            g2.drawImage(image, x, y + 50, 100, 70, null);

        } else {

            int drawY = y;

            if (stumbling) {
                drawY += 8;
            } else if (!jumping && (frame / 8) % 2 == 0) {
                drawY -= 5;
            }

            Graphics2D playerGraphics =
                (Graphics2D) g2.create();

            if (stumbling) {

                double angle =
                    (stumbleTimer % 10 < 5) ? 0.12 : -0.12;

                playerGraphics.rotate(
                    angle,
                    x + 50,
                    drawY + 60
                );
            }

            playerGraphics.drawImage(
                image, x, drawY, 100, 120, null
            );

            playerGraphics.dispose();
        }

        if (stumbling) {

            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Arial", Font.BOLD, 25));

            int starMove = (stumbleTimer % 12) * 2;

            g2.drawString("*", x + 25, y - 5 - starMove);
            g2.drawString("*", x + 60, y - 15 + starMove);
            g2.drawString("*", x + 80, y + starMove);
        }
    }

    public Rectangle getBounds() {

        if (sliding) {
            return new Rectangle(x + 10, y + 75, 80, 35);
        }

        if (stumbling) {
            return new Rectangle(x + 20, y + 30, 60, 85);
        }

        return new Rectangle(x + 20, y + 25, 60, 85);
    }

    public boolean isJumping() {
        return jumping;
    }

    public boolean isSliding() {
        return sliding;
    }

    public boolean isStumbling() {
        return stumbling;
    }
}
