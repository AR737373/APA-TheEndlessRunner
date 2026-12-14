
package Game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import java.util.prefs.Preferences;

public class GamePanel extends JPanel implements ActionListener {

    private final int WIDTH = 900;
    private final int HEIGHT = 500;
    private final int GROUND_Y = 390;
    private final int NORMAL_SPEED = 6;

    private Timer timer;

    private Player player;
    private Chaser chaser;

    private ArrayList<GameObject> objects = new ArrayList<>();

    private BufferedImage playerImage;
    private BufferedImage apaImage;

    private Random random = new Random();

    private int score = 0;
    private int coins = 0;
    private int bestScore = 0;

    private int frame = 0;
    private int spawnCounter = 0;
    private int backgroundMove = 0;

    private int gameSpeed = NORMAL_SPEED;

    private boolean gameOver = false;
    private boolean catchAnimation = false;

    private int catchFrame = 0;

    private boolean slidePressed = false;
    private boolean downPressed = false;
    private boolean sPressed = false;

    private int warningTimer = 0;
    private int smallHitCount = 0;

    private int nextSpecialScore = 1000;

    private int specialEvent = 0;
    private int specialEventTimer = 0;
    private int coinRainCounter = 0;

    private Preferences preferences =
            Preferences.userNodeForPackage(GamePanel.class);

    private Rectangle backButton =
            new Rectangle(760, 440, 60, 35);

    private Rectangle fullButton =
            new Rectangle(690, 440, 60, 35);

    private Rectangle exitButton =
            new Rectangle(830, 440, 60, 35);

    public GamePanel() {

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        setBackground(Color.CYAN);

        bestScore = preferences.getInt("bestScore", 0);

        loadImages();
        resetGame();

        timer = new Timer(16, this);
        timer.start();

        addKeyListener(new KeyAdapter() {

            @Override
            public void keyPressed(KeyEvent e) {

                int key = e.getKeyCode();

                if (key == KeyEvent.VK_SPACE) {

                    if (!gameOver && !catchAnimation) {
                        player.jump();
                    }
                }

                if (key == KeyEvent.VK_DOWN) {
                    downPressed = true;
                    updateSlideInput();
                }

                if (key == KeyEvent.VK_S) {
                    sPressed = true;
                    updateSlideInput();
                }

                if (key == KeyEvent.VK_R) {

                    if (gameOver || catchAnimation) {
                        resetGame();
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {

                int key = e.getKeyCode();

                if (key == KeyEvent.VK_DOWN) {
                    downPressed = false;
                    updateSlideInput();
                }

                if (key == KeyEvent.VK_S) {
                    sPressed = false;
                    updateSlideInput();
                }
            }
        });

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                double scale = Math.min(
                        (double) getWidth() / WIDTH,
                        (double) getHeight() / HEIGHT
                );

                double offsetX =
                        (getWidth() - WIDTH * scale) / 2;

                double offsetY =
                        (getHeight() - HEIGHT * scale) / 2;

                int mouseX =
                        (int) ((e.getX() - offsetX) / scale);

                int mouseY =
                        (int) ((e.getY() - offsetY) / scale);

                if (backButton.contains(mouseX, mouseY)) {
                    Main.exitFullScreen();
                }

                else if (fullButton.contains(mouseX, mouseY)) {
                    Main.enterFullScreen();
                }

                else if (exitButton.contains(mouseX, mouseY)) {
                    Main.exitGame();
                }
            }
        });
    }

    private void updateSlideInput() {
        slidePressed = downPressed || sPressed;
    }

    private void loadImages() {

        try {

            playerImage = ImageIO.read(
                    getClass().getResource("/assets/player.png")
            );

            apaImage = ImageIO.read(
                    getClass().getResource("/assets/apa.png")
            );

        } catch (Exception e) {

            System.out.println("Image loading error!");
            e.printStackTrace();
        }
    }

