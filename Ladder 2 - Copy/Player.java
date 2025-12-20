import java.awt.*;

public class Player {
    private String name;
    private int position;
    private int points;
    private Color color;

    public static final Color[] PLAYER_COLORS = {
            new Color(231, 76, 60),
            new Color(52, 152, 219),
            new Color(46, 204, 113),
            new Color(241, 196, 15)
    };

    public Player(String name, int playerIndex) {
        this.name = name;
        this.position = 1;
        this.points = 0;
        this.color = PLAYER_COLORS[playerIndex % PLAYER_COLORS.length];
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getPoints() {
        return points;
    }

    public void addPoints(int points) {
        this.points += points;
    }

    public Color getColor() {
        return color;
    }

    public boolean isAtMultipleOf5() {
        return position % 5 == 0 && position != 0;
    }

    @Override
    public String toString() {
        return name + " (Position: " + position + ", Points: " + points + ")";
    }
}