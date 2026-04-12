package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Pickup extends StaticBody {

    private static final Shape SHAPE = new CircleShape(0.5f);

    private final BodyImage image = new BodyImage("data/pickup.png", 1.5f);

    private Game game;

    public Pickup(World world, Game game, float x, float y) {
        super(world);

        this.game = game;

        addImage(image);
        setPosition(new Vec2(x, y-1f));

        Sensor sensor = new Sensor(this, SHAPE);

        sensor.addSensorListener(new SensorListener() {
            @Override
            public void beginContact(SensorEvent e) {
                if (e.getContactBody() instanceof Knight) {
                    game.addScore(3000);
                    destroy();
                    Sound.play("data/pickup.wav");
                }
            }

            @Override
            public void endContact(SensorEvent e) {
            }
        });
    }
}