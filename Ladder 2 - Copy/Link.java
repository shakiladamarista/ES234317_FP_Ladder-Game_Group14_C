import java.awt.*;
import java.awt.geom.*;

public class Link {
    private Node fromNode;
    private Node toNode;
    private Color color;
    private boolean isLadder;
    private boolean isRandomLink; // FIX: Flag untuk random links

    // Constructor untuk ladder/snake normal (backward compatibility)
    public Link(Node fromNode, Node toNode, boolean isLadder) {
        this.fromNode = fromNode;
        this.toNode = toNode;
        this.isLadder = isLadder;
        this.isRandomLink = false;

        // Warna standar: hijau untuk ladder, merah untuk snake
        this.color = isLadder ? new Color(34, 139, 34, 180) : new Color(220, 20, 60, 180);
    }

    // FIX: Constructor baru dengan parameter isRandomLink
    public Link(Node fromNode, Node toNode, boolean isLadder, boolean isRandomLink) {
        this.fromNode = fromNode;
        this.toNode = toNode;
        this.isLadder = isLadder;
        this.isRandomLink = isRandomLink;

        // FIX: Jika random link, gunakan SATU warna khusus (biru)
        if (isRandomLink) {
            this.color = new Color(30, 144, 255, 180); // Dodger Blue untuk semua random links
        } else {
            // Warna standar: hijau untuk ladder, merah untuk snake
            this.color = isLadder ? new Color(34, 139, 34, 180) : new Color(220, 20, 60, 180);
        }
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

    public boolean isLadder() {
        return isLadder;
    }

    public boolean isRandomLink() {
        return isRandomLink;
    }

    public void draw(Graphics2D g2d) {
        Point start = fromNode.getPosition();
        Point end = toNode.getPosition();

        // Offset untuk tidak menutupi node (mulai dari edge node)
        int nodeRadius = 30;

        // Hitung sudut dari start ke end
        double angle = Math.atan2(end.y - start.y, end.x - start.x);

        // Start point di edge node
        int startX = start.x + (int) (nodeRadius * Math.cos(angle));
        int startY = start.y + (int) (nodeRadius * Math.sin(angle));

        // End point di edge node
        int endX = end.x - (int) (nodeRadius * Math.cos(angle));
        int endY = end.y - (int) (nodeRadius * Math.sin(angle));

        // Buat Bezier curve yang smooth
        // Control points untuk lengkungan
        int midX = (startX + endX) / 2;
        int midY = (startY + endY) / 2;

        // Offset untuk membuat lengkungan ke samping (tidak menutupi nodes)
        int offsetDistance = 80; // Jarak lengkungan dari garis lurus

        // Perpendicular offset
        double perpAngle = angle + Math.PI / 2;
        int ctrlX = midX + (int) (offsetDistance * Math.cos(perpAngle));
        int ctrlY = midY + (int) (offsetDistance * Math.sin(perpAngle));

        // Draw smooth curve using QuadCurve2D
        QuadCurve2D curve = new QuadCurve2D.Float(startX, startY, ctrlX, ctrlY, endX, endY);

        // Draw shadow/outline
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
        g2d.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(curve);

        // Draw main curve
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.draw(curve);

        // Draw arrow at end
        drawArrowHead(g2d, ctrlX, ctrlY, endX, endY);

        // Draw label at control point
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        // FIX: Label berbeda untuk random link
        String label = isRandomLink ? "⚡" : (isLadder ? "🪜" : "🐍");

        // Shadow
        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.drawString(label, ctrlX - 8, ctrlY + 2);

        // Main label
        g2d.setColor(Color.WHITE);
        g2d.drawString(label, ctrlX - 10, ctrlY);
    }

    private void drawArrowHead(Graphics2D g2d, int ctrlX, int ctrlY, int endX, int endY) {
        // Hitung angle dari control point ke end point
        double angle = Math.atan2(endY - ctrlY, endX - ctrlX);
        int arrowSize = 15;

        int x1 = (int) (endX - arrowSize * Math.cos(angle - Math.PI / 6));
        int y1 = (int) (endY - arrowSize * Math.sin(angle - Math.PI / 6));
        int x2 = (int) (endX - arrowSize * Math.cos(angle + Math.PI / 6));
        int y2 = (int) (endY - arrowSize * Math.sin(angle + Math.PI / 6));

        // Fill arrow
        int[] xPoints = { endX, x1, x2 };
        int[] yPoints = { endY, y1, y2 };

        g2d.setColor(color);
        g2d.fillPolygon(xPoints, yPoints, 3);

        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawPolygon(xPoints, yPoints, 3);
    }
}