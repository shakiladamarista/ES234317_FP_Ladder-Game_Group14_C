import java.awt.*;
import java.util.*;
import java.util.List;

public class Board {
    private Node[] nodes;
    private List<Link> links;
    private static final int TOTAL_NODES = 64;
    private static final int NODES_PER_ROW = 8;
    private static final int NODE_RADIUS = 30;
    private static final int SPACING = 90;
    private static final int START_X = 70;
    private static final int START_Y = 700;

    public Board() {
        nodes = new Node[TOTAL_NODES + 1]; // Index 0 unused, 1-64 used
        links = new ArrayList<>();
        initializeNodes();
        generateRandomLinks();
    }

    private void initializeNodes() {
        int nodeNum = 1;

        for (int row = 0; row < TOTAL_NODES / NODES_PER_ROW; row++) {
            boolean leftToRight = (row % 2 == 0);

            for (int col = 0; col < NODES_PER_ROW; col++) {
                int x, y;
                y = START_Y - (row * SPACING);

                if (leftToRight) {
                    x = START_X + (col * SPACING);
                } else {
                    x = START_X + ((NODES_PER_ROW - 1 - col) * SPACING);
                }

                nodes[nodeNum] = new Node(nodeNum, new Point(x, y));
                nodeNum++;
            }
        }
    }

    // FIX: Generate 5 random LADDERS dengan SATU warna (biru)
    private void generateRandomLinks() {
        Random random = new Random();
        Set<Integer> usedNodes = new HashSet<>();

        // Generate exactly 5 ladder links (all going up)
        for (int i = 0; i < 5; i++) {
            int from, to;

            do {
                // Random start node (not too close to end)
                from = random.nextInt(TOTAL_NODES - 15) + 1; // 1 to 49

                // Random jump distance (minimum 5, maximum 20)
                int jumpDistance = random.nextInt(16) + 5; // 5 to 20
                to = from + jumpDistance;

                // Make sure destination is valid
                if (to > TOTAL_NODES - 5) {
                    to = TOTAL_NODES - 5;
                }

            } while (usedNodes.contains(from) || usedNodes.contains(to) || from >= to);

            usedNodes.add(from);
            usedNodes.add(to);

            Link link = new Link(nodes[from], nodes[to], true, true);
            links.add(link);
            nodes[from].addLink(link);
        }
    }

    public Node getNode(int number) {
        if (number < 1 || number > TOTAL_NODES) {
            return null;
        }
        return nodes[number];
    }

    public Node[] getAllNodes() {
        return nodes;
    }

    public List<Link> getLinks() {
        return links;
    }

    public int getTotalNodes() {
        return TOTAL_NODES;
    }

    public void draw(Graphics2D g2d) {
        // Draw links first (behind nodes)
        for (Link link : links) {
            link.draw(g2d);
        }

        // Draw nodes
        for (int i = 1; i <= TOTAL_NODES; i++) {
            Node node = nodes[i];
            drawNode(g2d, node);
        }
    }

    private void drawNode(Graphics2D g2d, Node node) {
        Point pos = node.getPosition();

        // Draw shadow
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fillOval(pos.x - NODE_RADIUS + 2, pos.y - NODE_RADIUS + 2,
                NODE_RADIUS * 2, NODE_RADIUS * 2);

        // Draw node circle
        g2d.setColor(node.getColor());
        g2d.fillOval(pos.x - NODE_RADIUS, pos.y - NODE_RADIUS,
                NODE_RADIUS * 2, NODE_RADIUS * 2);

        // Draw border
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(pos.x - NODE_RADIUS, pos.y - NODE_RADIUS,
                NODE_RADIUS * 2, NODE_RADIUS * 2);

        // Draw node number
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        String numStr = String.valueOf(node.getNumber());
        int textX = pos.x - fm.stringWidth(numStr) / 2;
        int textY = pos.y + fm.getAscent() / 2 - 2;
        g2d.drawString(numStr, textX, textY);

        // Draw special indicators
        if (node.isMultipleOf5()) { // FIX: Gunakan method dari Node
            // Star for multiple of 5
            drawStar(g2d, pos.x, pos.y - NODE_RADIUS - 10);
        }

        if (node.isPrimeNode()) {
            // Diamond for prime numbers
            drawDiamond(g2d, pos.x + NODE_RADIUS + 10, pos.y);
        }

        // Show bonus points
        g2d.setColor(new Color(255, 215, 0));
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        String points = "+" + node.getBonusPoints();
        FontMetrics fmPoints = g2d.getFontMetrics();
        textX = pos.x - fmPoints.stringWidth(points) / 2;
        textY = pos.y + NODE_RADIUS + 14;
        g2d.drawString(points, textX, textY);
    }

    private void drawStar(Graphics2D g2d, int cx, int cy) {
        int[] xPoints = new int[10];
        int[] yPoints = new int[10];
        int outerRadius = 8;
        int innerRadius = 4;

        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 2 + (2 * Math.PI * i / 10);
            int radius = (i % 2 == 0) ? outerRadius : innerRadius;
            xPoints[i] = cx + (int) (radius * Math.cos(angle));
            yPoints[i] = cy - (int) (radius * Math.sin(angle));
        }

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillPolygon(xPoints, yPoints, 10);
        g2d.setColor(new Color(255, 140, 0));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawPolygon(xPoints, yPoints, 10);
    }

    private void drawDiamond(Graphics2D g2d, int cx, int cy) {
        int[] xPoints = { cx, cx + 5, cx, cx - 5 };
        int[] yPoints = { cy - 5, cy, cy + 5, cy };

        g2d.setColor(new Color(147, 112, 219));
        g2d.fillPolygon(xPoints, yPoints, 4);
        g2d.setColor(new Color(75, 0, 130));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawPolygon(xPoints, yPoints, 4);
    }

    public Link getLinkFromNode(int nodeNumber) {
        for (Link link : links) {
            if (link.getFromNode().getNumber() == nodeNumber) {
                return link;
            }
        }
        return null;
    }
}