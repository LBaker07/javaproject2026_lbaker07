package game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KnightController implements KeyListener {

    private final Knight knight;

    public KnightController(Knight knight) {
        this.knight = knight;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_A -> knight.startWalking(-5);
            case KeyEvent.VK_D -> knight.startWalking(5);
            case KeyEvent.VK_W -> knight.jump(12);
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
    public void keyTyped(KeyEvent e) {
        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_S -> knight.crouch();
        }
    }
}
