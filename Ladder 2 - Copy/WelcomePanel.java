import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// BASE: Welcome panel dengan warna dasar/polosan
public class WelcomePanel extends JPanel {
    private GameFrame gameFrame;

    public WelcomePanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1200, 800));
        setBackground(Color.LIGHT_GRAY);

        setupComponents();
    }

    private void setupComponents() {
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Color.LIGHT_GRAY);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(100, 0, 50, 0));

        JLabel titleLabel = new JLabel("LADDER GAME");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 60));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titlePanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Prime Ladder Quest");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 24));
        subtitleLabel.setForeground(Color.DARK_GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        titlePanel.add(subtitleLabel);

        add(titlePanel, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setBackground(Color.LIGHT_GRAY);
        buttonsPanel.setLayout(new GridLayout(3, 1, 0, 20));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(0, 300, 200, 300));

        JButton playButton = createSimpleButton("PLAY GAME");
        playButton.addActionListener(e -> {
            SoundManager.playClick();
            gameFrame.showPlayerSetup();
        });
        buttonsPanel.add(playButton);

        JButton instructionsButton = createSimpleButton("HOW TO PLAY");
        instructionsButton.addActionListener(e -> {
            SoundManager.playClick();
            showInstructions();
        });
        buttonsPanel.add(instructionsButton);

        JButton exitButton = createSimpleButton("EXIT GAME");
        exitButton.addActionListener(e -> {
            SoundManager.playClick();
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to exit?",
                    "Exit Game",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        buttonsPanel.add(exitButton);

        add(buttonsPanel, BorderLayout.CENTER);
    }

    private JButton createSimpleButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(400, 60));
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Color.GRAY);
                button.setForeground(Color.WHITE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Color.WHITE);
                button.setForeground(Color.BLACK);
            }
        });

        return button;
    }

    private void showInstructions() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "How to Play", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String instructions = "<html><body style='width: 440px; font-family: Arial;'>" +
                "<h1 style='text-align: center;'>How to Play</h1>" +
                "<hr>" +
                "<h3>Objective</h3>" +
                "<p>Collect the most points by moving through the board!</p>" +
                "<h3>Game Rules</h3>" +
                "<ul>" +
                "<li><b>Roll the Dice:</b> Green = forward, Red = backward</li>" +
                "<li><b>Multiples of 5:</b> Land on 5, 10, 15... for DOUBLE TURN</li>" +
                "<li><b>Bonus Points:</b> Each node gives bonus points</li>" +
                "<li><b>Shortcuts:</b> Use links to jump ahead</li>" +
                "<li><b>Prime Numbers:</b> Special Dijkstra pathfinding activated</li>" +
                "<li><b>Winner:</b> First to reach node 64 wins!</li>" +
                "</ul>" +
                "<h3>Tips</h3>" +
                "<ul>" +
                "<li>Plan moves to land on multiples of 5</li>" +
                "<li>Use Dijkstra paths wisely from prime nodes</li>" +
                "<li>Collect all bonus points along the way</li>" +
                "</ul>" +
                "</body></html>";

        JLabel label = new JLabel(instructions);
        panel.add(label, BorderLayout.CENTER);

        JButton closeButton = createSimpleButton("Close");
        closeButton.setPreferredSize(new Dimension(150, 45));
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(closeButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}