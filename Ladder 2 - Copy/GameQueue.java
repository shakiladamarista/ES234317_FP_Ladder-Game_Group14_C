import java.util.*;

public class GameQueue {
    private LinkedList<Player> queue;
    private Player currentPlayer;
    private boolean doubleTurnActive;

    public GameQueue(List<Player> players) {
        this.queue = new LinkedList<>(players);
        this.doubleTurnActive = false;

        if (!queue.isEmpty()) {
            this.currentPlayer = queue.peek();
        }
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Player nextTurn() {
        if (queue.isEmpty()) {
            return null;
        }

        if (doubleTurnActive) {
            doubleTurnActive = false;
            return currentPlayer;
        }

        Player player = queue.poll();
        if (player != null) {
            queue.offer(player);
        }

        currentPlayer = queue.peek();
        return currentPlayer;
    }

    public void giveDoubleTurn(Player player) {
        if (player == currentPlayer) {
            doubleTurnActive = true;
            System.out.println("⭐ " + player.getName() + " gets DOUBLE TURN!");
        }
    }

    public boolean isDoubleTurnActive() {
        return doubleTurnActive;
    }

    public List<Player> getQueueOrder() {
        return new ArrayList<>(queue);
    }

    public int getQueueSize() {
        return queue.size();
    }
}