    private void resetGame() {

        player = new Player(playerImage);
        chaser = new Chaser(apaImage);

        objects.clear();

        score = 0;
        coins = 0;
        frame = 0;
        spawnCounter = 0;
        backgroundMove = 0;

        gameSpeed = NORMAL_SPEED;

        gameOver = false;
        catchAnimation = false;
        catchFrame = 0;

        slidePressed = false;
        downPressed = false;
        sPressed = false;

        warningTimer = 0;
        smallHitCount = 0;

        nextSpecialScore = 1000;

        specialEvent = 0;
        specialEventTimer = 0;
        coinRainCounter = 0;

        requestFocusInWindow();
        repaint();
    }

    private void updateBestScore() {

        if (score > bestScore) {

            bestScore = score;

            preferences.putInt("bestScore", bestScore);
        }
    }

    private void checkSpecialEvent() {

        if (score >= nextSpecialScore) {

            nextSpecialScore += 1000;

            specialEvent = random.nextInt(3) + 1;

            specialEventTimer = 300;
            coinRainCounter = 0;

            if (specialEvent == 1) {
                chaser.moveCloser();
            }

            if (specialEvent == 3) {
                gameSpeed = 8;
            }
        }
    }

    private void updateSpecialEvent() {

        if (specialEvent == 0) return;

        specialEventTimer--;

        if (specialEvent == 2) {

            coinRainCounter++;

            if (coinRainCounter >= 28) {

                coinRainCounter = 0;

                int coinY = 180 + random.nextInt(130);

                objects.add(new Coin(WIDTH, coinY));
            }
        }

        if (specialEvent == 3) {
            gameSpeed = 8;
        }

        if (specialEventTimer <= 0) {

            specialEvent = 0;
            gameSpeed = NORMAL_SPEED;
            coinRainCounter = 0;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (catchAnimation) {

            catchFrame++;

            if (catchFrame < 55 && catchFrame % 3 == 0) {
                chaser.moveCloser();
            }

        } else if (!gameOver) {

            frame++;

            score++;

            updateBestScore();
            checkSpecialEvent();
            updateSpecialEvent();

            backgroundMove -= gameSpeed;

            if (backgroundMove <= -350) {
                backgroundMove += 350;
            }

            player.slide(slidePressed);
            player.update();

            chaser.update();

            if (warningTimer > 0) {
                warningTimer--;
            }

            spawnObjects();
            updateObjects();
            checkCollisions();
        }

        repaint();
    }

    private void spawnObjects() {

        spawnCounter++;

        if (spawnCounter >= 85) {

            spawnCounter = 0;

            int type = random.nextInt(5);

            if (type == 0) {
                objects.add(new Coin(WIDTH, GROUND_Y - 75));
            }

            else if (type == 1 || type == 2) {
                objects.add(new Obstacle(WIDTH, GROUND_Y, false));
            }

            else if (type == 3) {
                objects.add(new Obstacle(WIDTH, GROUND_Y, true));
            }

            else {
                objects.add(new Helicopter(WIDTH));
            }
        }
    }

    private void updateObjects() {

        Iterator<GameObject> iterator = objects.iterator();

        while (iterator.hasNext()) {

            GameObject object = iterator.next();

            object.move(gameSpeed);

            if (object.getX() < -150) {
                iterator.remove();
            }
        }
    }

    private void checkCollisions() {

        Rectangle playerBounds = player.getBounds();

        Iterator<GameObject> iterator = objects.iterator();

        while (iterator.hasNext()) {

            GameObject object = iterator.next();

            if (object instanceof Coin) {

                if (playerBounds.intersects(object.getBounds())) {

                    coins++;
                    score += 10;

                    updateBestScore();
                    checkSpecialEvent();

                    iterator.remove();
                }
            }

            else if (object instanceof Helicopter) {

                if (playerBounds.intersects(object.getBounds())) {

                    catchAnimation = true;
                    catchFrame = 0;

                    return;
                }
            }

            else if (object instanceof Obstacle) {

                Obstacle obstacle = (Obstacle) object;

                if (playerBounds.intersects(object.getBounds())) {

                    if (obstacle.isBig()) {

                        catchAnimation = true;
                        catchFrame = 0;

                        return;
                    }

                    smallHitCount++;

                    score = Math.max(0, score - 20);

                    iterator.remove();

                    if (smallHitCount >= 3) {

                        catchAnimation = true;
                        catchFrame = 0;

                        return;
                    }

                    player.hitStumble();
                    chaser.moveCloser();

                    warningTimer = 100;

                    continue;
                }

                int jumpDistance =
                        obstacle.isBig() ? 420 : 340;

                if (object.getX() < jumpDistance &&
                        object.getX() > 230) {

                    chaser.jump();
                }
            }
        }
    }

    private void drawBackground(Graphics2D g2) {

        g2.setColor(new Color(135, 206, 235));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setColor(new Color(135, 190, 190));
        g2.fillRect(0, 200, WIDTH, 120);

        for (int i = 0; i < 5; i++) {

            int x = i * 350 + backgroundMove;

            g2.setColor(new Color(225, 185, 145));
            g2.fillRect(x, 195, 170, 150);

            g2.setColor(new Color(160, 75, 55));

            int[] xs = {x - 15, x + 85, x + 185};
            int[] ys = {195, 125, 195};

            g2.fillPolygon(xs, ys, 3);

            g2.setColor(new Color(105, 65, 40));
            g2.fillRect(x + 70, 260, 40, 85);

            g2.setColor(Color.WHITE);
            g2.fillRect(x + 20, 220, 35, 35);
        }

        for (int i = 0; i < 6; i++) {

            int x = i * 220 + backgroundMove / 2;

            g2.setColor(new Color(100, 65, 35));
            g2.fillRect(x, 160, 18, 140);

            g2.setColor(new Color(40, 130, 55));
            g2.fillOval(x - 40, 100, 100, 100);
        }

        g2.setColor(new Color(90, 155, 75));
        g2.fillRect(0, 300, WIDTH, 90);

        g2.setColor(new Color(205, 155, 100));
        g2.fillRect(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);

        g2.setColor(new Color(150, 105, 65));

        for (int i = 0; i < 15; i++) {

            int x = (i * 100 + backgroundMove) % WIDTH;

            if (x < 0) x += WIDTH;

            g2.fillOval(x, 420, 35, 5);
        }
    }

    private void drawCatchAnimation(Graphics2D g2) {

        if (!catchAnimation || catchFrame < 55) return;

        int swingFrame = (catchFrame - 55) % 35;

        double angle;

        if (swingFrame < 12) {
            angle = -1.2;
        }

        else if (swingFrame < 22) {

            double progress = (swingFrame - 12) / 10.0;

            angle = -1.2 + (2.5 * progress);
        }

        else {
            angle = 1.3;
        }

        Graphics2D broom = (Graphics2D) g2.create();

        broom.translate(480, 300);
        broom.rotate(angle);

        broom.setColor(new Color(120, 65, 25));
        broom.setStroke(new BasicStroke(9));

        broom.drawLine(0, 0, 115, 0);

        broom.setColor(new Color(210, 165, 75));
        broom.setStroke(new BasicStroke(4));

        for (int i = -6; i <= 6; i++) {
            broom.drawLine(110, 0, 135, i * 4);
        }

        broom.dispose();

        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(Color.RED);

        if (swingFrame < 22) {
            g2.drawString("BONK!!", 570, 220);
        } else {
            g2.drawString("APA IS NOT DONE!", 370, 200);
        }

        if (swingFrame >= 15) {

            int starMove = (swingFrame % 10) * 2;

            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Arial", Font.BOLD, 30));

            g2.drawString("*", 570, 260 - starMove);
            g2.drawString("*", 620, 280 + starMove);
            g2.drawString("*", 590, 230 + starMove);
        }
    }

    private void drawWarning(Graphics2D g2) {

        if (warningTimer > 0) {

            g2.setColor(new Color(0, 0, 0, 210));
            g2.fillRoundRect(235, 90, 430, 70, 20, 20);

            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(3));

            g2.drawRoundRect(235, 90, 430, 70, 20, 20);

            g2.setFont(new Font("Arial", Font.BOLD, 25));

            String message = "APA IS GETTING CLOSER!";

            FontMetrics fm = g2.getFontMetrics();

            int x = (WIDTH - fm.stringWidth(message)) / 2;

            g2.setColor(Color.WHITE);
            g2.drawString(message, x, 135);
        }
    }

