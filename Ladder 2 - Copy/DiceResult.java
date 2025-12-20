public enum DiceResult {
    GREEN,
    RED;

    public static DiceResult generate() {
        double random = Math.random();
        if (random <= 0.7) {
            return GREEN;
        } else {
            return RED;
        }
    }
}