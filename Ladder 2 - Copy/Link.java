import java.awt.*;

public class Link {
    private Node fromNode;
    private Node toNode;
    private Color color;

    public Link(Node fromNode, Node toNode) {
        this.fromNode = fromNode;
        this.toNode = toNode;
        this.color = new Color(34, 139, 34, 180);
    }

    public Node getFromNode() {
        return fromNode;
    }

    public Node getToNode() {
        return toNode;
    }

    public Color getColor() {
        return color;
    }

    public void draw(Graphics2D g2d) {
        Point start = fromNode.getPosition();
        Point end = toNode.getPosition();

        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
        g2d.setStroke(new BasicStroke(8));
        g2d.drawLine(start.x, start.y, end.x, end.y);

        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(5));
        g2d.drawLine(start.x, start.y, end.x, end.y);

        drawSimpleArrow(g2d, start.x, start.y, end.x, end.y);

        int midX = (start.x + end.x) / 2;
        int midY = (start.y + end.y) / 2;

        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        String label = "🪜";

        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString(label, midX - 8, midY + 2);

        g2d.setColor(Color.WHITE);
        g2d.drawString(label, midX - 10, midY);
    }

    private void drawSimpleArrow(Graphics2D g2d, int x1, int y1, int x2, int y2) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int arrowSize = 15;

        int ax1 = (int) (x2 - arrowSize * Math.cos(angle - Math.PI / 6));
        int ay1 = (int) (y2 - arrowSize * Math.sin(angle - Math.PI / 6));
        int ax2 = (int) (x2 - arrowSize * Math.cos(angle + Math.PI / 6));
        int ay2 = (int) (y2 - arrowSize * Math.sin(angle + Math.PI / 6));

        int[] xPoints = { x2, ax1, ax2 };
        int[] yPoints = { y2, ay1, ay2 };

        g2d.setColor(color);
        g2d.fillPolygon(xPoints, yPoints, 3);

        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(xPoints, yPoints, 3);
    }
}