
package Game;

import java.awt.Color;
import java.awt.Graphics2D;

public class Coin extends GameObject {

    public Coin(int x, int y) {
        super(x, y, 30, 30);
    }

    @Override
    public void draw(Graphics2D g2) {

        g2.setColor(Color.YELLOW);

        g2.fillOval(
            getX(),
            getY(),
            getWidth(),
            getHeight()
        );

        g2.setColor(new Color(210, 140, 0));

        g2.drawOval(
            getX(),
            getY(),
            getWidth(),
            getHeight()
        );

        g2.setColor(Color.WHITE);

        g2.drawString(
            "$",
            getX() + 10,
            getY() + 21
        );
    }
}
