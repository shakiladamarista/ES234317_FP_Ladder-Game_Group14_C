import java.util.*;

public class DijkstraPathFinder {
    private Board board;

    public DijkstraPathFinder(Board board) {
        this.board = board;
    }

    public List<Integer> findPath(int startNode, int diceValue, boolean isForward) {
        if (!isPrime(startNode)) {
            return new ArrayList<>();
        }

        Node[] allNodes = board.getAllNodes();
        Map<Integer, Integer> distances = new HashMap<>();
        Map<Integer, Integer> previous = new HashMap<>();
        Map<Integer, Integer> stepCount = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>();
        Set<Integer> visited = new HashSet<>();

        distances.put(startNode, 0);
        stepCount.put(startNode, 0);
        pq.offer(new NodeDistance(startNode, 0));

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            int currentNode = current.nodeNumber;

            if (visited.contains(currentNode)) {
                continue;
            }

            visited.add(currentNode);
            int currentSteps = stepCount.get(currentNode);

            if (currentSteps >= diceValue) {
                continue;
            }

            List<Edge> edges = new ArrayList<>();

            if (isForward) {
                int nextNormal = currentNode + 1;
                if (nextNormal <= board.getTotalNodes()) {
                    edges.add(new Edge(nextNormal, 1));
                }
            } else {
                int nextNormal = currentNode - 1;
                if (nextNormal >= 1) {
                    edges.add(new Edge(nextNormal, 1));
                }
            }

            Link linkFromCurrent = board.getLinkFromNode(currentNode);
            if (linkFromCurrent != null) {
                int linkDestination = linkFromCurrent.getToNode().getNumber();
                edges.add(new Edge(linkDestination, 1));
            }

            for (Edge edge : edges) {
                int neighborNode = edge.destination;
                int edgeSteps = edge.steps;

                if (neighborNode < 1 || neighborNode > board.getTotalNodes()) {
                    continue;
                }

                int newSteps = currentSteps + edgeSteps;

                if (newSteps > diceValue) {
                    continue;
                }

                Node neighbor = allNodes[neighborNode];
                if (neighbor == null) {
                    continue;
                }

                int newDistance = distances.get(currentNode) + (100 - neighbor.getBonusPoints());

                if (!distances.containsKey(neighborNode) || newDistance < distances.get(neighborNode)) {
                    distances.put(neighborNode, newDistance);
                    previous.put(neighborNode, currentNode);
                    stepCount.put(neighborNode, newSteps);
                    pq.offer(new NodeDistance(neighborNode, newDistance));
                }
            }
        }

        int bestNode = startNode;
        int bestPoints = 0;

        for (Map.Entry<Integer, Integer> entry : stepCount.entrySet()) {
            int node = entry.getKey();
            int steps = entry.getValue();

            if (steps == diceValue && distances.containsKey(node) && allNodes[node] != null) {
                int totalPoints = calculatePathPoints(startNode, node, previous, allNodes);
                if (totalPoints > bestPoints) {
                    bestPoints = totalPoints;
                    bestNode = node;
                }
            }
        }

        if (bestNode == startNode) {
            return new ArrayList<>();
        }

        List<Integer> path = reconstructPath(startNode, bestNode, previous);
        return path;
    }

    private int calculatePathPoints(int start, int end, Map<Integer, Integer> previous, Node[] allNodes) {
        List<Integer> path = reconstructPath(start, end, previous);
        int totalPoints = 0;

        for (int nodeNum : path) {
            Node node = allNodes[nodeNum];
            if (node != null) {
                totalPoints += node.getBonusPoints();
            }
        }

        return totalPoints;
    }

    private List<Integer> reconstructPath(int start, int end, Map<Integer, Integer> previous) {
        LinkedList<Integer> path = new LinkedList<>();
        Integer current = end;

        while (current != null && current != start) {
            path.addFirst(current);
            current = previous.get(current);
        }

        if (current == null) {
            return new ArrayList<>();
        }

        path.addFirst(start);
        return new ArrayList<>(path);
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

    private static class Edge {
        int destination;
        int steps;

        Edge(int destination, int steps) {
            this.destination = destination;
            this.steps = steps;
        }
    }

    private static class NodeDistance implements Comparable<NodeDistance> {
        int nodeNumber;
        int distance;

        NodeDistance(int nodeNumber, int distance) {
            this.nodeNumber = nodeNumber;
            this.distance = distance;
        }

        @Override
        public int compareTo(NodeDistance other) {
            return Integer.compare(this.distance, other.distance);
        }
    }
}