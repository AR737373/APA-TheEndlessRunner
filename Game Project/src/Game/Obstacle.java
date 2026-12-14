
package Game;

import java.awt.Color;
import java.awt.Graphics2D;

public class Obstacle extends GameObject {

    private boolean big;

    public Obstacle(int x, int groundY, boolean big) {

        super(
            x,
            groundY - (big ? 75 : 45),
            big ? 75 : 48,
            big ? 75 : 45
        );

        this.big = big;
    }

    public boolean isBig() {
        return big;
    }

    @Override
    public void draw(Graphics2D g2) {

        if (big) {

            g2.setColor(new Color(55, 55, 60));
            g2.fillOval(getX(), getY(), getWidth(), getHeight());

            g2.setColor(new Color(25, 25, 30));
            g2.drawOval(getX(), getY(), getWidth(), getHeight());

            g2.setColor(new Color(130, 130, 135));
            g2.drawLine(
                getX() + 15, getY() + 20,
                getX() + 35, getY() + 10
            );

        } else {

            g2.setColor(new Color(65, 65, 70));
            g2.fillOval(getX(), getY(), getWidth(), getHeight());

            g2.setColor(new Color(25, 25, 25));
            g2.drawOval(getX(), getY(), getWidth(), getHeight());

            g2.setColor(new Color(145, 145, 150));
            g2.drawLine(
                getX() + 10, getY() + 15,
                getX() + 25, getY() + 7
            );
        }
    }
}
