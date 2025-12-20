import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private WelcomePanel welcomePanel;
    private PlayerSetupPanel playerSetupPanel;
    private GamePanel gamePanel;

    public GameFrame() {
        setTitle("Prime Ladder Quest");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setResizable(false);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize panels
        welcomePanel = new WelcomePanel(this);
        playerSetupPanel = new PlayerSetupPanel(this);

        mainPanel.add(welcomePanel, "WELCOME");
        mainPanel.add(playerSetupPanel, "SETUP");

        add(mainPanel);

        // Load sounds when game starts
        SoundManager.loadSounds();
        SoundManager.playBackgroundMusic();

        // Cleanup sounds when closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SoundManager.cleanup();
                System.exit(0);
            }
        });

        showWelcomeScreen();
    }

    public void showWelcomeScreen() {
        cardLayout.show(mainPanel, "WELCOME");
    }

    public void showPlayerSetup() {
        cardLayout.show(mainPanel, "SETUP");
    }

    public void startGame(java.util.List<Player> players) {
        gamePanel = new GamePanel(this, players);
        mainPanel.add(gamePanel, "GAME");
        cardLayout.show(mainPanel, "GAME");
    }

    public void returnToWelcome() {
        if (gamePanel != null) {
            mainPanel.remove(gamePanel);
            gamePanel = null;
        }
        playerSetupPanel.resetPanel();
        showWelcomeScreen();
    }
}