# Ant Colony Optimization Path Finder

A JavaFX application that visualizes the Ant Colony Optimization (ACO) algorithm for finding the shortest path through a graph.

## Features

- **Interactive Graph Visualization**: View nodes and edges with the shortest path highlighted
- **Configurable Parameters**:
  - Number of nodes (5-100)
  - Evaporation rate (0.0-1.0)
  - Number of ants (1-200)
  - Q value (pheromone deposit constant)
  - Alpha (α) - pheromone importance
  - Beta (β) - heuristic importance
  - Number of iterations (1-1000)
- **Speed Control**: Adjustable slider to control algorithm execution speed
- **Real-time Statistics**: View current iteration and best distance found
- **Control Buttons**: Regenerate graph, Start/Stop algorithm

## Requirements

- Java 17 or higher
- Maven 3.6 or higher

## Building and Running

### Using Maven:

```bash
# Compile the project
mvn clean compile

# Run the application
mvn javafx:run
```

### Alternative: Run directly with Java

```bash
# Compile
mvn clean package

# Run (adjust JavaFX path if needed)
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp target/classes com.acovisualization.ACOApp
```

## How to Use

1. **Set Parameters**: Adjust the number of nodes and ACO parameters using the spinners
2. **Generate Graph**: Click "Regenerate" to create a new random graph
3. **Start Algorithm**: Click "Start" to begin the ACO algorithm
4. **Adjust Speed**: Use the speed slider to control how fast the algorithm runs (0 = fastest, 100 = slowest)
5. **View Results**: Watch the yellow path appear as the algorithm finds better solutions
6. **Stop**: Click "Stop" to pause the algorithm at any time

## Algorithm Parameters Explained

- **Nodes**: Number of cities/nodes in the graph
- **Evaporation Rate**: How quickly pheromones evaporate (higher = faster evaporation)
- **Ants**: Number of ants exploring in each iteration
- **Q**: Pheromone deposit constant (higher = more pheromone deposited)
- **α (Alpha)**: Importance of pheromone trails (higher = follow existing trails more)
- **β (Beta)**: Importance of distance heuristic (higher = prefer shorter edges)
- **Iterations**: Maximum number of algorithm iterations

## Visual Elements

- **Pink Lines**: All possible edges in the graph
- **Yellow Lines**: The current best path found by the algorithm
- **White Circles**: Nodes/cities in the graph

