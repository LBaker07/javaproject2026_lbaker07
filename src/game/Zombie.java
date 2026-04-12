package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Zombie extends Walker implements StepListener {

    private static final Shape ZOMBIE_SHAPE = new BoxShape(1f, 2f);

    private final BodyImage zombieLeft = new BodyImage("data/zombie_left.gif", 4f);
    private final BodyImage zombieRight = new BodyImage("data/zombie_right.gif", 4f);

    private BodyImage currentImage;

    private float speed = 0.05f;
    private boolean movingRight = true;

    private UserView view;
    private Game game;

    private int lives = 1;

    public Zombie(World world, UserView view, Game game, float startX, float startY) {
        super(world);
        this.view = view;
        this.game = game;

        new SolidFixture(this, ZOMBIE_SHAPE);

        setGravityScale(1);
        setLinearVelocity(new Vec2(0, 0));

        setPosition(new Vec2(startX, startY));
        currentImage = zombieRight;
        addImage(currentImage);

        world.addStepListener(this);

        addCollisionListener(e -> {
            if (e.getOtherBody() instanceof StaticBody) {
                reverseDirection();
            }

            if (e.getOtherBody() instanceof Knight) {
                ((Knight) e.getOtherBody()).loseLife();
            }
        });
    }

    public void takeDamage() {
        lives--;
        if (lives <= 0) {
            destroy();
            game.addScore(1000);
        }
    }

    @Override
    public void preStep(StepEvent e) {
        Vec2 pos = getPosition();

        if (movingRight) {
            setPosition(new Vec2(pos.x + speed, pos.y));
            switchImage(zombieRight);
        } else {
            setPosition(new Vec2(pos.x - speed, pos.y));
            switchImage(zombieLeft);
        }
    }

    @Override
    public void postStep(StepEvent e) {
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