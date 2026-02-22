package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;
import javax.swing.Timer;

public class Knight extends Walker {

    //Knight Shapes
    private static final Shape STAND_SHAPE =
            new PolygonShape(0.98f,-1.99f, -0.99f,-1.97f, -1.01f,2.01f, 0.97f,2.0f, 0.98f,-1.98f);

    private static final Shape CROUCH_SHAPE =
            new PolygonShape(-1.01f, -2.02f, 0.98f, -2.02f, 1.08f, 0.13f, 0.68f, 1.1f, 0.94f, 1.98f, -1.03f, -0.5f);

    //Knight Images
    private final BodyImage idleRight = new BodyImage("data/knight_idle.png", 4);
    private final BodyImage idleLeft = new BodyImage("data/knight_lidle.png", 4);
    private final BodyImage walkRight = new BodyImage("data/knight_rwalk.gif", 4);
    private final BodyImage walkLeft = new BodyImage("data/knight_lwalk.gif", 4);
    private final BodyImage crouchRight = new BodyImage("data/knight_crouch.png", 4);
    private final BodyImage crouchLeft = new BodyImage("data/knight_lcrouch.png", 4);
    private final BodyImage deadImage = new BodyImage("data/knight_dead.png", 2);

    private BodyImage currentImage;

    private SolidFixture standFixture;
    private SolidFixture crouchFixture;

    private boolean facingRight = true;
    private boolean crouching = false;
    private boolean dead = false;

    //Life Counter & Spawning
    private int lives = 3;
    private Vec2 spawnPosition;

    public Knight(World world) {
        super(world);
        standFixture = new SolidFixture(this, STAND_SHAPE);

        currentImage = idleRight;
        addImage(currentImage);
    }

    //Movement
    @Override
    public void startWalking(float speed) {
        if (crouching || dead) return; //if dead/crouching, don't walk

        super.startWalking(speed); //applies movement force
        facingRight = speed > 0;

        //Directional Walking Animation
        if (speed > 0) switchImage(walkRight);
        else if (speed < 0) switchImage(walkLeft);
    }

    @Override
    public void stopWalking() {
        super.stopWalking(); //sets velocity to 0

        if (dead) return; //if dead, switch to dead frame

        if (!crouching) {
            switchImage(facingRight ? idleRight : idleLeft);
            //when crouching, won't change animation, stays in correct direction
        }
    }

    @Override
    public void jump(float speed) {
        if (dead) return; //when dead, can't jump
        super.jump(speed);
    }

    public void crouch() {
        if (crouching || dead) return;

        crouching = true;
        standFixture.destroy();
        crouchFixture = new SolidFixture(this, CROUCH_SHAPE);

        stopWalking();
        switchImage(facingRight ? crouchRight : crouchLeft);
    }

    public void standUp() {
        if (!crouching || dead) return;

        crouching = false;
        crouchFixture.destroy();
        standFixture = new SolidFixture(this, STAND_SHAPE);

        switchImage(facingRight ? idleRight : idleLeft); //maintains facing correct direction
    }

    private void switchImage(BodyImage image) {
        if (currentImage == image) return; //do nothing if using same image

        //Correctly Update Images
        removeAllImages();
        currentImage = image;
        addImage(currentImage);
    }

    //Lives Logic

    public int getLives() {
        return lives;
    }
    public void setSpawnPosition(Vec2 spawn) {
        spawnPosition = spawn;
    }
    public boolean isDead() {
        return dead;
    }
    public void loseLife(UserView view) {

        if (dead) return; //prevents double life loss

        dead = true;
        lives--;

        //stop movement
        stopWalking();
        setLinearVelocity(new Vec2(0, 0));
        setAngularVelocity(0);

        switchImage(deadImage);

        //Respawn Timer
        Timer timer = new Timer(3000, e -> {

            if (lives > 0) {
                respawn(view);
            } else {
                destroy();
            }

        });

        timer.setRepeats(false);
        timer.start();
    }

    private void respawn(UserView view) {

        // Reset game physics
        setLinearVelocity(new Vec2(0, 0));
        setAngularVelocity(0);
        setPosition(spawnPosition);

        dead = false;

        //Upon respawn, set correct sprite
        switchImage(facingRight ? idleRight : idleLeft);

        //Re-Centre Camera upon respawn
        if (view != null) {
            view.setCentre(spawnPosition);
        }
    }
}