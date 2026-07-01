package game;

import javax.sound.sampled.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class MusicManager {
    private static MusicManager instance = new MusicManager();
    private Clip backgroundMusic;
    private String currentMusicPath = "";
    private Map<String, Clip> soundCache = new HashMap<>();

    private MusicManager() {}

    public static MusicManager getInstance() { return instance; }

    public void playBackgroundMusic(String path) {
        try {
            if (path.equals(currentMusicPath) && backgroundMusic != null && backgroundMusic.isRunning()) {
                return;
            }
            if (backgroundMusic != null) {
                backgroundMusic.stop();
                backgroundMusic.close();
            }
            
            URL url = getClass().getResource(path);
            if (url == null) return;
            
            AudioInputStream ais = AudioSystem.getAudioInputStream(url);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(ais);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundMusic.start();
            currentMusicPath = path;
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void playSoundEffect(String path) {
        try {
            Clip clip = soundCache.get(path);
            if (clip == null) {
                URL url = getClass().getResource(path);
                if (url == null) return;
                AudioInputStream ais = AudioSystem.getAudioInputStream(url);
                clip = AudioSystem.getClip();
                clip.open(ais);
                soundCache.put(path, clip);
            }
            if (clip.isRunning()) clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void stopAllSoundEffects() {
        for (Clip clip : soundCache.values()) {
            if (clip.isRunning()) {
                clip.stop();
                clip.setFramePosition(0);
            }
        }
    }

    public void setBackgroundVolume(float volume) {
        if (backgroundMusic != null && backgroundMusic.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gainControl = (FloatControl) backgroundMusic.getControl(FloatControl.Type.MASTER_GAIN);
            // Convert linear 0.0-1.0 to Decibels
            float dB = (float) (Math.log(volume == 0 ? 0.0001 : volume) / Math.log(10.0) * 20.0);
            gainControl.setValue(Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), dB)));
        }
    }
}