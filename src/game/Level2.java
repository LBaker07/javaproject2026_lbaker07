package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.io.*;

public class Level2 {

    private World world;
    private Game game;
    private UserView view;

    private final float tileSize = 2f;
    private int totalRows;
    private int totalCols;
    private float levelWidth;

    private Knight knight;

    public Level2(World world, Game game, UserView view, Knight knight) {
        this.world = world;
        this.game = game;
        this.view = view;
        this.knight = knight;

        totalRows = countRows("data/level2.csv");
        game.setBackground("data/background02.png");
    }

    private int countRows(String fileName) {
        int rows = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            while (br.readLine() != null) rows++;
        } catch (Exception e) { e.printStackTrace(); }
        return rows;
    }

    public void loadLevel() {

        final UserView finalView = view;

        try (BufferedReader br = new BufferedReader(new FileReader("data/level2.csv"))) {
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

                        // Stone
                        case 1:
                            StaticBody stone = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 2));
                            stone.setPosition(new Vec2(x, y));
                            stone.addImage(new BodyImage("data/stone.png", tileSize));
                            break;

                        // Floating platform
                        case 2:
                            StaticBody platform = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 4));
                            platform.setPosition(new Vec2(x, y + 3));
                            platform.addImage(new BodyImage("data/stone_platform.png", tileSize));
                            break;

                        // Bridge
                        case 3:
                            StaticBody bridge = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 6));
                            bridge.setPosition(new Vec2(x, y + (tileSize / 3)));
                            bridge.addImage(new BodyImage("data/bridge.png", tileSize));
                            break;

                        case 4:
                            StaticBody lava = new StaticBody(world);

                            Shape shape = new BoxShape(tileSize / 2, tileSize / 2);
                            Sensor lavaSensor = new Sensor(lava, shape);

                            lava.setPosition(new Vec2(x, y));

                            lava.addImage(new BodyImage("data/lava.png", tileSize));

                            lavaSensor.addSensorListener(new SensorListener() {
                                @Override
                                public void beginContact(SensorEvent e) {
                                    if (e.getContactBody() instanceof Knight) {
                                        ((Knight) e.getContactBody()).loseLife();
                                    }
                                }

                                @Override
                                public void endContact(SensorEvent e) {}
                            });
                            break;

                        // Death floor
                        case 5:
                            StaticBody death = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 2));

                            death.setPosition(new Vec2(x, y));
                            death.setName("death"); // 👈 REQUIRED

                            death.addCollisionListener(e -> {
                                if (e.getOtherBody() instanceof Knight) {
                                    ((Knight) e.getOtherBody()).loseLife();
                                }
                            });
                            break;

                            //Zombie
                        case 6:
                            new Zombie(world, view, game, x, y + 2f);
                            break;

                            //Lavaball
                        case 7:
                            new Lavaball(world, x, y);
                            break;

                            //Pickup
                            case 8:
                            new Pickup(world, game, x, y + 1f);
                            break;

                        // Finish
                        case 9:
                            StaticBody finish = new StaticBody(world,
                                    new BoxShape(tileSize, tileSize * 2));
                            finish.setPosition(new Vec2(x, y + 1));
                            finish.addImage(new BodyImage("data/finish.png", tileSize * 2));

                            finish.addCollisionListener(e -> {
                                if (e.getOtherBody() instanceof Knight) {
                                    game.goToLevel3();
                                }
                            });
                            break;


                    }
                }
                row++;
            }

        } catch (Exception e) { e.printStackTrace(); }

    }
}