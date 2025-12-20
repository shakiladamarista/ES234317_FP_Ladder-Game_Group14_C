import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class PlayerSetupPanel extends JPanel {
    private GameFrame gameFrame;
    private JComboBox<Integer> playerCountCombo;
    private List<JTextField> playerNameFields;
    private JPanel playerInputPanel;
    private javax.swing.Timer animationTimer;
    private float animationOffset = 0;
    private List<FloatingIcon> floatingIcons;
    private Random random;

    public PlayerSetupPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        this.playerNameFields = new ArrayList<>();
        this.floatingIcons = new ArrayList<>();
        this.random = new Random();

        setLayout(null);
        setPreferredSize(new Dimension(1200, 800));

        String[] icons = { "👥", "🎮", "🎲", "⭐", "🏆", "💎" };
        for (int i = 0; i < 8; i++) {
            floatingIcons.add(new FloatingIcon(icons[random.nextInt(icons.length)]));
        }

        animationTimer = new javax.swing.Timer(30, e -> {
            animationOffset += 0.05f;
            for (FloatingIcon icon : floatingIcons) {
                icon.update();
            }
            repaint();
        });
        animationTimer.start();

        setupComponents();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        float offset = (float) Math.sin(animationOffset * Math.PI) * 30;
        GradientPaint bgGradient = new GradientPaint(
                0, 0, new Color(220, 230, 255),
                getWidth(), getHeight() + offset, new Color(255, 220, 240));
        g2d.setPaint(bgGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        for (FloatingIcon icon : floatingIcons) {
            icon.draw(g2d);
        }

        drawDecorativeElements(g2d);

        g2d.dispose();
    }

    private void drawDecorativeElements(Graphics2D g2d) {
        float pulse = (float) Math.sin(animationOffset * 2) * 0.1f + 0.9f;

        drawGlowCircle(g2d, 100, 100, 100, new Color(180, 150, 255), pulse);
        drawGlowCircle(g2d, 1050, 120, 90, new Color(255, 180, 200), pulse * 0.95f);
        drawGlowCircle(g2d, 120, 680, 80, new Color(150, 200, 255), pulse * 1.05f);
        drawGlowCircle(g2d, 1000, 650, 95, new Color(255, 200, 150), pulse * 0.9f);
    }

    private void drawGlowCircle(Graphics2D g2d, int x, int y, int size, Color color, float scale) {
        int scaledSize = (int) (size * scale);

        for (int i = 3; i >= 0; i--) {
            int glowSize = scaledSize + (i * 12);
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 15 - i * 3));
            g2d.fillOval(x - glowSize / 2, y - glowSize / 2, glowSize, glowSize);
        }

        RadialGradientPaint rgp = new RadialGradientPaint(
                new Point(x, y), scaledSize / 2,
                new float[] { 0.0f, 0.7f, 1.0f },
                new Color[] {
                        new Color(color.getRed(), color.getGreen(), color.getBlue(), 160),
                        new Color(color.getRed(), color.getGreen(), color.getBlue(), 100),
                        new Color(color.getRed(), color.getGreen(), color.getBlue(), 40)
                });
        g2d.setPaint(rgp);
        g2d.fillOval(x - scaledSize / 2, y - scaledSize / 2, scaledSize, scaledSize);
    }

    private void setupComponents() {
        JLabel titleLabel = new JLabel("Player Setup") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                String text = getText();
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = fm.getAscent();

                for (int i = 4; i > 0; i--) {
                    g2d.setColor(new Color(150, 100, 255, 30 - i * 5));
                    g2d.drawString(text, x - i, y - i);
                    g2d.drawString(text, x + i, y + i);
                }

                g2d.setColor(new Color(100, 80, 120, 120));
                g2d.drawString(text, x + 3, y + 3);

                GradientPaint gp = new GradientPaint(
                        x, y, new Color(120, 80, 180),
                        x + fm.stringWidth(text), y, new Color(180, 80, 140));
                g2d.setPaint(gp);
                g2d.drawString(text, x, y);

                g2d.dispose();
            }
        };
        titleLabel.setFont(new Font("Arial", Font.BOLD, 48));
        titleLabel.setBounds(0, 50, 1200, 60);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel);

        JPanel countPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));

                g2d.setColor(new Color(200, 180, 255, 200));
                g2d.setStroke(new BasicStroke(3));
                g2d.draw(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));

                g2d.dispose();
            }
        };
        countPanel.setOpaque(false);
        countPanel.setLayout(null);
        countPanel.setBounds(350, 140, 500, 80);
        add(countPanel);

        JLabel countLabel = new JLabel("Number of Players:");
        countLabel.setFont(new Font("Arial", Font.BOLD, 20));
        countLabel.setForeground(new Color(80, 60, 120));
        countLabel.setBounds(30, 25, 250, 30);
        countPanel.add(countLabel);

        Integer[] playerOptions = { 1, 2, 3, 4 };
        playerCountCombo = new JComboBox<Integer>(playerOptions) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(150, 180, 255),
                        getWidth(), getHeight(), new Color(180, 150, 255));
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));

                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2));
                g2d.draw(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));

                g2d.dispose();
                super.paintComponent(g);
            }
        };
        playerCountCombo.setSelectedIndex(1);
        playerCountCombo.setFont(new Font("Arial", Font.BOLD, 18));
        playerCountCombo.setForeground(Color.WHITE);
        playerCountCombo.setOpaque(false);
        playerCountCombo.setBounds(300, 20, 150, 40);
        playerCountCombo.addActionListener(e -> updatePlayerInputs());
        countPanel.add(playerCountCombo);

        playerInputPanel = new JPanel();
        playerInputPanel.setLayout(null);
        playerInputPanel.setOpaque(false);
        playerInputPanel.setBounds(250, 250, 700, 350);
        add(playerInputPanel);

        JButton startButton = createStyledButton("START GAME",
                new Color(120, 200, 180), new Color(100, 180, 220));
        startButton.setBounds(350, 610, 500, 65);
        startButton.addActionListener(e -> startGame());
        add(startButton);

        JButton backButton = createStyledButton("BACK",
                new Color(255, 150, 150), new Color(255, 120, 180));
        backButton.setBounds(350, 690, 500, 60);
        backButton.addActionListener(e -> {
            SoundManager.playClick();
            gameFrame.showWelcomeScreen();
        });
        add(backButton);

        updatePlayerInputs();
    }

    // FIX: HAPUS AI checkbox - 2-4 players semua human
    private void updatePlayerInputs() {
        playerInputPanel.removeAll();
        playerNameFields.clear();

        int playerCount = (Integer) playerCountCombo.getSelectedItem();
        int startY = 20;
        int spacing = 85;

        for (int i = 0; i < playerCount; i++) {
            final int index = i;

            JPanel playerCard = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    g2d.setColor(new Color(0, 0, 0, 30));
                    g2d.fill(new RoundRectangle2D.Float(5, 5, getWidth(), getHeight(), 20, 20));

                    g2d.setColor(new Color(255, 255, 255, 200));
                    g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

                    Color playerColor = Player.PLAYER_COLORS[index % Player.PLAYER_COLORS.length];
                    g2d.setColor(playerColor);
                    g2d.setStroke(new BasicStroke(4));
                    g2d.draw(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

                    g2d.dispose();
                }
            };
            playerCard.setOpaque(false);
            playerCard.setLayout(null);
            playerCard.setBounds(0, startY + (i * spacing), 700, 75);
            playerInputPanel.add(playerCard);

            JLabel playerLabel = new JLabel("Player " + (i + 1));
            playerLabel.setFont(new Font("Arial", Font.BOLD, 18));
            playerLabel.setForeground(new Color(80, 60, 120));
            playerLabel.setBounds(20, 22, 100, 30);
            playerCard.add(playerLabel);

            Color playerColor = Player.PLAYER_COLORS[i % Player.PLAYER_COLORS.length];
            JPanel colorPanel = new JPanel() {
                private float pulse = 0;
                private javax.swing.Timer pulseTimer;

                {
                    pulseTimer = new javax.swing.Timer(50, e -> {
                        pulse += 0.1f;
                        repaint();
                    });
                    pulseTimer.start();
                }

                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    float scale = (float) Math.sin(pulse) * 0.1f + 1.0f;
                    int size = (int) (35 * scale);
                    int x = (getWidth() - size) / 2;
                    int y = (getHeight() - size) / 2;

                    for (int j = 3; j >= 0; j--) {
                        int glowSize = size + (j * 8);
                        g2d.setColor(new Color(playerColor.getRed(), playerColor.getGreen(),
                                playerColor.getBlue(), 40 - j * 10));
                        g2d.fillOval((getWidth() - glowSize) / 2, (getHeight() - glowSize) / 2,
                                glowSize, glowSize);
                    }

                    g2d.setColor(playerColor);
                    g2d.fillOval(x, y, size, size);

                    g2d.setColor(new Color(255, 255, 255, 150));
                    g2d.fillOval(x + size / 4, y + size / 4, size / 3, size / 3);

                    g2d.setColor(Color.WHITE);
                    g2d.setStroke(new BasicStroke(3));
                    g2d.drawOval(x, y, size, size);

                    g2d.dispose();
                }
            };
            colorPanel.setOpaque(false);
            colorPanel.setBounds(120, 15, 45, 45);
            playerCard.add(colorPanel);

            JTextField nameField = new JTextField("Player " + (i + 1)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    if (isFocusOwner()) {
                        GradientPaint gp = new GradientPaint(
                                0, 0, new Color(240, 240, 255),
                                0, getHeight(), new Color(255, 240, 250));
                        g2d.setPaint(gp);
                    } else {
                        g2d.setColor(new Color(250, 250, 255));
                    }
                    g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15));

                    g2d.dispose();
                    super.paintComponent(g);
                }

                @Override
                protected void paintBorder(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    if (isFocusOwner()) {
                        g2d.setColor(playerColor);
                        g2d.setStroke(new BasicStroke(3));
                    } else {
                        g2d.setColor(new Color(200, 200, 220));
                        g2d.setStroke(new BasicStroke(2));
                    }
                    g2d.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 15, 15));

                    g2d.dispose();
                }
            };
            nameField.setFont(new Font("Arial", Font.BOLD, 16));
            nameField.setForeground(new Color(80, 60, 120));
            nameField.setOpaque(false);
            nameField.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
            nameField.setBounds(180, 22, 480, 35); // FIX: Centered dan lebih besar
            playerNameFields.add(nameField);
            playerCard.add(nameField);
        }

        playerInputPanel.revalidate();
        playerInputPanel.repaint();
    }

    // FIX: Start game - Logic sederhana
    private void startGame() {
        SoundManager.playClick();

        int playerCount = (Integer) playerCountCombo.getSelectedItem();
        List<Player> players = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();

        // Validasi nama players
        for (int i = 0; i < playerNameFields.size(); i++) {
            String name = playerNameFields.get(i).getText().trim();

            if (name.isEmpty()) {
                showErrorDialog("Player " + (i + 1) + " name cannot be empty!");
                return;
            }

            if (usedNames.contains(name)) {
                showErrorDialog("Player names must be unique!");
                return;
            }

            usedNames.add(name);
            players.add(new Player(name, i));
        }

        // FIX: Jika 1 player, auto-add AI opponent
        if (playerCount == 1) {
            AIPlayer.resetCounter();
            players.add(new AIPlayer(players.size()));
        }

        gameFrame.startGame(players);
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    private JButton createStyledButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            private float hoverScale = 1.0f;
            private javax.swing.Timer hoverTimer;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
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

                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.fill(new RoundRectangle2D.Float(offsetX + 5, offsetY + 5, scaledW, scaledH, 35, 35));

                GradientPaint gp = new GradientPaint(0, 0,
                        getModel().isPressed() ? color1.darker() : color1,
                        w, h,
                        getModel().isPressed() ? color2.darker() : color2);
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH, 35, 35));

                GradientPaint overlay = new GradientPaint(
                        0, offsetY, new Color(255, 255, 255, 100),
                        0, offsetY + scaledH / 2, new Color(255, 255, 255, 0));
                g2d.setPaint(overlay);
                g2d.fill(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH / 2, 35, 35));

                g2d.setColor(new Color(255, 255, 255, 180));
                g2d.setStroke(new BasicStroke(3));
                g2d.draw(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH, 35, 35));

                g2d.setFont(new Font("Arial", Font.BOLD, 22));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (w - fm.stringWidth(text)) / 2;
                int y = ((h - fm.getHeight()) / 2) + fm.getAscent();

                g2d.setColor(new Color(0, 0, 0, 120));
                g2d.drawString(text, x + 2, y + 2);

                g2d.setColor(Color.WHITE);
                g2d.drawString(text, x, y);

                g2d.dispose();
            }
        };

        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    public void resetPanel() {
        playerCountCombo.setSelectedIndex(1);
        updatePlayerInputs();
    }

    private class FloatingIcon {
        float x, y;
        float speedX, speedY;
        String icon;
        float size;
        float rotation;
        float rotationSpeed;

        FloatingIcon(String icon) {
            this.icon = icon;
            reset();
        }

        void reset() {
            int width = PlayerSetupPanel.this.getWidth() > 0 ? PlayerSetupPanel.this.getWidth() : 1200;
            int height = PlayerSetupPanel.this.getHeight() > 0 ? PlayerSetupPanel.this.getHeight() : 800;

            x = random.nextInt(Math.max(1, width));
            y = random.nextInt(Math.max(1, height));
            speedX = (random.nextFloat() - 0.5f) * 2;
            speedY = (random.nextFloat() - 0.5f) * 2;
            size = random.nextFloat() * 20 + 20;
            rotation = 0;
            rotationSpeed = (random.nextFloat() - 0.5f) * 0.1f;
        }

        void update() {
            x += speedX;
            y += speedY;
            rotation += rotationSpeed;

            int width = PlayerSetupPanel.this.getWidth() > 0 ? PlayerSetupPanel.this.getWidth() : 1200;
            int height = PlayerSetupPanel.this.getHeight() > 0 ? PlayerSetupPanel.this.getHeight() : 800;

            if (x < -50 || x > width + 50)
                speedX *= -1;
            if (y < -50 || y > height + 50)
                speedY *= -1;
        }

        void draw(Graphics2D g2d) {
            g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, (int) size));
            g2d.setColor(new Color(255, 255, 255, 100));

            AffineTransform old = g2d.getTransform();
            g2d.translate(x, y);
            g2d.rotate(rotation);
            g2d.drawString(icon, -size / 2, size / 2);
            g2d.setTransform(old);
        }
    }
}