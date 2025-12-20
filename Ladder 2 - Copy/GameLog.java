import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GameLog extends JPanel {
    private JTextPane logPane;
    private JScrollPane scrollPane;
    private List<String> logEntries;
    private javax.swing.text.StyledDocument doc;

    public GameLog() {
        logEntries = new ArrayList<>();
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(300, 600));
        setOpaque(false);

        setupUI();
        addLog("=== Game Started ===");
    }

    private void setupUI() {
        // Title panel
        JPanel titlePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(100, 150, 255),
                        getWidth(), 0, new Color(150, 100, 255));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                g2d.dispose();
            }
        };
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setPreferredSize(new Dimension(300, 50));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Game Log");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        add(titlePanel, BorderLayout.NORTH);

        // Log area with styling
        logPane = new JTextPane();
        logPane.setEditable(false);
        logPane.setFont(new Font("Consolas", Font.PLAIN, 12));
        logPane.setBackground(new Color(250, 250, 255));
        logPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        doc = logPane.getStyledDocument();

        scrollPane = new JScrollPane(logPane);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 255), 3),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        add(scrollPane, BorderLayout.CENTER);
    }

    public void addLog(String message) {
        String timestamp = String.format("[%02d:%02d:%02d] ",
                Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
                Calendar.getInstance().get(Calendar.MINUTE),
                Calendar.getInstance().get(Calendar.SECOND));

        String logEntry = timestamp + message + "\n";
        logEntries.add(logEntry);

        try {
            doc.insertString(doc.getLength(), logEntry, null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        logPane.setCaretPosition(doc.getLength());
    }

    public void logPlayerTurn(Player player) {
        addLog("▶ " + player.getName() + "'s turn");
    }

    public void logDiceRoll(Player player, int diceValue, DiceResult result) {
        String resultStr = result == DiceResult.GREEN ? "🟢 FORWARD" : "🔴 BACKWARD";
        addLog("🎲 " + player.getName() + " rolled " + diceValue + " " + resultStr);
    }

    public void logMove(Player player, int from, int to) {
        addLog("👣 " + player.getName() + " moved: " + from + " → " + to);
    }

    public void logPoints(Player player, int points) {
        addLog("💎 " + player.getName() + " earned +" + points + " points!");
    }

    public void logDoubleTurn(Player player) {
        addLog("⭐ " + player.getName() + " gets DOUBLE TURN!");
    }

    public void logLink(Player player, int from, int to) {
        addLog(player.getName() + " used shortcut: " + from + " ⚡ " + to);
    }

    public void logDijkstra(Player player, List<Integer> path) {
        addLog("💠 " + player.getName() + " used Dijkstra: " + path.toString());
    }

    public void logWinner(Player player) {
        addLog("═══════════════════");
        addLog("WINNER: " + player.getName() + " 🏆");
        addLog("Points: " + player.getPoints());
        addLog("═══════════════════");
    }

    public void logFinalScores(List<Player> players) {
        addLog("");
        addLog("Final Standings:");
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            String medal = i == 0 ? "🥇" : i == 1 ? "🥈" : i == 2 ? "🥉" : "  ";
            addLog(medal + " " + (i + 1) + ". " + p.getName() + ": " + p.getPoints() + " pts");
        }
    }

    public void clearLog() {
        logEntries.clear();
        logPane.setText("");
        addLog("=== Game Started ===");
    }

    public List<String> getLogEntries() {
        return new ArrayList<>(logEntries);
    }
}
