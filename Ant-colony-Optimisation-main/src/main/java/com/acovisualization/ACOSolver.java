package com.acovisualization;

import java.util.*;

/**
 * Implements the Ant Colony Optimization (ACO) algorithm for finding
 * the shortest path between two nodes in a graph.
 * 
 * The algorithm works by simulating multiple ants that explore the graph,
 * depositing pheromones on edges. Better paths accumulate more pheromone,
 * making them more attractive to future ants.
 */
public class ACOSolver {
    // Graph being solved
    private Graph graph;
    
    // Start and end nodes for path finding
    private int startNode;
    private int endNode;
    
    // Best solution found so far
    private List<Integer> bestPath;
    private double bestDistance;
    
    // Algorithm state
    private int currentIteration;
    private boolean running;
    
    // ACO algorithm parameters
    private int numAnts;              // Number of ants per iteration
    private double evaporationRate;   // Rate at which pheromones evaporate (0-1)
    private double alpha;             // Importance of pheromone trails
    private double beta;              // Importance of heuristic (distance)
    private double Q;                 // Pheromone deposit constant
    private int maxIterations;        // Maximum number of iterations
    private int maxPathLength;        // Maximum path length to prevent infinite loops

    /**
     * Constructs a new ACO solver with specified parameters.
     * 
     * @param graph The graph to solve
     * @param numAnts Number of ants to use per iteration
     * @param evaporationRate Pheromone evaporation rate (0.0 to 1.0)
     * @param alpha Pheromone importance factor
     * @param beta Heuristic importance factor
     * @param Q Pheromone deposit constant
     * @param maxIterations Maximum number of iterations to run
     */
    public ACOSolver(Graph graph, int numAnts, double evaporationRate, 
                     double alpha, double beta, double Q, int maxIterations) {
        this.graph = graph;
        this.numAnts = numAnts;
        this.evaporationRate = evaporationRate;
        this.alpha = alpha;
        this.beta = beta;
        this.Q = Q;
        this.maxIterations = maxIterations;
        this.maxPathLength = graph.getNumNodes() * 2; // Allow some exploration
        this.bestDistance = Double.MAX_VALUE;
        this.currentIteration = 0;
        this.running = false;
        this.startNode = 0;
        this.endNode = graph.getNumNodes() - 1;
    }

    /**
     * Updates the algorithm parameters without resetting the state.
     * Useful for adjusting parameters during execution.
     * 
     * @param numAnts New number of ants
     * @param evaporationRate New evaporation rate
     * @param alpha New alpha value
     * @param beta New beta value
     * @param Q New Q value
     * @param maxIterations New maximum iterations
     */
    public void updateParameters(int numAnts, double evaporationRate, 
                                  double alpha, double beta, double Q, int maxIterations) {
        this.numAnts = numAnts;
        this.evaporationRate = evaporationRate;
        this.alpha = alpha;
        this.beta = beta;
        this.Q = Q;
        this.maxIterations = maxIterations;
        this.maxPathLength = graph.getNumNodes() * 2;
    }

    /**
     * Sets a new graph and resets the solver state.
     * 
     * @param graph New graph to solve
     */
    public void setGraph(Graph graph) {
        this.graph = graph;
        this.maxPathLength = graph.getNumNodes() * 2;
        this.bestDistance = Double.MAX_VALUE;
        this.currentIteration = 0;
        // Reset start/end to valid nodes
        if (graph.getNumNodes() > 0) {
            this.startNode = 0;
            this.endNode = Math.min(graph.getNumNodes() - 1, this.endNode);
        }
    }

    /**
     * Sets the start and end nodes for path finding.
     * 
     * @param startNode Starting node index
     * @param endNode Target node index
     */
    public void setStartEndNodes(int startNode, int endNode) {
        if (startNode >= 0 && startNode < graph.getNumNodes() &&
            endNode >= 0 && endNode < graph.getNumNodes() &&
            startNode != endNode) {
            this.startNode = startNode;
            this.endNode = endNode;
            reset(); // Reset when changing nodes
        }
    }

    /**
     * Gets the current start node.
     * 
     * @return Start node index
     */
    public int getStartNode() {
        return startNode;
    }

    /**
     * Gets the current end node.
     * 
     * @return End node index
     */
    public int getEndNode() {
        return endNode;
    }

    /**
     * Runs a single iteration of the ACO algorithm.
     * Each iteration:
     * 1. Creates ants and has them build paths from start to end
     * 2. Updates the best solution if a better one is found
     * 3. Updates pheromone trails based on ant paths
     * 4. Increments the iteration counter
     */
    public void runIteration() {
        // Don't run if not active or already complete
        if (!running || currentIteration >= maxIterations) {
            return;
        }

        List<Ant> ants = new ArrayList<>();

        // Create ants and have each build a path from start to end
        for (int i = 0; i < numAnts; i++) {
            Ant ant = new Ant(graph, startNode, endNode);
            ant.buildPath(alpha, beta, maxPathLength);
            ants.add(ant);

            // Track the best solution found (only count paths that reached the end)
            if (ant.reachedEnd() && ant.getPathLength() < bestDistance) {
                bestDistance = ant.getPathLength();
                bestPath = new ArrayList<>(ant.getPath());
            }
        }

        // Update pheromone trails based on ant paths
        graph.updatePheromones(evaporationRate, ants, Q);
        currentIteration++;
    }

    /**
     * Returns a copy of the best path found so far.
     * 
     * @return List of node IDs representing the best path
     */
    public List<Integer> getBestPath() {
        return bestPath != null ? new ArrayList<>(bestPath) : new ArrayList<>();
    }

    /**
     * Returns the distance of the best path found.
     * 
     * @return Best path distance, or Double.MAX_VALUE if no solution found
     */
    public double getBestDistance() {
        return bestDistance;
    }

    /**
     * Returns the current iteration number.
     * 
     * @return Current iteration (0-based)
     */
    public int getCurrentIteration() {
        return currentIteration;
    }

    /**
     * Checks if the algorithm is currently running.
     * 
     * @return true if running, false otherwise
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Sets the running state of the algorithm.
     * 
     * @param running New running state
     */
    public void setRunning(boolean running) {
        this.running = running;
    }

    /**
     * Resets the solver to initial state.
     * Clears the best solution and resets iteration counter.
     */
    public void reset() {
        currentIteration = 0;
        bestDistance = Double.MAX_VALUE;
        bestPath = null;
    }

    /**
     * Checks if the algorithm has completed all iterations.
     * 
     * @return true if current iteration >= max iterations
     */
    public boolean isComplete() {
        return currentIteration >= maxIterations;
    }
}
