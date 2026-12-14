
package Game;

import java.awt.*;

public class Helicopter extends GameObject {

    private int rotorFrame = 0;

    public Helicopter(int x) {
        super(x, 285, 130, 50);
    }

    @Override
    public void draw(Graphics2D g2) {

        rotorFrame++;

        int x = getX();
        int y = getY();

        // Helicopter body
        g2.setColor(new Color(0,0,0));
        g2.fillRoundRect(x + 20, y + 12, 85, 32, 20, 20);

        // Cockpit
        g2.setColor(new Color(130, 210, 230));
        g2.fillRoundRect(x + 75, y + 17, 23, 18, 8, 8);

        // Tail
        g2.setColor(new Color(45, 90, 65));
        g2.fillRect(x + 5, y + 23, 25, 8);
        g2.fillPolygon(
            new int[]{x + 5, x - 5, x + 5},
            new int[]{y + 20, y + 25, y + 30},
            3
        );

        // Landing skids
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(x + 35, y + 45, x + 90, y + 45);
        g2.drawLine(x + 45, y + 40, x + 40, y + 45);
        g2.drawLine(x + 80, y + 40, x + 85, y + 45);

        // Rotor
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(x + 60, y + 5, 5, 10);

        int rotorWidth = (rotorFrame / 2) % 2 == 0 ? 100 : 70;

        g2.setStroke(new BasicStroke(4));
        g2.drawLine(
            x + 62 - rotorWidth / 2,
            y + 5,
            x + 62 + rotorWidth / 2,
            y + 5
        );
    }
}
