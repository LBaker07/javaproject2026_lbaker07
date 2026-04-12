package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Lavaball extends DynamicBody {

    // ===== SHAPE =====
    private static final Shape BALL_SHAPE = new CircleShape(0.4f);

    private final BodyImage image = new BodyImage("data/lavaball.png", 1.2f);

    private float jumpForce = 12.5f;

    public Lavaball(World world, float x, float y) {
        super(world);

        new SolidFixture(this, new CircleShape(0.2f));

        //Damaging Player
        Sensor sensor = new Sensor(this, BALL_SHAPE);

        sensor.addSensorListener(new SensorListener() {
            @Override
            public void beginContact(SensorEvent e) {
                if (e.getContactBody() instanceof Knight) {
                    ((Knight) e.getContactBody()).loseLife();
                }
            }

            @Override
            public void endContact(SensorEvent e) {}
        });

        addImage(image);


        //Bouncing
        setPosition(new Vec2(x, y));
        setGravityScale(1);

        addCollisionListener(e -> {

            Body other = e.getOtherBody();

            if (other instanceof StaticBody) {
                onHitFloor();
            }
        });
    }

    public void onHitFloor() {
        bounce();
    }

    //Bounce Sound
    private void bounce() {
        setLinearVelocity(new Vec2(0, 0));
        applyImpulse(new Vec2(0, jumpForce));

        Sound.play("data/lavaball.wav");
    }
}