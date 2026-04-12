package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Fireball extends DynamicBody {

    private static final Shape SHAPE = new CircleShape(0.75f);

    private final BodyImage fireballRight = new BodyImage("data/fireball_right.png", 2f);
    private final BodyImage fireballLeft = new BodyImage("data/fireball_left.png", 2f);

    private boolean goingRight;
    private boolean reflected = false;

    public Fireball(World world, Vec2 position, boolean goRight) {
        super(world);

        new SolidFixture(this, SHAPE);
        setGravityScale(0);
        setPosition(position);

        this.goingRight = goRight;

        addImage(goingRight ? fireballRight : fireballLeft);

        if (goingRight) {
            setLinearVelocity(new Vec2(8, 0));
        } else {
            setLinearVelocity(new Vec2(-8, 0));
        }

        //Damages knight if not reflected
        addCollisionListener(e -> {
            if (e.getOtherBody() instanceof Knight k) {
                if (!reflected) {
                    k.loseLife();
                    destroy();
                }
            }
        });

        Sound.play("data/fireball.wav");
    }

   //Reflection Logic
    public void reflect(Knight knight) {

        if (reflected) return;

        reflected = true;

        goingRight = !goingRight;

        Vec2 v = getLinearVelocity();
        setLinearVelocity(new Vec2(-v.x * 1.5f, v.y));

        updateSprite();
    }

    //Sprite Flip
    private void updateSprite() {

        removeAllImages();

        addImage(goingRight ? fireballRight : fireballLeft);
    }

    public boolean isReflected() {
        return reflected;
    }

    public boolean isGoingRight() {
        return goingRight;
    }
}