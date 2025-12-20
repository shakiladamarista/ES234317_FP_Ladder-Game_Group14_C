/**
 * AI Player untuk single player mode atau multiplayer dengan AI
 * AI menggunakan strategi sederhana (tidak pakai Dijkstra untuk fairness)
 */
public class AIPlayer extends Player {
    private static int aiCounter = 0;

    public AIPlayer(int playerIndex) {
        super("Computer " + (++aiCounter), playerIndex);
    }

    @Override
    public String getName() {
        return super.getName() + " 🤖";
    }

    /**
     * AI strategy: Tidak pakai Dijkstra shortcut
     * Ini membuat game lebih fair untuk human player
     */
    public boolean shouldUseDijkstra() {
        return false;
    }

    /**
     * Reset AI counter untuk game baru
     */
    public static void resetCounter() {
        aiCounter = 0;
    }
}
