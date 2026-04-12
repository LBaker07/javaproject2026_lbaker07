package game;

import java.awt.event.*;

public class KnightController implements KeyListener, MouseListener {

    private final Knight knight;

    public KnightController(Knight knight) {
        this.knight = knight;
    }

    //Movement
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (knight.isAttacking()) return;

        switch (code) {
            case KeyEvent.VK_A -> knight.startWalking(-5.5f);
            case KeyEvent.VK_D -> knight.startWalking(55.5f);
            case KeyEvent.VK_W -> {
                if (knight.getLinearVelocity().y == 0) {
                    knight.jump(11);
                    Sound.play("data/jump.wav");
                }
            }
            case KeyEvent.VK_S -> knight.crouch();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        switch (code) {
            case KeyEvent.VK_A, KeyEvent.VK_D -> knight.stopWalking();
            case KeyEvent.VK_S -> knight.standUp();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    //Attacking    @Override
    public void mousePressed(MouseEvent e) {
        knight.attack();
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseReleased(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}