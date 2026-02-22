package game;

import city.cs.engine.*;
import javax.swing.*;
import java.awt.*;
import java.awt.Graphics2D;
import java.awt.Image;
import java.io.*;
import org.jbox2d.common.Vec2;

public class Game {

    private World world;
    private Knight knight;
    private Image knightHead = new ImageIcon("data/knight_head.png").getImage();
    private Image levelCompleteImg = new ImageIcon("data/level_complete.png").getImage();
    private boolean isGameOver = false;
    private Image gameOverImg = new ImageIcon("data/game_over.png").getImage();
    private JFrame frame; // Move this from a local variable to a class field
    private boolean isLevelComplete = false;
    private UserView view;

    private final float tileSize = 2f;
    private int totalRows = 0;
    private float levelWidth = 0;

    public Game() {

        world = new World();

        //Level setup
        totalRows = countRows("data/level1.csv");
        int maxCols = countMaxCols("data/level1.csv");
        levelWidth = maxCols * tileSize;

        //Knight setup
        knight = new Knight(world);
        Vec2 spawn = new Vec2(2, 16f);
        knight.setPosition(spawn);
        knight.setSpawnPosition(spawn);

        //View
        Image background = new ImageIcon("data/background.png").getImage();
        view = new UserView(world, 700, 700) {
            @Override
            protected void paintBackground(Graphics2D g) {
                if (background != null) {
                    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
                }
            }

            //Knight Lives
            @Override
            protected void paintForeground(Graphics2D g) {
                g.drawImage(knightHead, 20, 20, 40, 40, this);
                g.setFont(new Font("Arial", Font.BOLD, 24));
                g.setColor(Color.WHITE);
                g.drawString("x " + (knight != null ? knight.getLives() : 0), 70, 48);

                //Game Over Logic
                if (isGameOver) {
                    g.setColor(new Color(0, 0, 0, 150));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    int imgWidth = gameOverImg.getWidth(this);
                    int imgHeight = gameOverImg.getHeight(this);
                    g.drawImage(gameOverImg, (getWidth() - imgWidth) / 2, (getHeight() - imgHeight) / 2, this);
                }

                //Level Complete Logic
                if (isLevelComplete) {
                    int imgWidth = levelCompleteImg.getWidth(this);
                    int imgHeight = levelCompleteImg.getHeight(this);
                    g.drawImage(levelCompleteImg, (getWidth() - imgWidth) / 2, (getHeight() - imgHeight) / 2, this);
                }


            }
        };
        view.setZoom(20);


        loadLevel("data/level1.csv");


        //Controller
        KnightController controller = new KnightController(knight);
        view.addKeyListener(controller);
        view.setFocusable(true);

        //Camera
        Timer cameraTimer = new Timer(16, e -> {
            if (!isGameOver && knight != null && knight.getLives() <= 0) {
                triggerGameOver();
            }
            float visibleWorldHeight = view.getHeight() / view.getZoom();
            if (visibleWorldHeight == 0) visibleWorldHeight = 35;
            float cameraY = (visibleWorldHeight / 2f) + tileSize * 4; //

            float visibleWorldWidth = view.getWidth() / view.getZoom();
            float halfViewWidth = visibleWorldWidth / 2f;

            Vec2 pos = knight.getPosition();
            float cameraX = Math.max(halfViewWidth, Math.min(pos.x, levelWidth - halfViewWidth));

            view.setCentre(new Vec2(cameraX, cameraY));
        });
        cameraTimer.start();

        //Frame Setup
        frame = new JFrame("Chivalry's Strive");
        frame.add(view);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationByPlatform(true);
        frame.setResizable(false);
        frame.pack();
        frame.setVisible(true);

        // Optional: Debug view
        //new DebugViewer(world, 700, 700);

        //Start
        world.start();
    }

    //CSV Row Counter
    private int countRows(String fileName) {
        int rows = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            while (br.readLine() != null) rows++;
        } catch (Exception e) { e.printStackTrace(); }
        return rows;
    }

    //CSV Column Counter
    private int countMaxCols(String fileName) {
        int maxCols = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                if (values.length > maxCols) maxCols = values.length;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return maxCols;
    }

    private void loadLevel(String fileName) {
        final UserView finalView = view;

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            int row = 0;

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");

                for (int col = 0; col < values.length; col++) {
                    if (values[col].trim().isEmpty()) continue; //skips empty cells

                    int tile = Integer.parseInt(values[col].trim()); //reads CSV number
                   //calculate position
                    float x = col * tileSize;
                    float y = (totalRows - 1 - row) * tileSize;


                    //Terrain
                    switch (tile) {

                        // Ground
                        case 1:
                            StaticBody ground = new StaticBody(world,
                                    new city.cs.engine.BoxShape(tileSize / 2, tileSize / 2));
                            ground.setPosition(new Vec2(x, y));
                            break;

                        // Floating platform
                        case 2:
                            StaticBody platform = new StaticBody(world,
                                    new city.cs.engine.BoxShape(tileSize / 2, tileSize / 4));
                            platform.setPosition(new Vec2(x, y + 3));
                            break;

                        // Bridge
                        case 3:
                            StaticBody bridge = new StaticBody(world,
                                    new city.cs.engine.BoxShape(tileSize / 2, tileSize / 6));
                            bridge.setPosition(new Vec2(x, y + (tileSize / 3)));
                            break;

                        // Death floor
                        case 4:
                            StaticBody death = new StaticBody(world,
                                    new city.cs.engine.BoxShape(tileSize / 2, tileSize / 2));
                            death.setPosition(new Vec2(x, y));
                            death.addCollisionListener(e -> {
                                if (e.getOtherBody() instanceof Knight) {
                                    ((Knight) e.getOtherBody()).loseLife(finalView); // pass view
                                }
                            });
                            break;


                        //Zombie
                        case 5:
                            Zombie zombie = new Zombie(world, view, x, y + 2f);
                            break;

                        // Finish goal
                        case 6:
                            StaticBody finish = new StaticBody(world,
                                    new city.cs.engine.BoxShape(tileSize / 2, tileSize));
                            finish.setPosition(new Vec2(x, y + 1f));

                            finish.addCollisionListener(e -> {
                                if (e.getOtherBody() instanceof Knight) {
                                    isLevelComplete = true;
                                    world.stop();
                                }
                            });

                            break;
                    }
                }
                row++;
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    //Main Menu Setup
    public static void main(String[] args) {
        new GameMenu();
    }

    //Game Over Logic
    public void triggerGameOver() {
        isGameOver = true;
        world.stop();

        Timer transitionTimer = new Timer(3000, e -> {
            frame.dispose();
            new GameMenu();
        });
        transitionTimer.setRepeats(false);
        transitionTimer.start();
    }
}