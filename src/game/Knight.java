package game;

import city.cs.engine.*;
import org.jbox2d.common.Vec2;

public class Knight extends Walker {

    private Game game;

   //Knight Shapes
    private static final Shape STAND_SHAPE = new PolygonShape(-1.01f, -2.02f, 0.98f, -2.02f, 1.08f, 0.13f, 0.68f, 1.99f, -0.94f, 1.98f, -1.03f, -0.5f);

    private static final Shape CROUCH_SHAPE =
            new PolygonShape(-1.01f, -2.02f, 0.98f, -2.02f, 1.08f, 0.13f, 0.68f, 1.1f, -0.94f, 1.98f, -1.03f, -0.5f);

    //Images
    private final BodyImage idleRight = new BodyImage("data/knight_idle.png", 4);
    private final BodyImage idleLeft = new BodyImage("data/knight_lidle.png", 4);
    private final BodyImage walkRight = new BodyImage("data/knight_rwalk.gif", 4);
    private final BodyImage walkLeft = new BodyImage("data/knight_lwalk.gif", 4);
    private final BodyImage crouchRight = new BodyImage("data/knight_crouch.png", 4);
    private final BodyImage crouchLeft = new BodyImage("data/knight_lcrouch.png", 4);
    private final BodyImage attackRight = new BodyImage("data/knight_attack.png", 4);
    private final BodyImage attackLeft = new BodyImage("data/knight_lattack.png", 4);
    private final BodyImage deadImage = new BodyImage("data/knight_dead.png", 2);

    private BodyImage currentImage;

    private SolidFixture standFixture;
    private SolidFixture crouchFixture;

    private boolean facingRight = true;
    private boolean crouching = false;
    private boolean attacking = false;
    private boolean dead = false;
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
        if (crouching || dead) return;

        super.startWalking(speed);

        if (speed != 0) facingRight = speed > 0;

        if (!attacking) {
            if (speed > 0) switchImage(walkRight);
            else if (speed < 0) switchImage(walkLeft);
        }
    }

    @Override
    public void stopWalking() {
        super.stopWalking();

        if (!crouching && !attacking && !dead) {
            switchImage(facingRight ? idleRight : idleLeft);
        }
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
        if (!crouching) return;

        crouching = false;

        crouchFixture.destroy();
        standFixture = new SolidFixture(this, STAND_SHAPE);

        switchImage(facingRight ? idleRight : idleLeft);
    }

    private void switchImage(BodyImage image) {
        if (currentImage == image) return;

        removeAllImages();
        currentImage = image;
        addImage(currentImage);
    }

   //Attack
    public boolean isAttacking() {
        return attacking;
    }

    public void attack() {
        if (attacking || dead) return;

        attacking = true;

        Sound.play("data/slash.wav");

        float vx = getLinearVelocity().x;
        if (vx != 0) facingRight = vx > 0;

        switchImage(facingRight ? attackRight : attackLeft);

        createAttackHitbox();

        new javax.swing.Timer(300, e -> {
            attacking = false;
            switchImage(facingRight ? idleRight : idleLeft);
            ((javax.swing.Timer) e.getSource()).stop();
        }).start();
    }


    //Sword Hitbox
    private void createAttackHitbox() {

        World world = getWorld();

        Shape attackShape = new BoxShape(1.0f, 0.5f);

        DynamicBody hitbox = new DynamicBody(world);
        hitbox.setGravityScale(0);

        Sensor sensor = new Sensor(hitbox, attackShape);

        float offset = 1.5f;
        float yOffset = 0.3f;

        StepListener follow = new StepListener() {
            @Override
            public void preStep(StepEvent e) {
                Vec2 pos = getPosition();

                hitbox.setPosition(new Vec2(
                        facingRight ? pos.x + offset : pos.x - offset,
                        pos.y + yOffset
                ));
            }

            @Override
            public void postStep(StepEvent e) {}
        };

        world.addStepListener(follow);

       //Collision on enemy
        sensor.addSensorListener(new SensorListener() {
            @Override
            public void beginContact(SensorEvent e) {

                // 🧟 Zombie hit
                if (e.getContactBody() instanceof Zombie) {
                    ((Zombie) e.getContactBody()).takeDamage();
                    Sound.play("data/hit.wav");
                }

                //Fireball reflect
                if (e.getContactBody() instanceof Fireball fb) {

                    if (!fb.isReflected()) {

                        fb.reflect(Knight.this);
                    }
                }
            }

            @Override
            public void endContact(SensorEvent e) {}
        });

        new javax.swing.Timer(200, e -> {
            hitbox.destroy();
            world.removeStepListener(follow);
            ((javax.swing.Timer) e.getSource()).stop();
        }).start();
    }

    //Lives Logic
    public int getLives() {
        return lives;
    }

    public void setSpawnPosition(Vec2 spawn) {
        spawnPosition = spawn;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    //Lost Lives
    public void loseLife() {
        if (dead) return;

        dead = true;
        lives--;

        Sound.play("data/death_sound.wav");

        stopWalking();
        setLinearVelocity(new Vec2(0, 0));
        setAngularVelocity(0);
        setGravityScale(0);

        standFixture.destroy();
        if (crouchFixture != null) crouchFixture.destroy();

        Shape deadShape = new BoxShape(1f, 0.5f);
        new SolidFixture(this, deadShape);

        Vec2 pos = getPosition();
        setPosition(new Vec2(pos.x, pos.y - 1f));

        switchImage(deadImage);

        new javax.swing.Timer(3000, e -> {
            if (lives > 0) {
                respawn();
                setGravityScale(1);

                standFixture = new SolidFixture(this, STAND_SHAPE);

                dead = false;
                switchImage(facingRight ? idleRight : idleLeft);
            } else {
                destroy();
            }
            ((javax.swing.Timer) e.getSource()).stop();
        }).start();
    }

    //Respawn
    private void respawn() {
        setPosition(spawnPosition);
        setLinearVelocity(new Vec2(0, 0));
        setAngularVelocity(0);
    }
}