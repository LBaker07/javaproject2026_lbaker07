package game;

import city.cs.engine.*;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import org.jbox2d.common.Vec2;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class Game {

    private World world;
    private Knight knight;
    private UserView view;
    private JFrame frame;

    private Image background;
    private Image knightHead = new ImageIcon("data/knight_head.png").getImage();
    private Image levelCompleteImg = new ImageIcon("data/level_complete.png").getImage();
    private Image gameOverImg = new ImageIcon("data/game_over.png").getImage();
    private boolean isVictory = false;

    private int score = 0;
    private boolean isGameOver = false;
    private boolean isLevelComplete = false;

    private final float tileSize = 2f;
    private int totalRows = 0;
    private float levelWidth = 0;

    //Game Start

    public Game() {

        world = new World();

        totalRows = countRows("data/level1.csv");
        int maxCols = countMaxCols("data/level1.csv");
        levelWidth = maxCols * tileSize;

        knight = new Knight(world);
        Vec2 spawn = new Vec2(2, 16f);
        knight.setPosition(spawn);
        knight.setSpawnPosition(spawn);

        view = new UserView(world, 800, 800) {

            //UI
            @Override
            protected void paintBackground(Graphics2D g) {
                if (background != null) {
                    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                }
            }

            @Override
            protected void paintForeground(Graphics2D g) {

                g.drawImage(knightHead, 20, 20, 40, 40, this);
                g.setFont(new Font("Arial", Font.BOLD, 24));
                g.setColor(Color.WHITE);
                g.drawString("x " + knight.getLives(), 70, 48);
                g.drawString("Score: " + score, 20, 80);

                if (isGameOver) {
                    g.setColor(new Color(0, 0, 0, 150));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.drawImage(gameOverImg,
                            (getWidth() - gameOverImg.getWidth(this)) / 2,
                            (getHeight() - gameOverImg.getHeight(this)) / 2,
                            this);
                }

                if (isVictory) {
                    g.setColor(new Color(0, 0, 0, 255));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setFont(new Font("Arial", Font.BOLD, 64));
                    g.setColor(Color.YELLOW);
                    String text = "YOU WIN!";
                    int textWidth = g.getFontMetrics().stringWidth(text);
                    g.drawString(text,
                            (getWidth() - textWidth) / 2,
                            getHeight() / 2 - 40);

                    g.setFont(new Font("Arial", Font.BOLD, 28));
                    g.setColor(Color.WHITE);
                    String scoreText = "Final Score: " + score;
                    int scoreWidth = g.getFontMetrics().stringWidth(scoreText);
                    g.drawString(scoreText,
                            (getWidth() - scoreWidth) / 2,
                            getHeight() / 2 + 30);
                }
            }
        };

        view.setZoom(20);

        setBackground("data/background1.png");

        new Level1(world, this, view, knight).loadLevel();

        KnightController controller = new KnightController(knight);
        view.addKeyListener(controller);
        view.addMouseListener(controller);
        view.setFocusable(true);

        //Camera
        Timer cameraTimer = new Timer(16, e -> {

            if (!isGameOver && knight.getLives() <= 0) {
                triggerGameOver();
            }

            Vec2 pos = knight.getPosition();

            float visibleWorldWidth = view.getWidth() / view.getZoom();
            float halfViewWidth = visibleWorldWidth / 2f;

            float cameraX = Math.max(halfViewWidth,
                    Math.min(pos.x, levelWidth - halfViewWidth));

            float baseY = 25f;
            float cameraY = baseY + (pos.y * 0.05f);

            view.setCentre(new Vec2(cameraX, cameraY));
        });

        cameraTimer.start();

        //Frame
        frame = new JFrame("Chivalry's Strive");
        frame.add(view);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);
        //DebugViewer debugViewer = new DebugViewer(world, 700,700);
        Sound.playMusic("data/theme.wav");
        world.start();
    }


    //Background
    public void setBackground(String file) {
        background = new ImageIcon(file).getImage();
    }


    //Level 2
    public void goToLevel2() {

        world.stop();

        int savedLives = knight.getLives();

        world = new World();

        totalRows = countRows("data/level2.csv");
        int maxCols = countMaxCols("data/level2.csv");
        levelWidth = maxCols * tileSize;

        knight = new Knight(world);
        knight.setLives(savedLives);

        Vec2 spawn = new Vec2(2, 16f);
        knight.setPosition(spawn);
        knight.setSpawnPosition(spawn);

        view.setWorld(world);

        new Level2(world, this, view, knight).loadLevel();

        KnightController controller = new KnightController(knight);
        view.addKeyListener(controller);
        view.addMouseListener(controller);

        world.start();
    }

    //Level 3
    public void goToLevel3() {

        world.stop();

        int savedLives = knight.getLives();

        world = new World();

        totalRows = countRows("data/level3.csv");
        int maxCols = countMaxCols("data/level3.csv");
        levelWidth = maxCols * tileSize;

        knight = new Knight(world);
        knight.setLives(savedLives);

        Vec2 spawn = new Vec2(2, 16f);
        knight.setPosition(spawn);
        knight.setSpawnPosition(spawn);

        view.setWorld(world);

        new Level3(world, this, view, knight).loadLevel();

        KnightController controller = new KnightController(knight);
        view.addKeyListener(controller);
        view.addMouseListener(controller);

        world.start();
    }

    //Score
    public void addScore(int points) {
        score += points;
    }

    public int getScore() {
        return score;
    }

    //Victory
    public void triggerVictory() {

        if (isVictory) return;
        isVictory = true;

        world.stop();
        Sound.stopMusic();
        Sound.stopAll();
        Sound.play("data/victory.wav");

        Timer t = new Timer(12000, e -> {
            frame.dispose();
            new GameMenu();
        });

        t.setRepeats(false);
        t.start();
    }


    //Game Over
    public void triggerGameOver() {

        if (isGameOver) return;
        isGameOver = true;

        world.stop();
        Sound.stopMusic();
        Sound.stopAll();
        Sound.play("data/game_over.wav");

        Timer t = new Timer(6000, e -> {
            frame.dispose();
            new GameMenu();
        });

        t.setRepeats(false);
        t.start();
    }

    //CSV Reader
    private int countRows(String fileName) {
        int rows = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            while (br.readLine() != null) rows++;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rows;
    }

    private int countMaxCols(String fileName) {
        int maxCols = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                maxCols = Math.max(maxCols, values.length);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return maxCols;
    }

    //Game Menu
    public static void main(String[] args) {
        new GameMenu();
    }
}