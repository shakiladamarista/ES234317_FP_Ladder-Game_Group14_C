import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WelcomePanel extends JPanel {
    private GameFrame gameFrame;
    private Timer animationTimer;
    private float titleOffset = 0;
    private List<Particle> particles;
    private Random random;
    private float gradientOffset = 0;

    public WelcomePanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        this.particles = new ArrayList<>();
        this.random = new Random();

        setLayout(null);
        setPreferredSize(new Dimension(1200, 800));

        // Initialize particles after component is sized
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (particles.isEmpty() && getWidth() > 0 && getHeight() > 0) {
                    for (int i = 0; i < 30; i++) {
                        particles.add(new Particle());
                    }
                }
            }
        });

        // Animation timer for floating effect and particles
        animationTimer = new Timer(30, e -> {
            titleOffset += 0.05f;
            gradientOffset += 0.002f;

            // Update particles
            for (Particle p : particles) {
                p.update();
                if (p.y > getHeight() + 20 && getHeight() > 0) {
                    p.reset();
                }
            }

            repaint();
        });
        animationTimer.start();

        setupComponents();
    }

    private void setupComponents() {
        // Play button - Enhanced gradient
        JButton playButton = createStyledButton("PLAY GAME",
                new Color(120, 200, 180), new Color(100, 180, 220));
        playButton.setBounds(400, 380, 400, 70);
        playButton.addActionListener(e -> {
            createTransitionEffect(() -> gameFrame.showPlayerSetup());
        });
        add(playButton);

        // Instructions button
        JButton instructionsButton = createStyledButton("HOW TO PLAY",
                new Color(255, 150, 180), new Color(200, 120, 200));
        instructionsButton.setBounds(400, 470, 400, 70);
        instructionsButton.addActionListener(e -> {
            showInstructions();
        });
        add(instructionsButton);

        // Exit button
        JButton exitButton = createStyledButton("EXIT GAME",
                new Color(255, 160, 120), new Color(255, 120, 150));
        exitButton.setBounds(400, 560, 400, 70);
        exitButton.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to exit?",
                    "Exit Game",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        add(exitButton);
    }

    private JButton createStyledButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            private float hoverScale = 1.0f;
            private Timer hoverTimer;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (hoverTimer != null)
                            hoverTimer.stop();
                        hoverTimer = new Timer(10, evt -> {
                            hoverScale += 0.02f;
                            if (hoverScale >= 1.05f) {
                                hoverScale = 1.05f;
                                hoverTimer.stop();
                            }
                            repaint();
                        });
                        hoverTimer.start();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (hoverTimer != null)
                            hoverTimer.stop();
                        hoverTimer = new Timer(10, evt -> {
                            hoverScale -= 0.02f;
                            if (hoverScale <= 1.0f) {
                                hoverScale = 1.0f;
                                hoverTimer.stop();
                            }
                            repaint();
                        });
                        hoverTimer.start();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Calculate scaled dimensions
                int scaledW = (int) (w * hoverScale);
                int scaledH = (int) (h * hoverScale);
                int offsetX = (w - scaledW) / 2;
                int offsetY = (h - scaledH) / 2;

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 40));
                g2d.fill(new RoundRectangle2D.Float(offsetX + 5, offsetY + 5, scaledW, scaledH, 35, 35));

                // Gradient background
                GradientPaint gp;
                if (getModel().isPressed()) {
                    gp = new GradientPaint(0, 0, color1.darker(), w, h, color2.darker());
                } else {
                    gp = new GradientPaint(0, 0, color1, w, h, color2);
                }
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH, 35, 35));

                // Glossy overlay
                GradientPaint overlay = new GradientPaint(
                        0, offsetY, new Color(255, 255, 255, 80),
                        0, offsetY + scaledH / 2, new Color(255, 255, 255, 0));
                g2d.setPaint(overlay);
                g2d.fill(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH / 2, 35, 35));

                // Border
                g2d.setColor(new Color(255, 255, 255, 150));
                g2d.setStroke(new BasicStroke(3));
                g2d.draw(new RoundRectangle2D.Float(offsetX, offsetY, scaledW, scaledH, 35, 35));

                // Text with shadow
                g2d.setFont(new Font("Arial", Font.BOLD, 22));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (w - fm.stringWidth(text)) / 2;
                int y = ((h - fm.getHeight()) / 2) + fm.getAscent();

                // Shadow
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(text, x + 2, y + 2);

                // Main text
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Animated gradient background
        float offset = (float) Math.sin(gradientOffset * Math.PI) * 50;
        GradientPaint bgGradient = new GradientPaint(
                0, 0, new Color(230, 210, 255),
                getWidth(), getHeight() + offset, new Color(200, 230, 255));
        g2d.setPaint(bgGradient);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // Draw particles
        for (Particle p : particles) {
            p.draw(g2d);
        }

        // Draw decorative circles with glow
        drawDecorativeCircles(g2d);

        // Draw game icons
        drawGameIcons(g2d);

        // Draw title with floating animation
        drawTitle(g2d);

        // Draw subtitle with glow
        g2d.setFont(new Font("Arial", Font.BOLD, 22));
        String subtitle = "Prime Ladder Quest: The Strategic Climb";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(subtitle)) / 2;

        // Glow effect
        g2d.setColor(new Color(255, 255, 255, 80));
        for (int i = 1; i <= 3; i++) {
            g2d.drawString(subtitle, x, 300 + i);
        }

        // Main text
        g2d.setColor(new Color(100, 80, 120));
        g2d.drawString(subtitle, x, 300);

        g2d.dispose();
    }

    private void drawDecorativeCircles(Graphics2D g2d) {
        // Animated decorative circles with glow
        float pulse = (float) Math.sin(titleOffset * 2) * 0.1f + 0.9f;

        drawGlowCircle(g2d, 100, 80, 80, new Color(255, 150, 180), pulse);
        drawGlowCircle(g2d, 1050, 120, 70, new Color(150, 200, 255), pulse * 0.9f);
        drawGlowCircle(g2d, 120, 650, 60, new Color(255, 200, 150), pulse * 1.1f);
        drawGlowCircle(g2d, 1000, 680, 75, new Color(200, 150, 255), pulse * 0.95f);
    }

    private void drawGlowCircle(Graphics2D g2d, int x, int y, int size, Color color, float scale) {
        int scaledSize = (int) (size * scale);

        // Outer glow
        for (int i = 3; i >= 0; i--) {
            int glowSize = scaledSize + (i * 15);
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 20 - i * 5));
            g2d.fillOval(x - glowSize / 2, y - glowSize / 2, glowSize, glowSize);
        }

        // Main circle with gradient
        RadialGradientPaint rgp = new RadialGradientPaint(
                new Point(x, y), scaledSize / 2,
                new float[] { 0.0f, 0.7f, 1.0f },
                new Color[] {
                        new Color(color.getRed(), color.getGreen(), color.getBlue(), 180),
                        new Color(color.getRed(), color.getGreen(), color.getBlue(), 120),
                        new Color(color.getRed(), color.getGreen(), color.getBlue(), 60)
                });
        g2d.setPaint(rgp);
        g2d.fillOval(x - scaledSize / 2, y - scaledSize / 2, scaledSize, scaledSize);
    }

    private void drawGameIcons(Graphics2D g2d) {
        // Draw cute game-related icons
        g2d.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        // Dice
        g2d.setColor(new Color(255, 255, 255, 200));
        g2d.drawString("🎲", 50, 150);

        // Trophy
        g2d.drawString("🏆", 1100, 180);

        // Star
        g2d.drawString("⭐", 80, 700);

        // Medal
        g2d.drawString("🎯", 1050, 720);
    }

    private void drawTitle(Graphics2D g2d) {
        String title = "LADDER GAME";
        g2d.setFont(new Font("Arial", Font.BOLD, 72));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(title)) / 2;
        int y = 220 + (int) (Math.sin(titleOffset) * 15);

        // Outer glow
        for (int i = 8; i > 0; i--) {
            g2d.setColor(new Color(150, 100, 255, 15 - i));
            g2d.drawString(title, x - i / 2, y - i / 2);
            g2d.drawString(title, x + i / 2, y + i / 2);
        }

        // Shadow
        g2d.setColor(new Color(100, 80, 120, 100));
        g2d.drawString(title, x + 4, y + 4);

        // Main title with animated gradient
        float gradientPhase = (float) Math.sin(gradientOffset * Math.PI * 2) * 0.5f + 0.5f;
        GradientPaint gradient = new GradientPaint(
                x, y,
                new Color(255, (int) (150 + gradientPhase * 50), (int) (180 + gradientPhase * 75)),
                x + fm.stringWidth(title), y,
                new Color((int) (150 + gradientPhase * 50), (int) (180 + gradientPhase * 70), 255));
        g2d.setPaint(gradient);
        g2d.drawString(title, x, y);

        // Highlight
        g2d.setColor(new Color(255, 255, 255, 100));
        g2d.setFont(new Font("Arial", Font.BOLD, 72));
        g2d.drawString(title, x - 1, y - 2);
    }

    private void createTransitionEffect(Runnable action) {
        Timer fadeTimer = new Timer(20, null);
        final float[] opacity = { 1.0f };

        fadeTimer.addActionListener(e -> {
            opacity[0] -= 0.05f;
            if (opacity[0] <= 0) {
                fadeTimer.stop();
                action.run();
            }
            repaint();
        });
        fadeTimer.start();
    }

    private void showInstructions() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "How to Play", true);
        dialog.setSize(560, 650);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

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
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        String instructions = "<html><body style='width: 490px; font-family: Arial;'>" +
                "<h1 style='color: #7B68EE; text-align: center; margin: 8px 0;'>🎮 How to Play</h1>" +

                "<div style='background: rgba(255,255,255,0.8); padding: 12px; border-radius: 10px; margin: 10px 0;'>" +
                "<h3 style='color: #FF69B4; margin: 5px 0 8px 0;'>🎯 Objective</h3>" +
                "<p style='font-size: 13px; margin: 0; line-height: 1.5;'>Collect the most points by strategically moving through the board!</p>"
                +
                "</div>" +

                "<div style='background: rgba(255,255,255,0.8); padding: 12px; border-radius: 10px; margin: 10px 0;'>" +
                "<h3 style='color: #4169E1; margin: 5px 0 8px 0;'>📜 Game Rules</h3>" +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>🎲 <b>Roll the Dice:</b> Green forward, Red backward</p>"
                +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>⭐ <b>Multiples of 5:</b> Land on 5, 10, 15... for DOUBLE TURN!</p>"
                +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>💎 <b>Bonus Points:</b> Each node gives bonus points</p>"
                +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>🚀 <b>Shortcuts:</b> Use blue links to jump ahead</p>"
                +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>💠 <b>Prime Numbers:</b> Special Dijkstra pathfinding on primes</p>"
                +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>🏆 <b>Winner:</b> Highest points when reaching the end!</p>"
                +
                "</div>" +

                "<div style='background: rgba(255,255,255,0.8); padding: 12px; border-radius: 10px; margin: 10px 0;'>" +
                "<h3 style='color: #32CD32; margin: 5px 0 8px 0;'>💡 Pro Tips</h3>" +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>• Plan moves to land on multiples of 5</p>"
                +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>• Use Dijkstra paths wisely from prime nodes</p>"
                +
                "<p style='font-size: 12px; margin: 4px 0; line-height: 1.6;'>• Collect all bonus points along the way</p>"
                +
                "</div>" +
                "</body></html>";

        JLabel label = new JLabel(instructions);
        label.setBorder(BorderFactory.createEmptyBorder(0, 5, 10, 5));
        panel.add(label, BorderLayout.CENTER);

        JButton closeButton = createStyledButton("Got It!", new Color(120, 200, 180), new Color(100, 180, 220));
        closeButton.setPreferredSize(new Dimension(180, 50));
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));
        buttonPanel.add(closeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // Particle class for background animation
    private class Particle {
        float x, y;
        float speed;
        float size;
        Color color;

        Particle() {
            reset();
        }

        void reset() {
            // Use fixed dimensions or check bounds
            int width = getWidth() > 0 ? getWidth() : 1200;
            int height = getHeight() > 0 ? getHeight() : 800;

            x = random.nextInt(Math.max(1, width));
            y = -20;
            speed = random.nextFloat() * 2 + 1;
            size = random.nextFloat() * 8 + 4;

            Color[] colors = {
                    new Color(255, 182, 193, 150),
                    new Color(176, 224, 230, 150),
                    new Color(255, 218, 185, 150),
                    new Color(221, 160, 221, 150)
            };
            color = colors[random.nextInt(colors.length)];
        }

        void update() {
            y += speed;
            x += (float) Math.sin(y * 0.01) * 0.5;
        }

        void draw(Graphics2D g2d) {
            g2d.setColor(color);
            g2d.fillOval((int) x, (int) y, (int) size, (int) size);

            // Glow
            g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
            g2d.fillOval((int) x - 2, (int) y - 2, (int) size + 4, (int) size + 4);
        }
    }
}