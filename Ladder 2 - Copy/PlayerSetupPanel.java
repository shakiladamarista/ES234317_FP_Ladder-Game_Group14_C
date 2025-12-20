import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// BASE: Player setup dengan warna dasar/polosan
public class PlayerSetupPanel extends JPanel {
    private GameFrame gameFrame;
    private JComboBox<Integer> playerCountCombo;
    private List<JTextField> playerNameFields;
    private JPanel playerInputPanel;

    public PlayerSetupPanel(GameFrame gameFrame) {
        this.gameFrame = gameFrame;
        this.playerNameFields = new ArrayList<>();

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(1200, 800));
        setBackground(Color.LIGHT_GRAY);

        setupComponents();
    }

    private void setupComponents() {
        JLabel titleLabel = new JLabel("Player Setup");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 48));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(50, 0, 30, 0));
        add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Color.LIGHT_GRAY);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));

        JPanel countPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        countPanel.setBackground(Color.WHITE);
        countPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        countPanel.setMaximumSize(new Dimension(600, 60));

        JLabel countLabel = new JLabel("Number of Players:");
        countLabel.setFont(new Font("Arial", Font.BOLD, 18));
        countPanel.add(countLabel);

        Integer[] playerOptions = { 1, 2, 3, 4 };
        playerCountCombo = new JComboBox<>(playerOptions);
        playerCountCombo.setSelectedIndex(0);
        playerCountCombo.setFont(new Font("Arial", Font.PLAIN, 16));
        playerCountCombo.addActionListener(e -> updatePlayerInputs());
        countPanel.add(playerCountCombo);

        centerPanel.add(countPanel);
        centerPanel.add(Box.createVerticalStrut(30));

        playerInputPanel = new JPanel();
        playerInputPanel.setLayout(new BoxLayout(playerInputPanel, BoxLayout.Y_AXIS));
        playerInputPanel.setBackground(Color.LIGHT_GRAY);
        centerPanel.add(playerInputPanel);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        bottomPanel.setBackground(Color.LIGHT_GRAY);

        JButton startButton = createSimpleButton("START GAME");
        startButton.addActionListener(e -> startGame());
        bottomPanel.add(startButton);

        JButton backButton = createSimpleButton("BACK");
        backButton.addActionListener(e -> {
            SoundManager.playClick();
            gameFrame.showWelcomeScreen();
        });
        bottomPanel.add(backButton);

        add(bottomPanel, BorderLayout.SOUTH);

        updatePlayerInputs();
    }

    private void updatePlayerInputs() {
        playerInputPanel.removeAll();
        playerNameFields.clear();

        int playerCount = (Integer) playerCountCombo.getSelectedItem();

        for (int i = 0; i < playerCount; i++) {
            JPanel playerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
            playerPanel.setBackground(Color.WHITE);
            playerPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            playerPanel.setMaximumSize(new Dimension(700, 60));

            JLabel playerLabel = new JLabel("Player " + (i + 1) + ":");
            playerLabel.setFont(new Font("Arial", Font.BOLD, 16));
            playerLabel.setPreferredSize(new Dimension(100, 30));
            playerPanel.add(playerLabel);

            Color playerColor = Player.PLAYER_COLORS[i % Player.PLAYER_COLORS.length];
            JPanel colorPanel = new JPanel();
            colorPanel.setBackground(playerColor);
            colorPanel.setPreferredSize(new Dimension(40, 40));
            colorPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            playerPanel.add(colorPanel);

            JTextField nameField = new JTextField("Player " + (i + 1));
            nameField.setFont(new Font("Arial", Font.PLAIN, 14));
            nameField.setPreferredSize(new Dimension(400, 35));
            nameField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            playerNameFields.add(nameField);
            playerPanel.add(nameField);

            playerInputPanel.add(playerPanel);
            playerInputPanel.add(Box.createVerticalStrut(15));
        }

        playerInputPanel.revalidate();
        playerInputPanel.repaint();
    }

    private void startGame() {
        SoundManager.playClick();

        int playerCount = (Integer) playerCountCombo.getSelectedItem();
        List<Player> players = new ArrayList<>();
        Set<String> usedNames = new HashSet<>();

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

        gameFrame.startGame(players);
    }

    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    private JButton createSimpleButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(200, 50));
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

    public void resetPanel() {
        playerCountCombo.setSelectedIndex(0);
        updatePlayerInputs();
    }
}