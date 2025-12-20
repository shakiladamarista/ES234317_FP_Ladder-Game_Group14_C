import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

public class GamePanel extends JPanel {
    private GameFrame gameFrame;
    private Board board;
    private GameQueue gameQueue;
    private List<Player> players;
    private GameLog gameLog;
    private Dice dice;
    private DijkstraPathFinder pathFinder;

    private JPanel controlPanel;
    private JPanel statusPanel;
    private JPanel boardPanel;
    private JButton rollButton;
    private JButton pauseButton;
    private JButton quitButton;
    private JButton replayButton;
    private JButton settingsButton;

    private boolean isPaused;
    private boolean isGameOver;
    private javax.swing.Timer moveAnimationTimer;
    private int animationStep;
    private List<Integer> currentPath;

    // FIX: Track finished players for proper win condition
    private Set<Integer> finishedPlayers;

    public GamePanel(GameFrame gameFrame, List<Player> players) {
        this.gameFrame = gameFrame;
        this.players = players;
        this.board = new Board();
        this.gameQueue = new GameQueue(players);
        this.gameLog = new GameLog();
        this.dice = new Dice();
        this.pathFinder = new DijkstraPathFinder(board);
        this.isPaused = false;
        this.isGameOver = false;
        this.currentPath = new ArrayList<>();
        this.finishedPlayers = new HashSet<>();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 240, 255));

        setupUI();
        initializeGame();
    }

    private void setupUI() {
        // Board panel
        boardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint bgGradient = new GradientPaint(
                        0, 0, new Color(255, 250, 245),
                        getWidth(), getHeight(), new Color(245, 245, 255));
                g2d.setPaint(bgGradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                board.draw(g2d);
                drawPlayers(g2d);

                g2d.dispose();
            }
        };
        boardPanel.setPreferredSize(new Dimension(850, 750));
        boardPanel.setOpaque(false);

        JScrollPane boardScrollPane = new JScrollPane(boardPanel);
        boardScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        boardScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        boardScrollPane.setBorder(null);
        boardScrollPane.getViewport().setBackground(new Color(245, 240, 255));
        add(boardScrollPane, BorderLayout.CENTER);

        // Right panel
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setPreferredSize(new Dimension(380, 750));
        rightPanel.setBackground(new Color(245, 240, 255));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusPanel = createStatusPanel();
        rightPanel.add(statusPanel, BorderLayout.NORTH);

        rightPanel.add(gameLog, BorderLayout.CENTER);

        controlPanel = createControlPanel();
        rightPanel.add(controlPanel, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.EAST);
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

                g2d.setColor(new Color(180, 160, 220));
                g2d.setStroke(new BasicStroke(2));
                g2d.draw(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

                Player currentPlayer = gameQueue.getCurrentPlayer();
                if (currentPlayer != null && !finishedPlayers.contains(currentPlayer.hashCode())) {
                    int y = 35;

                    g2d.setColor(new Color(120, 100, 160));
                    g2d.setFont(new Font("Arial", Font.BOLD, 16));
                    g2d.drawString("Current Turn:", 20, y);

                    y += 35;

                    Color pColor = currentPlayer.getColor();
                    for (int i = 3; i >= 0; i--) {
                        int glowSize = 25 + (i * 5);
                        g2d.setColor(new Color(pColor.getRed(), pColor.getGreen(), pColor.getBlue(), 30 - i * 7));
                        g2d.fillOval(20 - i * 2, y - 18 - i * 2, glowSize, glowSize);
                    }

                    g2d.setColor(currentPlayer.getColor());
                    g2d.fillOval(20, y - 18, 25, 25);
                    g2d.setColor(Color.WHITE);
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawOval(20, y - 18, 25, 25);

                    g2d.setColor(new Color(50, 50, 50));
                    g2d.setFont(new Font("Arial", Font.BOLD, 20));
                    String displayName = currentPlayer.getName();
                    if (displayName.length() > 15) {
                        displayName = displayName.substring(0, 15) + "...";
                    }
                    g2d.drawString(displayName, 55, y);

                    y += 35;

                    g2d.setFont(new Font("Arial", Font.PLAIN, 15));
                    g2d.setColor(new Color(80, 60, 120));
                    g2d.drawString("Position: " + currentPlayer.getPosition(), 20, y);
                    y += 25;
                    g2d.drawString("Points: " + currentPlayer.getPoints(), 20, y);

                    y += 45;

                    g2d.setFont(new Font("Arial", Font.BOLD, 15));
                    g2d.setColor(new Color(120, 100, 160));
                    g2d.drawString("Leaderboard:", 20, y);
                    y += 30;

                    // FIX: Sort by points HIGHEST first
                    List<Player> sortedPlayers = new ArrayList<>(players);
                    sortedPlayers.sort((p1, p2) -> Integer.compare(p2.getPoints(), p1.getPoints()));

                    g2d.setFont(new Font("Arial", Font.PLAIN, 13));
                    for (int i = 0; i < sortedPlayers.size(); i++) {
                        Player p = sortedPlayers.get(i);

                        String medal = (i == 0) ? "🥇"
                                : (i == 1) ? "🥈" : (i == 2) ? "🥉" : String.valueOf(i + 1) + ".";
                        g2d.setColor(new Color(100, 100, 100));
                        g2d.drawString(medal, 20, y);

                        g2d.setColor(p.getColor());
                        g2d.fillOval(45, y - 12, 18, 18);
                        g2d.setColor(Color.WHITE);
                        g2d.setStroke(new BasicStroke(2));
                        g2d.drawOval(45, y - 12, 18, 18);

                        g2d.setColor(new Color(50, 50, 50));
                        String playerInfo = p.getName() + ": " + p.getPoints() + " pts";
                        if (finishedPlayers.contains(p.hashCode())) {
                            playerInfo += " ✓";
                        }
                        if (playerInfo.length() > 25) {
                            playerInfo = playerInfo.substring(0, 25) + "...";
                        }
                        g2d.drawString(playerInfo, 70, y);

                        y += 24;
                    }
                }

                g2d.dispose();
            }
        };

        panel.setPreferredSize(new Dimension(360, 280));
        panel.setOpaque(false);

        return panel;
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(360, 320));
        panel.setOpaque(false);

        JPanel diceContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(Color.WHITE);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));

                g2d.setColor(new Color(150, 150, 150));
                g2d.setStroke(new BasicStroke(2));
                g2d.draw(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));

                g2d.dispose();
            }
        };
        diceContainer.setOpaque(false);
        diceContainer.setPreferredSize(new Dimension(360, 100));
        diceContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        diceContainer.add(dice, BorderLayout.CENTER);
        panel.add(diceContainer, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel(new GridLayout(5, 1, 0, 8));
        buttonsPanel.setOpaque(false);

        rollButton = createStyledButton("ROLL DICE", new Color(100, 200, 150), new Color(80, 180, 130));
        rollButton.addActionListener(e -> rollDice());
        buttonsPanel.add(rollButton);

        pauseButton = createStyledButton("PAUSE", new Color(255, 180, 100), new Color(235, 160, 80));
        pauseButton.addActionListener(e -> togglePause());
        buttonsPanel.add(pauseButton);

        replayButton = createStyledButton("REPLAY", new Color(180, 120, 200), new Color(160, 100, 180));
        replayButton.addActionListener(e -> replay());
        buttonsPanel.add(replayButton);

        settingsButton = createStyledButton("SETTINGS", new Color(120, 160, 220), new Color(100, 140, 200));
        settingsButton.addActionListener(e -> showSettings());
        buttonsPanel.add(settingsButton);

        quitButton = createStyledButton("QUIT", new Color(255, 120, 120), new Color(235, 100, 100));
        quitButton.addActionListener(e -> quit());
        buttonsPanel.add(quitButton);

        panel.add(buttonsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JButton createStyledButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            private float hoverScale = 1.0f;
            private javax.swing.Timer hoverTimer;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (isEnabled())
                            animateScale(1.05f);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        animateScale(1.0f);
                    }
                });
            }

            private void animateScale(float target) {
                if (hoverTimer != null)
                    hoverTimer.stop();
                hoverTimer = new javax.swing.Timer(10, evt -> {
                    if (Math.abs(hoverScale - target) < 0.01f) {
                        hoverScale = target;
                        hoverTimer.stop();
                    } else {
                        hoverScale += (target - hoverScale) * 0.2f;
                    }
                    repaint();
                });
                hoverTimer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int scaledW = (int) (w * hoverScale);
                int scaledH = (int) (h * hoverScale);
                int offsetX = (w - scaledW) / 2;
                int offsetY = (h - scaledH) / 2;

                Color bgColor1 = color1;
                Color bgColor2 = color2;

                if (!isEnabled()) {
                    bgColor1 = new Color(180, 180, 180);
                    bgColor2 = new Color(160, 160, 160);
                } else if (getModel().isPressed()) {
                    bgColor1 = color1.darker();
                    bgColor2 = color2.darker();
                }

                g2d.setColor(new Color(0, 0, 0, 60));
                g2d.fill(new RoundRectangle2D.Float(offsetX + 3, offsetY + 3, scaledW, scaledH, 25, 25));

                GradientPaint gp = new GradientPaint(0, 0, bgColor1, w, h, bgColor2);
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH, 25, 25));

                GradientPaint overlay = new GradientPaint(
                        0, offsetY, new Color(255, 255, 255, 120),
                        0, offsetY + scaledH / 2, new Color(255, 255, 255, 0));
                g2d.setPaint(overlay);
                g2d.fill(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH / 2, 25, 25));

                g2d.setColor(new Color(255, 255, 255, 200));
                g2d.setStroke(new BasicStroke(2.5f));
                g2d.draw(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH, 25, 25));

                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (w - fm.stringWidth(text)) / 2;
                int y = ((h - fm.getHeight()) / 2) + fm.getAscent();

                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(text, x + 1, y + 1);

                g2d.setColor(Color.WHITE);
                g2d.drawString(text, x, y);

                g2d.dispose();
            }
        };

        button.setPreferredSize(new Dimension(340, 42));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showSettings() {
        SoundManager.playClick();

        JDialog settingsDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Settings", true);
        settingsDialog.setSize(450, 320);
        settingsDialog.setLocationRelativeTo(this);
        settingsDialog.setResizable(false);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(240, 230, 255),
                        0, getHeight(), new Color(230, 240, 255));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new BorderLayout(0, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 20, 30));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JPanel soundTogglePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        soundTogglePanel.setOpaque(false);
        soundTogglePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox soundCheckBox = new JCheckBox("Enable Sound", SoundManager.isSoundEnabled());
        soundCheckBox.setFont(new Font("Arial", Font.BOLD, 18));
        soundCheckBox.setForeground(new Color(80, 60, 120));
        soundCheckBox.setOpaque(false);
        soundCheckBox.setFocusPainted(false);
        soundCheckBox.addActionListener(e -> {
            boolean enabled = soundCheckBox.isSelected();
            SoundManager.setSoundEnabled(enabled);
            gameLog.addLog(enabled ? "Sound enabled" : "Sound disabled");
        });
        soundTogglePanel.add(soundCheckBox);

        contentPanel.add(soundTogglePanel);
        contentPanel.add(Box.createVerticalStrut(25));

        JPanel volumePanel = new JPanel();
        volumePanel.setLayout(new BoxLayout(volumePanel, BoxLayout.Y_AXIS));
        volumePanel.setOpaque(false);
        volumePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel volumeLabel = new JLabel("Volume Level: " + (int) (SoundManager.getVolume() * 100) + "%");
        volumeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        volumeLabel.setForeground(new Color(80, 60, 120));
        volumeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        volumePanel.add(volumeLabel);
        volumePanel.add(Box.createVerticalStrut(10));

        JSlider volumeSlider = new JSlider(0, 100, (int) (SoundManager.getVolume() * 100));
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setMinorTickSpacing(5);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.setOpaque(false);
        volumeSlider.setAlignmentX(Component.LEFT_ALIGNMENT);
        volumeSlider.setPreferredSize(new Dimension(380, 60));
        volumeSlider.addChangeListener(e -> {
            int volume = volumeSlider.getValue();
            volumeLabel.setText("Volume Level: " + volume + "%");
            SoundManager.setVolume(volume / 100.0f);
        });
        volumePanel.add(volumeSlider);

        contentPanel.add(volumePanel);
        panel.add(contentPanel, BorderLayout.CENTER);

        JButton closeButton = createStyledButton("Close", new Color(120, 200, 180), new Color(100, 180, 160));
        closeButton.setPreferredSize(new Dimension(160, 45));
        closeButton.addActionListener(e -> settingsDialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        settingsDialog.add(panel);
        settingsDialog.setVisible(true);
    }

    private void initializeGame() {
        Player firstPlayer = gameQueue.getCurrentPlayer();
        gameLog.logPlayerTurn(firstPlayer);

        // FIX: Jika player pertama adalah AI, langsung auto-roll
        if (firstPlayer instanceof AIPlayer) {
            javax.swing.Timer aiTimer = new javax.swing.Timer(1500, e -> rollDice());
            aiTimer.setRepeats(false);
            aiTimer.start();
        }
    }

    private void rollDice() {
        if (isPaused || isGameOver || dice.isRolling())
            return;

        Player currentPlayer = gameQueue.getCurrentPlayer();

        // FIX: Skip if current player already finished
        if (finishedPlayers.contains(currentPlayer.hashCode())) {
            Player nextPlayer = gameQueue.nextTurn();
            gameLog.logPlayerTurn(nextPlayer);
            statusPanel.repaint();

            // FIX: Auto-roll for AI
            if (nextPlayer instanceof AIPlayer && !finishedPlayers.contains(nextPlayer.hashCode())) {
                javax.swing.Timer aiTimer = new javax.swing.Timer(1000, e -> rollDice());
                aiTimer.setRepeats(false);
                aiTimer.start();
            }
            return;
        }

        SoundManager.playClick();
        rollButton.setEnabled(false);

        dice.roll((value, result) -> {
            gameLog.logDiceRoll(currentPlayer, value, result);

            int oldPosition = currentPlayer.getPosition();
            boolean isForward = (result == DiceResult.GREEN);

            // FIX: Check WAJIB Dijkstra di node prima
            Node currentNode = board.getNode(oldPosition);
            boolean usedDijkstra = false;
            int newPosition;

            if (currentNode != null && currentNode.isPrimeNode()) {
                // AI tidak pakai Dijkstra
                boolean shouldUseDijkstra = !(currentPlayer instanceof AIPlayer);

                if (shouldUseDijkstra) {
                    List<Integer> dijkstraPath = pathFinder.findPath(oldPosition, value, isForward);

                    if (!dijkstraPath.isEmpty() && dijkstraPath.size() > 1) {
                        gameLog.logDijkstra(currentPlayer, dijkstraPath);
                        newPosition = dijkstraPath.get(dijkstraPath.size() - 1);
                        currentPath = dijkstraPath;
                        usedDijkstra = true;
                    } else {
                        // Dijkstra tidak menemukan path valid, gunakan normal
                        newPosition = calculateNewPosition(oldPosition, value, result);
                        currentPath = createPath(oldPosition, newPosition);
                    }
                } else {
                    // AI pakai normal movement
                    newPosition = calculateNewPosition(oldPosition, value, result);
                    currentPath = createPath(oldPosition, newPosition);
                }
            } else {
                // Bukan node prima, pakai normal movement
                newPosition = calculateNewPosition(oldPosition, value, result);
                currentPath = createPath(oldPosition, newPosition);
            }

            // Check for link di posisi akhir (HANYA jika tidak pakai Dijkstra)
            Link link = null;
            if (!usedDijkstra) {
                link = board.getLinkFromNode(newPosition);
                if (link != null) {
                    int linkDestination = link.getToNode().getNumber();
                    gameLog.logLink(currentPlayer, newPosition, linkDestination);
                    currentPath.add(linkDestination);
                    newPosition = linkDestination;
                }
            }

            animateMovement(currentPlayer, currentPath, link != null);
        });
    }

    private int calculateNewPosition(int current, int diceValue, DiceResult result) {
        int newPos;
        if (result == DiceResult.GREEN) {
            newPos = current + diceValue;
        } else {
            newPos = current - diceValue;
        }

        if (newPos < 1)
            newPos = 1;
        if (newPos > board.getTotalNodes())
            newPos = board.getTotalNodes();

        return newPos;
    }

    private List<Integer> createPath(int from, int to) {
        List<Integer> path = new ArrayList<>();
        if (from < to) {
            for (int i = from; i <= to; i++) {
                path.add(i);
            }
        } else {
            for (int i = from; i >= to; i--) {
                path.add(i);
            }
        }
        return path;
    }

    private void animateMovement(Player player, List<Integer> path, boolean hasLink) {
        animationStep = 0;

        moveAnimationTimer = new javax.swing.Timer(300, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (animationStep < path.size()) {
                    int position = path.get(animationStep);
                    player.setPosition(position);

                    Node node = board.getNode(position);
                    if (node != null) {
                        int points = node.getBonusPoints();
                        player.addPoints(points);
                        gameLog.logPoints(player, points);
                    }

                    if (animationStep == path.size() - 1) {
                        SoundManager.playFinalLand();
                    } else {
                        SoundManager.playMove();
                    }

                    animationStep++;
                    boardPanel.repaint();
                    statusPanel.repaint();
                } else {
                    moveAnimationTimer.stop();

                    if (hasLink) {
                        SoundManager.playLine();
                    }

                    finishTurn(player);
                }
            }
        });

        moveAnimationTimer.start();
    }

    private void finishTurn(Player player) {
        int finalPosition = player.getPosition();
        gameLog.logMove(player, currentPath.get(0), finalPosition);

        // FIX: Mark player as finished
        if (finalPosition >= board.getTotalNodes()) {
            finishedPlayers.add(player.hashCode());
            gameLog.addLog(player.getName() + " reached the end!");

            // FIX: Check if ALL players finished
            if (finishedPlayers.size() >= players.size()) {
                endGame();
                return;
            }
        }

        // Check double turn
        if (player.isAtMultipleOf5() && finalPosition < board.getTotalNodes()) {
            gameLog.logDoubleTurn(player);
            gameQueue.giveDoubleTurn(player);
            SoundManager.playBonus();
        }

        Player nextPlayer = gameQueue.nextTurn();
        gameLog.logPlayerTurn(nextPlayer);

        rollButton.setEnabled(true);
        statusPanel.repaint();

        // FIX: Auto-roll for AI
        if (nextPlayer instanceof AIPlayer && !finishedPlayers.contains(nextPlayer.hashCode())) {
            javax.swing.Timer aiTimer = new javax.swing.Timer(1500, e -> rollDice());
            aiTimer.setRepeats(false);
            aiTimer.start();
        }
    }

    private void drawPlayers(Graphics2D g2d) {
        Map<Integer, List<Player>> positionMap = new HashMap<>();

        for (Player player : players) {
            int pos = player.getPosition();
            positionMap.computeIfAbsent(pos, k -> new ArrayList<>()).add(player);
        }

        for (Map.Entry<Integer, List<Player>> entry : positionMap.entrySet()) {
            int position = entry.getKey();
            List<Player> playersAtPos = entry.getValue();
            Node node = board.getNode(position);

            if (node != null) {
                Point nodePos = node.getPosition();
                int playerSize = 16;

                if (playersAtPos.size() == 1) {
                    drawPlayer(g2d, playersAtPos.get(0), nodePos.x, nodePos.y, playerSize);
                } else {
                    double angleStep = 2 * Math.PI / playersAtPos.size();
                    int radius = 20;

                    for (int i = 0; i < playersAtPos.size(); i++) {
                        double angle = i * angleStep;
                        int x = nodePos.x + (int) (radius * Math.cos(angle));
                        int y = nodePos.y + (int) (radius * Math.sin(angle));
                        drawPlayer(g2d, playersAtPos.get(i), x, y, playerSize);
                    }
                }
            }
        }
    }

    private void drawPlayer(Graphics2D g2d, Player player, int x, int y, int size) {
        if (player == gameQueue.getCurrentPlayer() && !finishedPlayers.contains(player.hashCode())) {
            for (int i = 3; i >= 0; i--) {
                int glowSize = size + (i * 6);
                g2d.setColor(new Color(255, 215, 0, 40 - i * 10));
                g2d.fillOval(x - glowSize / 2, y - glowSize / 2, glowSize, glowSize);
            }
        }

        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.fillOval(x - size / 2 + 2, y - size / 2 + 2, size, size);

        Color playerColor = player.getColor();
        if (finishedPlayers.contains(player.hashCode())) {
            playerColor = new Color(180, 180, 180); // Gray for finished
        }

        g2d.setColor(playerColor);
        g2d.fillOval(x - size / 2, y - size / 2, size, size);

        g2d.setColor(new Color(255, 255, 255, 180));
        g2d.fillOval(x - size / 2 + 3, y - size / 2 + 3, size / 3, size / 3);

        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawOval(x - size / 2, y - size / 2, size, size);

        if (player == gameQueue.getCurrentPlayer() && !finishedPlayers.contains(player.hashCode())) {
            g2d.setColor(new Color(255, 215, 0));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval(x - size / 2 - 4, y - size / 2 - 4, size + 8, size + 8);
        }
    }

    private void togglePause() {
        SoundManager.playClick();
        isPaused = !isPaused;

        if (isPaused) {
            pauseButton.setText("▶ RESUME");
            rollButton.setEnabled(false);
            gameLog.addLog("=== Game Paused ===");
            SoundManager.pauseBackgroundMusic();
        } else {
            pauseButton.setText("⏸ PAUSE");
            rollButton.setEnabled(true);
            gameLog.addLog("=== Game Resumed ===");
            SoundManager.resumeBackgroundMusic();
        }
    }

    private void replay() {
        SoundManager.playClick();

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to restart the game?",
                "Replay Game",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            gameFrame.startGame(createNewPlayers());
        }
    }

    private List<Player> createNewPlayers() {
        List<Player> newPlayers = new ArrayList<>();
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i) instanceof AIPlayer) {
                newPlayers.add(new AIPlayer(i));
            } else {
                newPlayers.add(new Player(players.get(i).getName(), i));
            }
        }
        return newPlayers;
    }

    private void quit() {
        SoundManager.playClick();
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to quit the game?",
                "Quit Game",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            gameFrame.returnToWelcome();
        }
    }

    // FIX: End game when ALL players reach node 64
    private void endGame() {
        isGameOver = true;
        rollButton.setEnabled(false);
        pauseButton.setEnabled(false);

        // Sort by points HIGHEST = WINNER
        List<Player> sortedPlayers = new ArrayList<>(players);
        sortedPlayers.sort((p1, p2) -> Integer.compare(p2.getPoints(), p1.getPoints()));

        Player winner = sortedPlayers.get(0);
        gameLog.logWinner(winner);
        gameLog.logFinalScores(sortedPlayers);

        SoundManager.playWin();

        SwingUtilities.invokeLater(() -> {
            String message = "<html><body style='width: 300px; text-align: center;'>" +
                    "<h2 style='color: #FFD700;'>🏆 GAME OVER 🏆</h2>" +
                    "<h3>Winner: " + winner.getName() + "</h3>" +
                    "<p>Points: " + winner.getPoints() + "</p>" +
                    "<br><h4>Final Standings:</h4>";

            for (int i = 0; i < sortedPlayers.size(); i++) {
                Player p = sortedPlayers.get(i);
                String medal = (i == 0) ? "🥇" : (i == 1) ? "🥈" : (i == 2) ? "🥉" : (i + 1) + ".";
                message += "<p>" + medal + " " + p.getName() + " - " + p.getPoints() + " points</p>";
            }

            message += "</body></html>";

            JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
        });
    }
}