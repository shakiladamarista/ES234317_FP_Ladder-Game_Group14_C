import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {
    private static boolean soundEnabled = true;
    private static float volumeLevel = 0.7f; // 0.0 to 1.0
    private static Map<String, Clip> soundClips = new HashMap<>();
    private static Clip backgroundMusic;

    // Sound file names
    private static final String DICE_ROLL_SOUND = "roll dice.wav";
    private static final String LINE_SOUND = "garis.wav";
    private static final String WIN_SOUND = "result.wav";
    private static final String BG_MUSIC = "background-music.wav";
    private static final String MOVE_SOUND = "langkah jalan.wav";
    private static final String FINAL_LAND_SOUND = "langkah terakhir.wav";

    public static void loadSounds() {
        try {
            // Load all sound effects
            loadSound("diceRoll", DICE_ROLL_SOUND);
            loadSound("line", LINE_SOUND);
            loadSound("win", WIN_SOUND);
            loadSound("move", MOVE_SOUND);
            loadSound("finalLand", FINAL_LAND_SOUND);

            // Load background music separately
            loadBackgroundMusic(BG_MUSIC);

            System.out.println("✓ All sounds loaded successfully!");
        } catch (Exception e) {
            System.err.println("✗ Error loading sounds: " + e.getMessage());
            e.printStackTrace();
            soundEnabled = false;
        }
    }

    private static void loadSound(String key, String fileName) {
        try {
            File soundFile = new File(fileName);
            if (!soundFile.exists()) {
                System.err.println("⚠ Sound file not found: " + fileName);
                return;
            }

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            soundClips.put(key, clip);
            System.out.println("  ✓ Loaded: " + fileName);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("  ✗ Failed to load sound: " + fileName);
            e.printStackTrace();
        }
    }

    private static void loadBackgroundMusic(String fileName) {
        try {
            File musicFile = new File(fileName);
            if (!musicFile.exists()) {
                System.err.println("⚠ Background music file not found: " + fileName);
                return;
            }

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicFile);
            backgroundMusic = AudioSystem.getClip();
            backgroundMusic.open(audioStream);
            System.out.println("  ✓ Loaded background music: " + fileName);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("  ✗ Failed to load background music: " + fileName);
            e.printStackTrace();
        }
    }

    private static void playSound(String key) {
        if (!soundEnabled || !soundClips.containsKey(key)) return;

        try {
            Clip clip = soundClips.get(key);
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            setClipVolume(clip, volumeLevel);
            clip.start();
        } catch (Exception e) {
            System.err.println("Error playing sound: " + key);
            e.printStackTrace();
        }
    }

    private static void setClipVolume(Clip clip, float volume) {
        if (clip == null) return;

        try {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            // Convert volume (0.0-1.0) to decibels
            // -80.0dB (minimum) to 6.0dB (maximum)
            float dB = (float) (Math.log(volume) / Math.log(10.0) * 20.0);
            // Clamp to valid range
            dB = Math.max(gainControl.getMinimum(), Math.min(dB, gainControl.getMaximum()));
            gainControl.setValue(dB);
        } catch (Exception e) {
            // Volume control not supported for this clip
        }
    }

    // 1. Saat roll dadu
    public static void playDiceRoll() {
        playSound("diceRoll");
    }

    // 2. Saat kena garis (naik tangga atau turun ular)
    public static void playLine() {
        playSound("line");
    }

    // 3. Saat ada result/menang
    public static void playWin() {
        playSound("win");
    }

    // 5. Saat player jalan (bukan langkah terakhir)
    public static void playMove() {
        playSound("move");
    }

    // 6. Saat player sampai angka terakhir (langkah terakhir)
    public static void playFinalLand() {
        playSound("finalLand");
    }

    // 4. Background music - play saat game start
    public static void playBackgroundMusic() {
        if (!soundEnabled || backgroundMusic == null) return;

        try {
            if (backgroundMusic.isRunning()) {
                backgroundMusic.stop();
            }
            backgroundMusic.setFramePosition(0);
            setClipVolume(backgroundMusic, volumeLevel * 0.5f); // Background music lebih pelan
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            System.out.println("🎵 Background music started");
        } catch (Exception e) {
            System.err.println("Error playing background music");
            e.printStackTrace();
        }
    }

    public static void stopBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
            System.out.println("🔇 Background music stopped");
        }
    }

    public static void pauseBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
        }
    }

    public static void resumeBackgroundMusic() {
        if (backgroundMusic != null && !backgroundMusic.isRunning() && soundEnabled) {
            backgroundMusic.start();
        }
    }

    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
        if (!enabled) {
            stopAllSounds();
        } else {
            playBackgroundMusic();
        }
    }

    public static boolean isSoundEnabled() {
        return soundEnabled;
    }

    public static void setVolume(float volume) {
        volumeLevel = Math.max(0.0f, Math.min(1.0f, volume));

        // Update volume for all clips
        for (Clip clip : soundClips.values()) {
            if (clip != null) {
                setClipVolume(clip, volumeLevel);
            }
        }

        // Update background music volume (lebih pelan)
        if (backgroundMusic != null) {
            setClipVolume(backgroundMusic, volumeLevel * 0.5f);
        }
    }

    public static float getVolume() {
        return volumeLevel;
    }

    private static void stopAllSounds() {
        for (Clip clip : soundClips.values()) {
            if (clip != null && clip.isRunning()) {
                clip.stop();
            }
        }
        stopBackgroundMusic();
    }

    public static void cleanup() {
        stopAllSounds();
        for (Clip clip : soundClips.values()) {
            if (clip != null) {
                clip.close();
            }
        }
        if (backgroundMusic != null) {
            backgroundMusic.close();
        }
        soundClips.clear();
        System.out.println("🧹 Sound resources cleaned up");
    }

    // Deprecated methods untuk backward compatibility
    @Deprecated
    public static void playClick() {
        // Optional - bisa dikosongkan atau pakai sound lain
    }

    @Deprecated
    public static void playBonus() {
        playLine();
    }
}