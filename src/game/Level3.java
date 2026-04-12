package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import java.io.*;

public class Level3 {

    private World world;
    private Game game;
    private UserView view;

    private final float tileSize = 2f;
    private int totalRows = 0;

    private Knight knight;

    public Level3(World world, Game game, UserView view, Knight knight) {
        this.world = world;
        this.game = game;
        this.view = view;
        this.knight = knight;

        totalRows = countRows("data/level3.csv");
        game.setBackground("data/background03.png");
    }

    private int countRows(String fileName) {
        int rows = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            while (br.readLine() != null) rows++;
        } catch (Exception e) { e.printStackTrace(); }
        return rows;
    }

    public void loadLevel() {

        try (BufferedReader br = new BufferedReader(new FileReader("data/level3.csv"))) {
            String line;
            int row = 0;

            while ((line = br.readLine()) != null) {

                String[] values = line.split(",");

                for (int col = 0; col < values.length; col++) {

                    // ✅ CLEAN VALUE (FIXES YOUR CRASH)
                    String clean = values[col].trim().replace("\uFEFF", "");

                    if (clean.isEmpty()) continue;

                    int tile = Integer.parseInt(clean);

                    float x = col * tileSize;
                    float y = (totalRows - 1 - row) * tileSize;

                    switch (tile) {

                        //Floor
                        case 1:
                            StaticBody stone = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 2));
                            stone.setPosition(new Vec2(x, y));
                            stone.addImage(new BodyImage("data/floor.png", tileSize));
                            break;

                        //Bridge
                        case 2:
                            StaticBody bridge = new StaticBody(world,
                                    new BoxShape(tileSize / 2, tileSize / 6));
                            bridge.setPosition(new Vec2(x, y + (tileSize / 3)));
                            bridge.addImage(new BodyImage("data/bridge.png", tileSize));
                            break;

                        //Death Floor
                        case 3:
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

                        //Boss
                        case 4:
                            new Boss(world, knight, x , y + 1);
                            break;

                        //Finish
                        case 5:
                            StaticBody finish = new StaticBody(world,
                                    new BoxShape(tileSize, tileSize * 2));

                            finish.setPosition(new Vec2(x, y + 1));
                            finish.addImage(new BodyImage("data/princess.png", tileSize * 2));

                            finish.addCollisionListener(e -> {
                                if (e.getOtherBody() instanceof Knight) {
                                    game.triggerVictory();
                                }
                            });
                            break;
                    }
                }
                row++;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}