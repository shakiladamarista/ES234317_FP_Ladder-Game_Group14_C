import javax.swing.*;


public class SnakeLadderGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }


            GameFrame frame = new GameFrame();
            frame.setVisible(true);
        });
    }
}

