// --== CS400 File Header Information ==--
// Name: Celeste Qin
// Email: yqin47@wisc.edu
// Group and Team: G35
// Group TA: Alexander Peseckis
// Lecturer: Florian Heimerl
// Notes to Grader: <optional extra notes>

import java.util.PriorityQueue;
import java.util.List;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;

/**
 * This class extends the BaseGraph data structure with additional methods for
 * computing the total cost and list of node data along the shortest path
 * connecting a provided starting to ending nodes. This class makes use of
 * Dijkstra's shortest path algorithm.
 */
public class DijkstraGraph<NodeType, EdgeType extends Number>
        extends BaseGraph<NodeType, EdgeType>
        implements GraphADT<NodeType, EdgeType> {

    /**
     * While searching for the shortest path between two nodes, a SearchNode
     * contains data about one specific path between the start node and another
     * node in the graph. The final node in this path is stored in its node
     * field. The total cost of this path is stored in its cost field. And the
     * predecessor SearchNode within this path is referened by the predecessor
     * field (this field is null within the SearchNode containing the starting
     * node in its node field).
     *
     * SearchNodes are Comparable and are sorted by cost so that the lowest cost
     * SearchNode has the highest priority within a java.util.PriorityQueue.
     */
    protected class SearchNode implements Comparable<SearchNode> {
        public Node node;
        public double cost;
        public SearchNode predecessor;

        public SearchNode(Node node, double cost, SearchNode predecessor) {
            this.node = node;
            this.cost = cost;
            this.predecessor = predecessor;
        }

        public int compareTo(SearchNode other) {
            if (cost > other.cost)
                return +1;
            if (cost < other.cost)
                return -1;
            return 0;
        }
    }

    /**
     * Constructor that sets the map that the graph uses.
     * @param map the map that the graph uses to map a data object to the node
     *        object it is stored in
     */
    public DijkstraGraph(MapADT<NodeType, Node> map) {
        super(map);
    }

    /**
     * This helper method creates a network of SearchNodes while computing the
     * shortest path between the provided start and end locations. The
     * SearchNode that is returned by this method is represents the end of the
     * shortest path that is found: it's cost is the cost of that shortest path,
     * and the nodes linked together through predecessor references represent
     * all of the nodes along that shortest path (ordered from end to start).
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @return SearchNode for the final end node within the shortest path
     * @throws NoSuchElementException when no path from start to end is found
     *                                or when either start or end data do not
     *                                correspond to a graph node
     */
    protected SearchNode computeShortestPath(NodeType start, NodeType end) {
        // Initialize the priority queue for the SearchNodes
        PriorityQueue<SearchNode> pq = new PriorityQueue<>();

        // Create a map to track visited nodes and their shortest path costs
        PlaceholderMap<NodeType, SearchNode> visited = new PlaceholderMap<>();

        // Get the starting node from the nodes map
        Node startNode = nodes.get(start);
        if (startNode == null) {
            throw new NoSuchElementException("Start node not found in the graph.");
        }

        // Add the start node to the priority queue with 0 cost and no predecessor
        pq.add(new SearchNode(startNode, 0, null));

        while (!pq.isEmpty()) {
            // Get and remove the head of the queue
            SearchNode current = pq.remove();

            // If the end node is reached, return the current SearchNode
            if (current.node.data.equals(end)) {
                return current;
            }

            // Skip if already visited
            if (visited.containsKey(current.node.data)) {
                continue;
            }

            // Mark the current node as visited to the map
            visited.put(current.node.data, current);

            // Check all the edges leaving the current node
            for (Edge edge : current.node.edgesLeaving) {
                NodeType successorData = edge.successor.data;
                double edgeWeight = edge.data.doubleValue();
                double newPathCost = current.cost + edgeWeight;

                // If successor not visited or new path cost is lower, add to queue
                if (!visited.containsKey(successorData)) {
                    pq.add(new SearchNode(edge.successor, newPathCost, current));
                }
            }
        }

        // Throw exception for no path exists from start to end
        throw new NoSuchElementException("No path exists from start to end.");
    }

    /**
     * Returns the list of data values from nodes along the shortest path
     * from the node with the provided start value through the node with the
     * provided end value. This list of data values starts with the start
     * value, ends with the end value, and contains intermediary values in the
     * order they are encountered while traversing this shorteset path. This
     * method uses Dijkstra's shortest path algorithm to find this solution.
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @return list of data item from node along this shortest path
     */
    public List<NodeType> shortestPathData(NodeType start, NodeType end) {
        // implement in step 5.4

        // Initialize list to store the path data
        List<NodeType> path = new LinkedList<>();

        // Find the shortest path
        SearchNode current = computeShortestPath(start, end);
        while (current != null) {
            path.add(0, current.node.data);
            current = current.predecessor;
        }
        return path;
    }

    /**
     * Returns the cost of the path (sum over edge weights) of the shortest
     * path freom the node containing the start data to the node containing the
     * end data. This method uses Dijkstra's shortest path algorithm to find
     * this solution.
     *
     * @param start the data item in the starting node for the path
     * @param end   the data item in the destination node for the path
     * @return the cost of the shortest path between these nodes
     */
    public double shortestPathCost(NodeType start, NodeType end) {
        // implement in step 5.4
        // Find the shortest path
        SearchNode current = computeShortestPath(start, end);
        // Initialize instance to store path cost
        double pathCost = (double) current.cost;
        return pathCost;
    }

    // TODO: implement 3+ tests in step 4.1
    /**
     * Test Case 1: Test shortest Path
     * This method will find shortest path from A to E
     * Return true if path is A, B, D, E and cost is 8
     */
    @Test
    public void testShortestPath1() {
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>(new PlaceholderMap<>());
        // Add nodes and edges to the graph
        graph.insertNode("A");
        graph.insertNode("B");
        graph.insertNode("C");
        graph.insertNode("D");
        graph.insertNode("E");
        graph.insertNode("F");
        graph.insertNode("G");
        graph.insertNode("H");
        graph.insertEdge("A", "B", 4);
        graph.insertEdge("B", "E", 8);
        graph.insertEdge("A", "E", 15);
        graph.insertEdge("A", "C", 2);
        graph.insertEdge("C", "D", 5);
        graph.insertEdge("B", "D", 1);
        graph.insertEdge("D", "E", 3);
        graph.insertEdge("D", "F", 0);
        graph.insertEdge("F", "D", 2);
        graph.insertEdge("F", "H", 4);
        graph.insertEdge("G", "H", 4);

        Assertions.assertEquals("[A, B, D, E]", graph.shortestPathData("A", "E").toString());

        // Expected cost from A to E is 8
        double expectedCost = 8.0;
        Assertions.assertEquals(expectedCost, graph.shortestPathCost("A", "E"));
    }
    /**
     * Test Case 2: Test shortest Path
     * This method will find shortest path from C to H
     * Return true if path is C, D, F, H and cost is 9
     */
    @Test
    public void testShortestPath2() {
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>(new PlaceholderMap<>());
        // Add nodes and edges to the graph
        graph.insertNode("A");
        graph.insertNode("B");
        graph.insertNode("C");
        graph.insertNode("D");
        graph.insertNode("E");
        graph.insertNode("F");
        graph.insertNode("G");
        graph.insertNode("H");
        graph.insertEdge("A", "B", 4);
        graph.insertEdge("B", "E", 8);
        graph.insertEdge("A", "E", 15);
        graph.insertEdge("A", "C", 2);
        graph.insertEdge("C", "D", 5);
        graph.insertEdge("B", "D", 1);
        graph.insertEdge("D", "E", 3);
        graph.insertEdge("D", "F", 0);
        graph.insertEdge("F", "D", 2);
        graph.insertEdge("F", "H", 4);
        graph.insertEdge("G", "H", 4);

        // Expected shortest path from C to H is C -> D -> F -> H
        Assertions.assertEquals("[C, D, F, H]", graph.shortestPathData("C", "H").toString());

        // Expected cost from C to H is 9
        double expectedCost = 9.0;
        Assertions.assertEquals(expectedCost, graph.shortestPathCost("C", "H"));
    }
    /**
     * Test Case 3: Test no direct Path
     * This method will test no path from E to F
     * Return true no direct path is found between E and F
     */

    @Test
    public void testNoPath() {
        DijkstraGraph<String, Integer> graph = new DijkstraGraph<>(new PlaceholderMap<>());
        // Add nodes and edges to the graph
        graph.insertNode("A");
        graph.insertNode("B");
        graph.insertNode("D");
        graph.insertNode("C");
        graph.insertNode("E");
        graph.insertNode("F");
        graph.insertNode("G");
        graph.insertNode("H");
        graph.insertEdge("A", "B", 4);
        graph.insertEdge("B", "E", 8);
        graph.insertEdge("A", "E", 15);
        graph.insertEdge("A", "C", 2);
        graph.insertEdge("C", "D", 5);
        graph.insertEdge("B", "D", 1);
        graph.insertEdge("D", "E", 3);
        graph.insertEdge("D", "F", 0);
        graph.insertEdge("F", "D", 2);
        graph.insertEdge("F", "H", 4);
        graph.insertEdge("G", "H", 4);

        // No path starts from E to F
        Assertions.assertThrows(NoSuchElementException.class, () -> {
            // This call should throw the exception because there is no path from E to F
            graph.shortestPathData("E", "F");
        });
    }


}
