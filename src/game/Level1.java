package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.io.*;

public class Level1 {

    private World world;
    private Game game;
    private UserView view;

    private final float tileSize = 2f;
    private int totalRows;
    private int totalCols;
    private float levelWidth;

    private Knight knight;

    public Level1(World world, Game game, UserView view, Knight knight) {
        this.world = world;
        this.game = game;
        this.view = view;
        this.knight = knight;

        totalRows = countRows("data/level1.csv");
        game.setBackground("data/background01.png");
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

        try (BufferedReader br = new BufferedReader(new FileReader("data/level1.csv"))) {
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
                                    new BoxShape(tileSize / 2, tileSize / 2));
                            ground.setPosition(new Vec2(x, y));
                            ground.addImage(new BodyImage("data/ground.png", tileSize));
                            break;

                        // Dirt
                        case 2:
                            StaticBody dirt = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 2));
                            dirt.setPosition(new Vec2(x, y));
                            dirt.addImage(new BodyImage("data/dirt.png", tileSize));
                            break;

                        // Floating platform
                        case 3:
                            StaticBody platform = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 4));
                            platform.setPosition(new Vec2(x, y + 3));
                            platform.addImage(new BodyImage("data/platform.png", tileSize));
                            break;

                        // Bridge
                        case 4:
                            StaticBody bridge = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 6));
                            bridge.setPosition(new Vec2(x, y + (tileSize / 3)));
                            bridge.addImage(new BodyImage("data/bridge.png", tileSize));
                            break;

                        // Death floor
                        case 5:
                            StaticBody death = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 2));

                            death.setPosition(new Vec2(x, y));
                            death.setName("death");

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

                        // Finish
                        case 7:
                            StaticBody finish = new StaticBody(world,
                                    new BoxShape(tileSize, tileSize * 2));
                            finish.setPosition(new Vec2(x, y + 1));
                            finish.addImage(new BodyImage("data/finish.png", tileSize * 2));

                            finish.addCollisionListener(e -> {
                                if (e.getOtherBody() instanceof Knight) {
                                    game.goToLevel2();
                                }
                            });
                            break;

                            //Pickup
                        case 8:
                            new Pickup(world, game, x, y + 1f);
                            break;
                    }
                }
                row++;
            }

        } catch (Exception e) { e.printStackTrace(); }
    }
}