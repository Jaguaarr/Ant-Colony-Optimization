package com.acovisualization;

import java.util.*;

/**
 * Represents a complete graph where each node is connected to every other node.
 * Maintains distance matrix and pheromone trails for the ACO algorithm.
 */
public class Graph {
    // Graph structure
    private final List<Node> nodes;
    private final double[][] distances;    // Distance between each pair of nodes
    private final double[][] pheromones;   // Pheromone level on each edge
    private final int numNodes;
    private final double canvasWidth;
    private final double canvasHeight;

    /**
     * Constructs a new graph with randomly positioned nodes.
     * 
     * @param numNodes Number of nodes in the graph
     * @param canvasWidth Width of the canvas for node positioning
     * @param canvasHeight Height of the canvas for node positioning
     */
    public Graph(int numNodes, double canvasWidth, double canvasHeight) {
        this.numNodes = numNodes;
        this.canvasWidth = canvasWidth;
        this.canvasHeight = canvasHeight;
        this.nodes = new ArrayList<>();
        this.distances = new double[numNodes][numNodes];
        this.pheromones = new double[numNodes][numNodes];
        
        // Initialize graph structure
        generateRandomNodes();
        calculateDistances();
        initializePheromones();
    }

    /**
     * Generates nodes at random positions within the canvas bounds.
     * Node positions are used for visualization and distance calculation.
     */
    private void generateRandomNodes() {
        Random random = new Random();
        double margin = 50; // Margin from edges
        for (int i = 0; i < numNodes; i++) {
            // Position nodes within canvas area (leaving margins)
            double x = margin + random.nextDouble() * (canvasWidth - 2 * margin);
            double y = margin + random.nextDouble() * (canvasHeight - 2 * margin);
            nodes.add(new Node(i, x, y));
        }
    }

    /**
     * Calculates Euclidean distances between all pairs of nodes.
     * Distance matrix is symmetric (distance[i][j] == distance[j][i]).
     */
    private void calculateDistances() {
        for (int i = 0; i < numNodes; i++) {
            for (int j = 0; j < numNodes; j++) {
                if (i == j) {
                    distances[i][j] = 0; // Distance to self is zero
                } else {
                    // Calculate Euclidean distance
                    Node node1 = nodes.get(i);
                    Node node2 = nodes.get(j);
                    double dx = node1.getX() - node2.getX();
                    double dy = node1.getY() - node2.getY();
                    distances[i][j] = Math.sqrt(dx * dx + dy * dy);
                }
            }
        }
    }

    /**
     * Initializes pheromone trails on all edges to a uniform value.
     * This gives all paths equal initial attractiveness.
     */
    private void initializePheromones() {
        double initialPheromone = 1.0;
        for (int i = 0; i < numNodes; i++) {
            for (int j = 0; j < numNodes; j++) {
                if (i != j) {
                    // Initialize all edges with same pheromone level
                    pheromones[i][j] = initialPheromone;
                }
            }
        }
    }

    /**
     * Updates pheromone trails based on ant paths.
     * This is a key step in the ACO algorithm:
     * 1. Evaporates existing pheromones
     * 2. Deposits new pheromones based on ant path quality
     * 
     * @param evaporationRate Rate at which pheromones evaporate (0.0 to 1.0)
     * @param ants List of ants that completed paths
     * @param Q Pheromone deposit constant (higher Q = more pheromone deposited)
     */
    public void updatePheromones(double evaporationRate, List<Ant> ants, double Q) {
        // Step 1: Evaporate existing pheromones
        // This prevents old, poor solutions from dominating
        for (int i = 0; i < numNodes; i++) {
            for (int j = 0; j < numNodes; j++) {
                if (i != j) {
                    pheromones[i][j] *= (1 - evaporationRate);
                }
            }
        }

        // Step 2: Deposit pheromones based on path quality
        // Shorter paths deposit more pheromone (Q / pathLength)
        for (Ant ant : ants) {
            List<Integer> path = ant.getPath();
            double pathLength = ant.getPathLength();
            
            // Only deposit pheromones if ant reached the end and path is valid
            if (ant.reachedEnd() && pathLength > 0 && path.size() > 1) {
                // Calculate pheromone deposit (inverse of path length)
                double pheromoneDeposit = Q / pathLength;
                
                // Deposit on each edge in the path
                for (int i = 0; i < path.size() - 1; i++) {
                    int from = path.get(i);
                    int to = path.get(i + 1);
                    pheromones[from][to] += pheromoneDeposit;
                    pheromones[to][from] += pheromoneDeposit; // Graph is symmetric
                }
            }
        }
    }

    /**
     * Gets the distance between two nodes.
     * 
     * @param from Source node index
     * @param to Destination node index
     * @return Euclidean distance between nodes
     */
    public double getDistance(int from, int to) {
        return distances[from][to];
    }

    /**
     * Gets the current pheromone level on an edge.
     * 
     * @param from Source node index
     * @param to Destination node index
     * @return Current pheromone level
     */
    public double getPheromone(int from, int to) {
        return pheromones[from][to];
    }

    /**
     * Returns the list of all nodes in the graph.
     * 
     * @return List of Node objects
     */
    public List<Node> getNodes() {
        return nodes;
    }

    /**
     * Returns the number of nodes in the graph.
     * 
     * @return Number of nodes
     */
    public int getNumNodes() {
        return numNodes;
    }

    /**
     * Regenerates the graph with new random node positions.
     * Useful for testing different graph configurations.
     */
    public void regenerate() {
        nodes.clear();
        generateRandomNodes();
        calculateDistances();
        initializePheromones();
    }
}
