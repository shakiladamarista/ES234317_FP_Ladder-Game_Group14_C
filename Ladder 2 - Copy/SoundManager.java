import javax.sound.sampled.*;
import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class SoundManager {

    private static boolean soundEnabled = true;
    private static float volumeLevel = 0.7f;

    private static final Map<String, Clip> soundClips = new HashMap<>();
    private static Clip backgroundMusic;

    // ===== FILE NAMES =====
    private static final String DICE_ROLL_SOUND = "roll_dice.wav";
    private static final String LINE_SOUND = "garis.wav";
    private static final String WIN_SOUND = "result.wav";
    private static final String BG_MUSIC = "background-music.wav";
    private static final String MOVE_SOUND = "langkah_jalan.wav";
    private static final String FINAL_LAND_SOUND = "langkah_terakhir.wav";

    // ===== LOAD SEMUA SOUNDS =====
    public static void loadSounds() {
        System.out.println("\n========================================");
        System.out.println("🔊 MEMUAT SUARA...");
        System.out.println("========================================");

        // Load sound effects
        loadSound("diceRoll", DICE_ROLL_SOUND);
        loadSound("line", LINE_SOUND);
        loadSound("win", WIN_SOUND);
        loadSound("move", MOVE_SOUND);
        loadSound("finalLand", FINAL_LAND_SOUND);

        // Load background music
        loadBackgroundMusic(BG_MUSIC);

        System.out.println("========================================");
        System.out.println("📊 Summary: " + soundClips.size() + " sounds loaded");
        System.out.println("========================================\n");
    }

    // ===== LOAD SINGLE SOUND FILE =====
    private static void loadSound(String key, String fileName) {
        Clip clip = null;

        // Method 1: Load dari folder "sound/" di root project
        try {
            String projectDir = System.getProperty("user.dir");
            File soundFile = new File(projectDir + "/sound/" + fileName);

            System.out.println("🔍 Mencari: " + soundFile.getAbsolutePath());

            if (soundFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);

                // Convert ke PCM jika perlu
                AudioFormat baseFormat = audioStream.getFormat();
                AudioFormat decodedFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        baseFormat.getSampleRate(),
                        16,
                        baseFormat.getChannels(),
                        baseFormat.getChannels() * 2,
                        baseFormat.getSampleRate(),
                        false
                );

                AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, audioStream);

                clip = AudioSystem.getClip();
                clip.open(decodedStream);

                soundClips.put(key, clip);
                System.out.println("✅ BERHASIL: " + fileName);
                return;
            } else {
                System.out.println("❌ File tidak ada di: " + soundFile.getAbsolutePath());
            }
        } catch (Exception e) {
            System.out.println("❌ Error method 1: " + e.getMessage());
        }

        // Method 2: Load dari resources (jika ada di src/sound/)
        try {
            URL url = SoundManager.class.getResource("/sound/" + fileName);
            if (url != null) {
                System.out.println("🔍 Mencoba dari resources: " + url);

                AudioInputStream audioStream = AudioSystem.getAudioInputStream(url);
                AudioFormat baseFormat = audioStream.getFormat();
                AudioFormat decodedFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        baseFormat.getSampleRate(),
                        16,
                        baseFormat.getChannels(),
                        baseFormat.getChannels() * 2,
                        baseFormat.getSampleRate(),
                        false
                );

                AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, audioStream);

                clip = AudioSystem.getClip();
                clip.open(decodedStream);

                soundClips.put(key, clip);
                System.out.println("✅ BERHASIL dari resources: " + fileName);
                return;
            }
        } catch (Exception e) {
            System.out.println("❌ Error method 2: " + e.getMessage());
        }

        System.err.println("⚠️  GAGAL LOAD: " + fileName + " - File akan di-skip");
    }

    // ===== LOAD BACKGROUND MUSIC =====
    private static void loadBackgroundMusic(String fileName) {
        try {
            String projectDir = System.getProperty("user.dir");
            File soundFile = new File(projectDir + "/sound/" + fileName);

            System.out.println("🔍 Loading background music: " + soundFile.getAbsolutePath());

            if (soundFile.exists()) {
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
                AudioFormat baseFormat = audioStream.getFormat();
                AudioFormat decodedFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        baseFormat.getSampleRate(),
                        16,
                        baseFormat.getChannels(),
                        baseFormat.getChannels() * 2,
                        baseFormat.getSampleRate(),
                        false
                );

                AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, audioStream);

                backgroundMusic = AudioSystem.getClip();
                backgroundMusic.open(decodedStream);

                System.out.println("✅ Background music loaded");
            } else {
                System.out.println("⚠️  Background music tidak ditemukan (optional)");
            }
        } catch (Exception e) {
            System.out.println("⚠️  Background music gagal dimuat: " + e.getMessage());
        }
    }

    // ===== PLAY SOUND =====
    private static void playSound(String key) {
        if (!soundEnabled) {
            System.out.println("🔇 Sound disabled, tidak play: " + key);
            return;
        }

        Clip clip = soundClips.get(key);
        if (clip == null) {
            System.err.println("⚠️  Sound tidak ada: " + key);
            return;
        }

        try {
            // Stop jika sedang main
            if (clip.isRunning()) {
                clip.stop();
            }

            // Reset ke awal
            clip.setFramePosition(0);

            // Set volume
            setClipVolume(clip, volumeLevel);

            // Play!
            clip.start();

            System.out.println("🔊 Playing: " + key);

        } catch (Exception e) {
            System.err.println("❌ Error playing " + key + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ===== SET VOLUME =====
    private static void setClipVolume(Clip clip, float volume) {
        try {
            if (clip == null) return;

            volume = Math.max(0.0001f, Math.min(1.0f, volume));

            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (Math.log10(volume) * 20.0);
                float clampedDB = Math.max(gainControl.getMinimum(), Math.min(dB, gainControl.getMaximum()));
                gainControl.setValue(clampedDB);
            }
        } catch (Exception e) {
            System.err.println("⚠️  Tidak bisa set volume: " + e.getMessage());
        }
    }

    // ===== PUBLIC METHODS =====
    public static void playDiceRoll() {
        playSound("diceRoll");
    }

    public static void playLine() {
        playSound("line");
    }

    public static void playWin() {
        playSound("win");
    }

    public static void playMove() {
        playSound("move");
    }

    public static void playFinalLand() {
        playSound("finalLand");
    }

    public static void playClick() {
        // Kalau belum ada click.wav, pakai dice roll
        if (soundClips.containsKey("click")) {
            playSound("click");
        } else {
            playSound("diceRoll");
        }
    }

    public static void playBonus() {
        // Kalau belum ada bonus.wav, pakai win
        if (soundClips.containsKey("bonus")) {
            playSound("bonus");
        } else {
            playSound("win");
        }
    }

    // ===== BACKGROUND MUSIC =====
    public static void playBackgroundMusic() {
        if (!soundEnabled || backgroundMusic == null) {
            return;
        }

        try {
            if (backgroundMusic.isRunning()) {
                backgroundMusic.stop();
            }

            backgroundMusic.setFramePosition(0);
            setClipVolume(backgroundMusic, volumeLevel * 0.3f); // 30% volume untuk BGM
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);

            System.out.println("🎵 Background music playing...");
        } catch (Exception e) {
            System.err.println("❌ Error playing background music: " + e.getMessage());
        }
    }

    public static void stopBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
            System.out.println("⏹️  Background music stopped");
        }
    }

    public static void pauseBackgroundMusic() {
        if (backgroundMusic != null && backgroundMusic.isRunning()) {
            backgroundMusic.stop();
        }
    }

    public static void resumeBackgroundMusic() {
        if (backgroundMusic != null && soundEnabled) {
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    // ===== SETTINGS =====
    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
        System.out.println("🔊 Sound " + (enabled ? "ENABLED" : "DISABLED"));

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
        volumeLevel = Math.max(0f, Math.min(1f, volume));
        System.out.println("🔊 Volume: " + (int)(volumeLevel * 100) + "%");

        // Update semua clip yang ada
        for (Clip clip : soundClips.values()) {
            if (clip != null) {
                setClipVolume(clip, volumeLevel);
            }
        }

        if (backgroundMusic != null) {
            setClipVolume(backgroundMusic, volumeLevel * 0.3f);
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
        System.out.println("🧹 Cleaning up sounds...");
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
        System.out.println("✅ Sound cleanup complete");
    }
}