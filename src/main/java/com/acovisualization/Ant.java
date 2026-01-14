package com.acovisualization;

import java.util.*;

/**
 * Represents a single ant in the Ant Colony Optimization algorithm.
 * Each ant explores the graph and builds a path from a start node to an end node.
 * Ants use pheromone trails and distance heuristics to make decisions.
 */
public class Ant {
    private final Graph graph;
    private final List<Integer> path;      // Sequence of nodes in the path
    private final Set<Integer> visited;    // Nodes already visited (for quick lookup)
    private final Random random;
    private double pathLength;             // Total distance of the path
    private int currentNode;                // Current node position
    private final int endNode;              // Target destination node

    /**
     * Creates a new ant starting at the specified node with a target end node.
     * 
     * @param graph The graph to explore
     * @param startNode Initial node to start from
     * @param endNode Target node to reach
     */
    public Ant(Graph graph, int startNode, int endNode) {
        this.graph = graph;
        this.path = new ArrayList<>();
        this.visited = new HashSet<>();
        this.random = new Random();
        this.currentNode = startNode;
        this.endNode = endNode;
        this.path.add(startNode);
        this.visited.add(startNode);
        this.pathLength = 0;
    }

    /**
     * Builds a path from the start node to the end node.
     * Uses probability-based selection that considers both pheromone trails
     * and distance heuristics. Allows revisiting nodes to avoid getting stuck.
     * 
     * @param alpha Pheromone importance factor (higher = follow trails more)
     * @param beta Heuristic importance factor (higher = prefer shorter edges)
     * @param maxPathLength Maximum path length to prevent infinite loops
     */
    public void buildPath(double alpha, double beta, int maxPathLength) {
        // Continue until we reach the end node or exceed max path length
        while (currentNode != endNode && path.size() < maxPathLength) {
            int nextNode = selectNextNode(alpha, beta);
            
            // If we can't find a valid next node, break to avoid infinite loop
            if (nextNode == -1) {
                break;
            }
            
            path.add(nextNode);
            pathLength += graph.getDistance(currentNode, nextNode);
            currentNode = nextNode;
            
            // Allow revisiting nodes, but track to avoid immediate cycles
            if (path.size() > 2 && nextNode == path.get(path.size() - 3)) {
                // Avoid immediate back-and-forth
                visited.add(nextNode);
            } else {
                visited.clear(); // Clear visited to allow exploration
                visited.add(nextNode);
            }
        }
    }

    /**
     * Selects the next node to visit using probability-based selection.
     * The probability is based on:
     * - Pheromone level on the edge (raised to alpha power)
     * - Heuristic value (1/distance, raised to beta power)
     * - Preference for moving toward the end node
     * 
     * This implements the ACO probability formula:
     * P(i,j) = [τ(i,j)]^α * [η(i,j)]^β / Σ([τ(i,k)]^α * [η(i,k)]^β)
     * 
     * where:
     * - τ(i,j) is pheromone level
     * - η(i,j) is heuristic (1/distance, with bonus for moving toward goal)
     * - α and β are importance weights
     * 
     * @param alpha Pheromone importance
     * @param beta Heuristic importance
     * @return Next node to visit, or -1 if no valid node found
     */
    private int selectNextNode(double alpha, double beta) {
        List<Integer> candidates = new ArrayList<>();
        double[] probabilities = new double[graph.getNumNodes()];
        double sum = 0;

        // Calculate probability for each node (allow revisiting, but prefer unvisited)
        for (int i = 0; i < graph.getNumNodes(); i++) {
            if (i != currentNode) { // Can't stay at current node
                // Get pheromone level and raise to alpha power
                double pheromone = Math.pow(graph.getPheromone(currentNode, i), alpha);
                
                // Get distance and calculate heuristic (inverse distance)
                double distance = graph.getDistance(currentNode, i);
                double heuristic = distance > 0 ? 1.0 / distance : 1.0;
                
                // Bonus: prefer moving toward the end node
                double distanceToEnd = graph.getDistance(i, endNode);
                double distanceFromCurrentToEnd = graph.getDistance(currentNode, endNode);
                if (distanceToEnd < distanceFromCurrentToEnd) {
                    heuristic *= 1.5; // Bonus for moving closer to goal
                }
                
                // Penalty for recently visited nodes (but not complete ban)
                if (visited.contains(i) && path.size() > 1) {
                    heuristic *= 0.3; // Reduce probability of revisiting
                }
                
                // Calculate combined value: pheromone^alpha * heuristic^beta
                double value = pheromone * Math.pow(heuristic, beta);
                probabilities[i] = value;
                sum += value;
                candidates.add(i);
            }
        }

        // If no candidates, return -1
        if (candidates.isEmpty() || sum == 0) {
            return -1;
        }

        // Roulette wheel selection: choose node based on probability
        double randomValue = random.nextDouble() * sum;
        double cumulative = 0;
        for (int candidate : candidates) {
            cumulative += probabilities[candidate];
            if (cumulative >= randomValue) {
                return candidate;
            }
        }

        // Fallback: return first candidate
        return candidates.get(0);
    }

    /**
     * Returns the path (sequence of visited nodes).
     * 
     * @return List of node IDs in order of visitation
     */
    public List<Integer> getPath() {
        return path;
    }

    /**
     * Returns the total length of the path.
     * 
     * @return Total distance traveled
     */
    public double getPathLength() {
        return pathLength;
    }
    
    /**
     * Checks if the ant successfully reached the end node.
     * 
     * @return true if path ends at the target end node
     */
    public boolean reachedEnd() {
        return !path.isEmpty() && path.get(path.size() - 1) == endNode;
    }
}
