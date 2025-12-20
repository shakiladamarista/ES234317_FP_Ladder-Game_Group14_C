// BASE: SoundManager dikosongkan - untuk diisi teman Anda
public class SoundManager {
    private static boolean soundEnabled = true;
    private static float volumeLevel = 0.7f;

    public static void loadSounds() {
        System.out.println("Sound system not implemented yet");
    }

    public static void playBackgroundMusic() {
        // To be implemented
    }

    public static void stopBackgroundMusic() {
        // To be implemented
    }

    public static void pauseBackgroundMusic() {
        // To be implemented
    }

    public static void resumeBackgroundMusic() {
        // To be implemented
    }

    public static void playDiceRoll() {
        // To be implemented
    }

    public static void playLine() {
        // To be implemented
    }

    public static void playWin() {
        // To be implemented
    }

    public static void playMove() {
        // To be implemented
    }

    public static void playFinalLand() {
        // To be implemented
    }

    public static void playClick() {
        // To be implemented
    }

    public static void playBonus() {
        // To be implemented
    }

    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
    }

    public static boolean isSoundEnabled() {
        return soundEnabled;
    }

    public static void setVolume(float volume) {
        volumeLevel = Math.max(0.0f, Math.min(1.0f, volume));
    }

    public static float getVolume() {
        return volumeLevel;
    }

    public static void cleanup() {
        System.out.println("Sound cleanup");
    }
}