    private void drawSpecialEvent(Graphics2D g2) {

        if (specialEvent == 0 || catchAnimation) return;

        String message = "";

        if (specialEvent == 1) {

            message = "APA RAGE MODE!";

            g2.setColor(new Color(255, 0, 0, 45));
            g2.fillRect(0, 0, WIDTH, HEIGHT);
        }

        else if (specialEvent == 2) {
            message = "COIN RAIN!";
        }

        else if (specialEvent == 3) {
            message = "SPEED CHALLENGE!";
        }

        g2.setColor(new Color(0, 0, 0, 215));
        g2.fillRoundRect(300, 150, 300, 65, 20, 20);

        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Arial", Font.BOLD, 25));

        FontMetrics fm = g2.getFontMetrics();

        int x = (WIDTH - fm.stringWidth(message)) / 2;

        g2.drawString(message, x, 190);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.BOLD, 15));

        String time = "Time: " + (specialEventTimer / 60) + "s";

        g2.drawString(time, 415, 205);
    }

    private void drawGameOver(Graphics2D g2) {

        if (!catchAnimation && !gameOver) return;

        g2.setColor(new Color(0, 0, 0, 220));
        g2.fillRoundRect(270, 15, 360, 115, 20, 20);

        g2.setColor(Color.RED);
        g2.setStroke(new BasicStroke(3));

        g2.drawRoundRect(270, 15, 360, 115, 20, 20);

        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(Color.WHITE);

        g2.drawString("GAME OVER!", 365, 52);

        g2.setFont(new Font("Arial", Font.BOLD, 17));

        g2.drawString("Score: " + score, 350, 82);
        g2.drawString("Best: " + bestScore, 465, 82);

        g2.drawString("Press R to Restart", 365, 112);
    }

    private void drawButtons(Graphics2D g2) {

        g2.setColor(new Color(255, 255, 255, 230));
        g2.fillRoundRect(690, 440, 60, 35, 10, 10);

        g2.fillRoundRect(760, 440, 60, 35, 10, 10);

        g2.setColor(new Color(210, 50, 50));
        g2.fillRoundRect(830, 440, 60, 35, 10, 10);

        g2.setFont(new Font("Arial", Font.BOLD, 13));

        g2.setColor(Color.BLACK);
        g2.drawString("FULL", 702, 463);
        g2.drawString("BACK", 770, 463);

        g2.setColor(Color.WHITE);
        g2.drawString("EXIT", 845, 463);
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        double scaleX = (double) getWidth() / WIDTH;
        double scaleY = (double) getHeight() / HEIGHT;

        double scale = Math.min(scaleX, scaleY);

        double offsetX = (getWidth() - WIDTH * scale) / 2;
        double offsetY = (getHeight() - HEIGHT * scale) / 2;

        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        drawBackground(g2);

        for (GameObject object : objects) {
            object.draw(g2);
        }

        chaser.draw(g2, frame);

        Graphics2D playerGraphics = (Graphics2D) g2.create();

        if (catchAnimation && catchFrame >= 55) {

            int shake = (catchFrame % 2 == 0) ? 8 : -8;

            playerGraphics.translate(shake, 0);
        }

        player.draw(playerGraphics, frame);

        playerGraphics.dispose();

        drawCatchAnimation(g2);
        drawWarning(g2);
        drawSpecialEvent(g2);
        drawGameOver(g2);

        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 23));

        g2.drawString("Score: " + score, 25, 40);
        g2.drawString("Coins: " + coins, 25, 72);
        g2.drawString("Best: " + bestScore, 25, 104);
        g2.drawString("Small Hits: " + smallHitCount + "/3", 25, 136);

        g2.setFont(new Font("Arial", Font.BOLD, 18));

        g2.drawString("SPACE = JUMP", 710, 40);
        g2.drawString("DOWN / S = SLIDE", 710, 70);

        drawButtons(g2);

        g2.dispose();
    }
}
