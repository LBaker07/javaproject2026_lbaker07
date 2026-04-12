package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

import javax.swing.*;

public class Boss extends Walker implements StepListener {

    private static final Shape BOSS_SHAPE = new BoxShape(3f, 4f);

    private final BodyImage bossImage = new BodyImage("data/devil.gif", 10f);

    private Timer laughTimer;

    private final Knight target;
    private final World world;

    private int health = 10;

    private int fireCooldown = 0;
    private final int fireDelay = 600;

    private final float spawnX;
    private final float spawnY;

    public Boss(World world, Knight target, float x, float y) {
        super(world);

        this.world = world;
        this.target = target;

        this.spawnX = x;
        this.spawnY = y;

        new SolidFixture(this, BOSS_SHAPE);

        setGravityScale(0);
        setPosition(new Vec2(x, y));

        addImage(bossImage);

        world.addStepListener(this);

        startLaughing();
    }

    //Keeps boss in place
    @Override
    public void preStep(StepEvent e) {

        setPosition(new Vec2(spawnX, spawnY));
        setLinearVelocity(new Vec2(0, 0));
        setAngularVelocity(0);

        fireCooldown++;

        if (fireCooldown >= fireDelay) {
            shootFireball();
            fireCooldown = 0;
        }
    }

    @Override
    public void postStep(StepEvent e) {}

    //Fireballs
    private void shootFireball() {

        boolean goRight = target.getPosition().x > spawnX;

        new Fireball(
                world,
                new Vec2(spawnX-0.5f, spawnY ),
                goRight
        );
    }


    //Damage Logic
    public void takeDamage() {

        health--;

        Sound.play("data/hit.wav");

        if (health <= 0) {
            die();
        }
    }

    //Boss Death
    private void die() {

        if (laughTimer != null) {
            laughTimer.stop();
        }

        Sound.play("data/boss_defeated.wav");
        destroy();
    }

   //Fireball Reflection
    {
        addCollisionListener(e -> {

            if (e.getOtherBody() instanceof Fireball fb) {

                if (fb.isReflected()) {
                    takeDamage();
                    fb.destroy();
                }
            }
        });
    }

    //Boss Laughs Periodically
    private void startLaughing() {

        laughTimer = new Timer(5000, e -> {

            if (health > 0) {
                Sound.play("data/laugh.wav");
            } else {
                laughTimer.stop(); // safety
            }

        });

        laughTimer.start();
    }
}