package com.acovisualization;

/**
 * Represents a single node (vertex) in the graph.
 * Each node has an ID and 2D coordinates for visualization.
 */
public class Node {
    private final int id;        // Unique identifier
    private final double x;      // X coordinate for visualization
    private final double y;      // Y coordinate for visualization

    /**
     * Creates a new node with specified ID and coordinates.
     * 
     * @param id Unique node identifier
     * @param x X coordinate (for visualization)
     * @param y Y coordinate (for visualization)
     */
    public Node(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the node's unique identifier.
     * 
     * @return Node ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the X coordinate for visualization.
     * 
     * @return X coordinate
     */
    public double getX() {
        return x;
    }

    /**
     * Returns the Y coordinate for visualization.
     * 
     * @return Y coordinate
     */
    public double getY() {
        return y;
    }
}
