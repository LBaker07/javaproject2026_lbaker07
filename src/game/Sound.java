package game;

import javax.sound.sampled.*;
import java.io.File;
import java.util.ArrayList;

public class Sound {

    private static final ArrayList<Clip> activeClips = new ArrayList<>();
    private static Clip music;

    public static void play(String file) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(file));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);

            activeClips.add(clip);
            clip.start();

            clip.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) {
                    clip.close();
                    activeClips.remove(clip);
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //Looping Music
    public static void playMusic(String file) {
        try {
            stopMusic();

            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(file));
            music = AudioSystem.getClip();
            music.open(audio);
            music.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void stopMusic() {
        if (music != null) {
            music.stop();
            music.close();
            music = null;
        }
    }

    public static void stopAll() {
        ArrayList<Clip> copy = new ArrayList<>(activeClips);

        for (Clip clip : copy) {
            clip.stop();
            clip.close();
        }

        activeClips.clear();
    }
}