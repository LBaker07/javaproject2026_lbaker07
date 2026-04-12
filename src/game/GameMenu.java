package game;

import city.cs.engine.*;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;


public class GameMenu extends JPanel {

    private Image backgroundImage;
    private JFrame frame;
    private Clip menuMusic;

    public GameMenu() {
        try {
            backgroundImage = ImageIO.read(new File("data/menu_background.png"));
        } catch (IOException ignored) {
        }

        playMusic();

        int imgWidth = backgroundImage.getWidth(null);
        int imgHeight = backgroundImage.getHeight(null);
        this.setPreferredSize(new Dimension(imgWidth, imgHeight));
        this.setLayout(null); //

        //Invisible Start and Finish Buttons over text
        JButton startButton = createInvisibleButton();
        JButton exitButton = createInvisibleButton();

        startButton.setBounds(imgWidth / 2 - 75, (int)(imgHeight * 0.55), 150, 60);
        exitButton.setBounds(imgWidth / 2 - 60, (int)(imgHeight * 0.68), 120, 60);

        startButton.addActionListener(e -> {
            if (menuMusic != null && menuMusic.isRunning()) {
                menuMusic.stop();
            }
            frame.dispose();
            new Game();
        });

        exitButton.addActionListener(e -> System.exit(0));

        this.add(startButton);
        this.add(exitButton);

        frame = new JFrame("Chivalry's Strive");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(this);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }

    private JButton createInvisibleButton() {
        JButton btn = new JButton();
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void playMusic() {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                    new File("data/menu_theme.wav"));

            menuMusic = AudioSystem.getClip();
            menuMusic.open(audio);
            menuMusic.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    }
}