import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

public class Dice extends JPanel {
    private int currentValue;
    private DiceResult currentResult;
    private boolean isRolling;
    private Timer animationTimer;
    private int animationFrame;
    private int displayValue;

    public Dice() {
        currentValue = 1;
        displayValue = 1;
        currentResult = DiceResult.GREEN;
        isRolling = false;
        animationFrame = 0;

        setPreferredSize(new Dimension(200, 100));
        setOpaque(false);
    }

    public void roll(DiceRollCallback callback) {
        if (isRolling)
            return;

        isRolling = true;
        animationFrame = 0;

        currentValue = (int) (Math.random() * 6) + 1;
        currentResult = DiceResult.generate();

        SoundManager.playDiceRoll();

        animationTimer = new Timer(80, e -> {
            animationFrame++;

            if (animationFrame < 15) {
                displayValue = (int) (Math.random() * 6) + 1;
            } else {
                displayValue = currentValue;
            }

            repaint();

            if (animationFrame >= 20) {
                animationTimer.stop();
                isRolling = false;
                displayValue = currentValue;

                if (callback != null) {
                    callback.onRollComplete(currentValue, currentResult);
                }
                repaint();
            }
        });

        animationTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int diceSize = 80;
        int diceX = 20;
        int diceY = (getHeight() - diceSize) / 2;

        drawDiceSquare(g2d, diceX, diceY, diceSize);

        if (!isRolling) {
            drawResultLabel(g2d, diceX + diceSize + 15, diceY + diceSize / 2);
        } else {
            drawRollingText(g2d, diceX + diceSize + 15, diceY + diceSize / 2);
        }

        g2d.dispose();
    }

    private void drawDiceSquare(Graphics2D g2d, int x, int y, int size) {
        Color diceColor;
        if (isRolling) {
            diceColor = new Color(220, 220, 220);
        } else {
            diceColor = currentResult == DiceResult.GREEN ? new Color(144, 238, 144) : new Color(255, 160, 160);
        }

        g2d.setColor(new Color(0, 0, 0, 80));
        g2d.fill(new RoundRectangle2D.Float(x + 4, y + 4, size, size, 15, 15));

        g2d.setColor(diceColor);
        g2d.fill(new RoundRectangle2D.Float(x, y, size, size, 15, 15));

        g2d.setColor(new Color(100, 100, 100));
        g2d.setStroke(new BasicStroke(3));
        g2d.draw(new RoundRectangle2D.Float(x, y, size, size, 15, 15));

        drawDots(g2d, displayValue, x + size / 2, y + size / 2, size);
    }

    private void drawDots(Graphics2D g2d, int value, int cx, int cy, int diceSize) {
        int dotSize = 10;
        int spacing = (int) (diceSize * 0.25);

        g2d.setColor(Color.WHITE);

        switch (value) {
            case 1:
                fillDot(g2d, cx, cy, dotSize);
                break;

            case 2:
                fillDot(g2d, cx - spacing, cy - spacing, dotSize);
                fillDot(g2d, cx + spacing, cy + spacing, dotSize);
                break;

            case 3:
                fillDot(g2d, cx - spacing, cy - spacing, dotSize);
                fillDot(g2d, cx, cy, dotSize);
                fillDot(g2d, cx + spacing, cy + spacing, dotSize);
                break;

            case 4:
                fillDot(g2d, cx - spacing, cy - spacing, dotSize);
                fillDot(g2d, cx + spacing, cy - spacing, dotSize);
                fillDot(g2d, cx - spacing, cy + spacing, dotSize);
                fillDot(g2d, cx + spacing, cy + spacing, dotSize);
                break;

            case 5:
                fillDot(g2d, cx - spacing, cy - spacing, dotSize);
                fillDot(g2d, cx + spacing, cy - spacing, dotSize);
                fillDot(g2d, cx, cy, dotSize);
                fillDot(g2d, cx - spacing, cy + spacing, dotSize);
                fillDot(g2d, cx + spacing, cy + spacing, dotSize);
                break;

            case 6:
                fillDot(g2d, cx - spacing, cy - spacing, dotSize);
                fillDot(g2d, cx + spacing, cy - spacing, dotSize);
                fillDot(g2d, cx - spacing, cy, dotSize);
                fillDot(g2d, cx + spacing, cy, dotSize);
                fillDot(g2d, cx - spacing, cy + spacing, dotSize);
                fillDot(g2d, cx + spacing, cy + spacing, dotSize);
                break;
        }
    }

    private void fillDot(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillOval(x - size / 2 + 1, y - size / 2 + 1, size, size);

        g2d.setColor(Color.WHITE);
        g2d.fillOval(x - size / 2, y - size / 2, size, size);

        g2d.setColor(new Color(200, 200, 200));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawOval(x - size / 2, y - size / 2, size, size);
    }

    private void drawResultLabel(Graphics2D g2d, int x, int y) {
        String resultText = currentResult == DiceResult.GREEN ? "FORWARD" : "BACKWARD";
        Color textColor = currentResult == DiceResult.GREEN ? new Color(34, 139, 34) : new Color(220, 20, 60);

        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        FontMetrics fm = g2d.getFontMetrics();
        int textY = y + fm.getAscent() / 2;

        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.drawString(resultText, x + 1, textY + 1);

        g2d.setColor(textColor);
        g2d.drawString(resultText, x, textY);
    }

    private void drawRollingText(Graphics2D g2d, int x, int y) {
        String text = "ROLLING...";
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        int textY = y + fm.getAscent() / 2;

        g2d.setColor(new Color(100, 100, 100));
        g2d.drawString(text, x, textY);
    }

    public int getCurrentValue() {
        return currentValue;
    }

    public DiceResult getCurrentResult() {
        return currentResult;
    }

    public boolean isRolling() {
        return isRolling;
    }

    public interface DiceRollCallback {
        void onRollComplete(int value, DiceResult result);
    }
}