import java.awt.*;
import java.util.*;

public class Node implements Comparable<Node> {
    private int number;
    private Point position;
    private int bonusPoints;
    private Color color;
    private java.util.List<Link> connectedLinks;

    private static final Color[] NODE_COLORS = {
            new Color(168, 218, 220),
            new Color(255, 218, 185),
            new Color(255, 182, 193),
            new Color(221, 160, 221),
            new Color(152, 251, 152)
    };

    public Node(int number, Point position) {
        this.number = number;
        this.position = position;
        this.bonusPoints = generateBonusPoints();
        this.color = NODE_COLORS[number % NODE_COLORS.length];
        this.connectedLinks = new ArrayList<>();
    }

    private int generateBonusPoints() {
        if (number % 5 == 0) {
            return 50 + (int) (Math.random() * 50);
        } else if (isPrime(number)) {
            return 30 + (int) (Math.random() * 30);
        } else {
            return 10 + (int) (Math.random() * 20);
        }
    }

    private boolean isPrime(int n) {
        if (n <= 1)
            return false;
        if (n <= 3)
            return true;
        if (n % 2 == 0 || n % 3 == 0)
            return false;
        for (int i = 5; i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0)
                return false;
        }
        return true;
    }

    public boolean isPrimeNode() {
        return isPrime(number);
    }

    public boolean isMultipleOf5() {
        return number % 5 == 0 && number != 0;
    }

    public int getNumber() {
        return number;
    }

    public Point getPosition() {
        return position;
    }

    public int getBonusPoints() {
        return bonusPoints;
    }

    public Color getColor() {
        return color;
    }

    public void addLink(Link link) {
        connectedLinks.add(link);
    }

    public java.util.List<Link> getConnectedLinks() {
        return connectedLinks;
    }

    @Override
    public int compareTo(Node other) {
        return Integer.compare(this.number, other.number);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Node node = (Node) obj;
        return number == node.number;
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }
}