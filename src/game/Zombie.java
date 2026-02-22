package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Zombie extends Walker implements StepListener {

    private static final Shape ZOMBIE_SHAPE = new BoxShape(1f, 2f);

    private final BodyImage zombieLeft = new BodyImage("data/zombie_left.gif", 4f);
    private final BodyImage zombieRight = new BodyImage("data/zombie_right.gif", 4f);

    private BodyImage currentImage;

    private float speed = 0.05f; // manual horizontal movement per step
    private boolean movingRight = true;

    private UserView view;

    public Zombie(World world, UserView view, float startX, float startY) {
        super(world);
        this.view = view;

        // Physics fixture for platforms only
        new SolidFixture(this, ZOMBIE_SHAPE);

        setGravityScale(1); // affected by gravity
        setLinearVelocity(new Vec2(0, 0));

        setPosition(new Vec2(startX, startY));
        currentImage = zombieRight;
        addImage(currentImage);

        // Step listener for movement
        world.addStepListener(this);

        // Collision with walls to reverse direction
        addCollisionListener(e -> {
            if (e.getOtherBody() instanceof StaticBody) {
                reverseDirection();
            }
            // Kill knight on contact
            if (e.getOtherBody() instanceof Knight) {
                ((Knight) e.getOtherBody()).loseLife(view);
            }
        });
    }

    @Override
    public void preStep(StepEvent e) {
        Vec2 pos = getPosition();

        // Manual horizontal movement
        if (movingRight) {
            setPosition(new Vec2(pos.x + speed, pos.y));
            switchImage(zombieRight);
        } else {
            setPosition(new Vec2(pos.x - speed, pos.y));
            switchImage(zombieLeft);
        }

        // Optional: prevent falling through platforms
        // Could implement platform edge detection here
    }

    @Override
    public void postStep(StepEvent e) {
        // Not needed
    }

    private void reverseDirection() {
        movingRight = !movingRight;
    }

    private void switchImage(BodyImage img) {
        if (currentImage == img) return;
        removeAllImages();
        currentImage = img;
        addImage(currentImage);
    }
}