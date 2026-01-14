package com.acovisualization;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Main controller for the Ant Colony Optimization visualization application.
 * Manages the UI layout, user interactions, and coordinates between the graph
 * visualization and the ACO algorithm solver.
 */
public class ACOController {
    // Core UI components
    private final BorderPane root;
    private final Canvas canvas;
    private final GraphicsContext gc;
    
    // Algorithm parameter input controls
    private Spinner<Integer> nodesSpinner;
    private Spinner<Integer> startNodeSpinner;
    private Spinner<Integer> endNodeSpinner;
    private Spinner<Double> evaporationSpinner;
    private Spinner<Integer> antsSpinner;
    private Spinner<Double> qSpinner;
    private Spinner<Double> alphaSpinner;
    private Spinner<Double> betaSpinner;
    private Spinner<Integer> iterationsSpinner;
    private Slider speedSlider;
    
    // Control buttons for algorithm execution
    private Button regenerateButton;
    private Button startButton;
    private Button stopButton;
    
    // Statistics display labels
    private Label iterationLabel;
    private Label bestDistanceLabel;
    
    // Model components
    private Graph graph;
    private ACOSolver solver;
    private AnimationTimer animationTimer;
    private long lastUpdate = 0;
    
    // Professional color scheme - monochromatic with subtle accents
    private static final String BACKGROUND_DARK = "#0f0f0f";
    private static final String PANEL_DARK = "#1a1a1a";
    private static final String PANEL_BORDER = "#2a2a2a";
    private static final String TEXT_PRIMARY = "#e0e0e0";
    private static final String TEXT_SECONDARY = "#b0b0b0";
    private static final String ACCENT_PRIMARY = "#4a9eff";
    private static final String ACCENT_HOVER = "#5fb0ff";
    private static final String BUTTON_SUCCESS = "#2d8659";
    private static final String BUTTON_DANGER = "#8b3a3a";
    private static final String BUTTON_NEUTRAL = "#4a5568";
    
    /**
     * Constructor initializes the UI and sets up the initial graph and solver.
     */
    public ACOController() {
        // Initialize root container with dark background
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND_DARK + ";");
        
        // Initialize canvas for graph visualization (larger size)
        canvas = new Canvas(1200, 800);
        gc = canvas.getGraphicsContext2D();
        
        // Initialize graph and solver with default parameters
        int defaultNodes = 25;
        graph = new Graph(defaultNodes, canvas.getWidth(), canvas.getHeight());
        solver = new ACOSolver(graph, 50, 0.3, 1.0, 3.0, 500.0, 200);
        
        // Build UI layout
        HBox topPanel = createTopPanel();
        VBox rightPanel = createRightPanel();
        VBox leftPanel = createLeftPanel();
        
        root.setTop(topPanel);
        root.setRight(rightPanel);
        root.setLeft(leftPanel);
        root.setCenter(createCenterPanel());
        
        // Draw initial graph state
        drawGraph();
        
        // Start animation timer for algorithm execution
        setupAnimationTimer();
    }
    
    /**
     * Creates the top panel containing algorithm parameters and speed control.
     * @return HBox containing parameter inputs and controls
     */
    private HBox createTopPanel() {
        HBox topPanel = new HBox(30);
        topPanel.setPadding(new Insets(15, 20, 15, 20));
        topPanel.setStyle("-fx-background-color: " + PANEL_DARK + "; " +
                         "-fx-border-color: " + PANEL_BORDER + "; " +
                         "-fx-border-width: 0 0 1 0;");
        
        // Left section - Core algorithm parameters
        VBox leftParams = new VBox(10);
        leftParams.setPadding(new Insets(5));
        
        // Nodes parameter
        Label nodesLabel = createLabel("Nodes:");
        nodesSpinner = createIntegerSpinner(25, 5, 100, 25);
        nodesSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateNodeSpinners());
        HBox nodesBox = createParameterRow(nodesLabel, nodesSpinner);
        
        // Start and End node selection
        Label startLabel = createLabel("Start Node:");
        startNodeSpinner = createIntegerSpinner(0, 0, 24, 0);
        HBox startBox = createParameterRow(startLabel, startNodeSpinner);
        
        Label endLabel = createLabel("End Node:");
        endNodeSpinner = createIntegerSpinner(0, 0, 24, 24);
        HBox endBox = createParameterRow(endLabel, endNodeSpinner);
        
        // Evaporation rate parameter
        Label evapLabel = createLabel("Evaporation:");
        evaporationSpinner = createDoubleSpinner(0.3, 0.0, 1.0, 0.05);
        HBox evapBox = createParameterRow(evapLabel, evaporationSpinner);
        
        // Number of ants parameter
        Label antsLabel = createLabel("Ants:");
        antsSpinner = createIntegerSpinner(50, 1, 200, 50);
        HBox antsBox = createParameterRow(antsLabel, antsSpinner);
        
        // Q value parameter (pheromone deposit constant)
        Label qLabel = createLabel("Q:");
        qSpinner = createDoubleSpinner(500.0, 1.0, 2000.0, 50.0);
        HBox qBox = createParameterRow(qLabel, qSpinner);
        
        leftParams.getChildren().addAll(nodesBox, startBox, endBox, evapBox, antsBox, qBox);
        
        // Center section - Iterations and speed control
        VBox centerControls = new VBox(12);
        centerControls.setPadding(new Insets(5));
        centerControls.setAlignment(Pos.CENTER);
        
        Label statusLabel = createLabel("Status: Ready");
        statusLabel.setStyle("-fx-text-fill: " + TEXT_SECONDARY + ";");
        
        // Iterations parameter
        Label iterationsLabel = createLabel("Iterations:");
        iterationsSpinner = createIntegerSpinner(200, 1, 1000, 200);
        HBox iterationsBox = createParameterRow(iterationsLabel, iterationsSpinner);
        
        // Speed control slider
        Label speedLabel = createLabel("Speed:");
        speedSlider = new Slider(0, 100, 0);
        speedSlider.setPrefWidth(250);
        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(25);
        speedSlider.setStyle("-fx-control-inner-background: " + PANEL_BORDER + ";");
        
        centerControls.getChildren().addAll(statusLabel, iterationsBox, speedLabel, speedSlider);
        
        topPanel.getChildren().addAll(leftParams, centerControls);
        
        return topPanel;
    }
    
    /**
     * Creates the right panel with algorithm weights (alpha, beta) and control buttons.
     * @return VBox containing controls and statistics
     */
    private VBox createRightPanel() {
        VBox rightPanel = new VBox(20);
        rightPanel.setPadding(new Insets(20));
        rightPanel.setPrefWidth(280);
        rightPanel.setStyle("-fx-background-color: " + PANEL_DARK + "; " +
                           "-fx-border-color: " + PANEL_BORDER + "; " +
                           "-fx-border-width: 0 0 0 1;");
        
        // Algorithm weight parameters
        Label weightsTitle = createLabel("Algorithm Weights");
        weightsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        weightsTitle.setStyle("-fx-text-fill: " + TEXT_PRIMARY + ";");
        
        // Alpha parameter (pheromone importance)
        Label alphaLabel = createLabel("α (Pheromone):");
        alphaSpinner = createDoubleSpinner(1.0, 0.1, 5.0, 0.1);
        HBox alphaBox = createParameterRow(alphaLabel, alphaSpinner);
        
        // Beta parameter (heuristic importance)
        Label betaLabel = createLabel("β (Heuristic):");
        betaSpinner = createDoubleSpinner(3.0, 0.1, 10.0, 0.1);
        HBox betaBox = createParameterRow(betaLabel, betaSpinner);
        
        VBox weightsBox = new VBox(10);
        weightsBox.getChildren().addAll(weightsTitle, alphaBox, betaBox);
        
        // Control buttons section
        Label controlsTitle = createLabel("Controls");
        controlsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        controlsTitle.setStyle("-fx-text-fill: " + TEXT_PRIMARY + ";");
        
        regenerateButton = createButton("Regenerate", BUTTON_NEUTRAL);
        regenerateButton.setOnAction(e -> regenerateGraph());
        
        startButton = createButton("Start", BUTTON_SUCCESS);
        startButton.setOnAction(e -> startAlgorithm());
        
        stopButton = createButton("Stop", BUTTON_DANGER);
        stopButton.setOnAction(e -> stopAlgorithm());
        stopButton.setDisable(true);
        
        VBox controlsBox = new VBox(12);
        controlsBox.getChildren().addAll(controlsTitle, regenerateButton, startButton, stopButton);
        
        // Statistics panel
        VBox statsBox = new VBox(12);
        statsBox.setPadding(new Insets(15));
        statsBox.setStyle("-fx-background-color: " + BACKGROUND_DARK + "; " +
                         "-fx-border-color: " + PANEL_BORDER + "; " +
                         "-fx-border-width: 1; " +
                         "-fx-border-radius: 4;");
        
        Label statsTitle = createLabel("Statistics");
        statsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        statsTitle.setStyle("-fx-text-fill: " + TEXT_PRIMARY + ";");
        
        iterationLabel = createLabel("Iteration: 0 / 200");
        bestDistanceLabel = createLabel("Best Distance: --");
        
        statsBox.getChildren().addAll(statsTitle, iterationLabel, bestDistanceLabel);
        
        rightPanel.getChildren().addAll(weightsBox, controlsBox, statsBox);
        
        return rightPanel;
    }
    
    /**
     * Creates the left panel (currently minimal, can be extended for system info).
     * @return VBox for left side panel
     */
    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setPrefWidth(120);
        leftPanel.setStyle("-fx-background-color: " + PANEL_DARK + "; " +
                          "-fx-border-color: " + PANEL_BORDER + "; " +
                          "-fx-border-width: 0 1 0 0;");
        
        // Placeholder for system information
        Label info1 = createLabel("ACO");
        info1.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        info1.setStyle("-fx-text-fill: " + TEXT_SECONDARY + ";");
        
        Label info2 = createLabel("Path Finder");
        info2.setStyle("-fx-text-fill: " + TEXT_SECONDARY + ";");
        
        leftPanel.getChildren().addAll(info1, info2);
        
        return leftPanel;
    }
    
    /**
     * Creates the center panel containing the graph visualization canvas.
     * @return Pane containing the canvas
     */
    private Pane createCenterPanel() {
        StackPane centerPane = new StackPane();
        centerPane.setPadding(new Insets(15));
        centerPane.setStyle("-fx-background-color: " + BACKGROUND_DARK + ";");
        centerPane.getChildren().add(canvas);
        return centerPane;
    }
    
    /**
     * Creates a standardized label with consistent styling.
     * @param text The label text
     * @return Styled Label
     */
    private Label createLabel(String text) {
        Label label = new Label(text);
        label.setTextFill(Color.web(TEXT_PRIMARY));
        label.setFont(Font.font("Arial", 12));
        return label;
    }
    
    /**
     * Creates a horizontal row for parameter input with label and spinner.
     * @param label The parameter label
     * @param spinner The input spinner
     * @return HBox containing label and spinner
     */
    private HBox createParameterRow(Label label, Control spinner) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        label.setMinWidth(100);
        row.getChildren().addAll(label, spinner);
        return row;
    }
    
    /**
     * Creates an integer spinner with specified range and initial value.
     * @param defaultValue Default value (not used, kept for consistency)
     * @param min Minimum value
     * @param max Maximum value
     * @param initial Initial value
     * @return Configured Spinner for integers
     */
    private Spinner<Integer> createIntegerSpinner(int defaultValue, int min, int max, int initial) {
        SpinnerValueFactory.IntegerSpinnerValueFactory factory = 
            new SpinnerValueFactory.IntegerSpinnerValueFactory(min, max, initial);
        Spinner<Integer> spinner = new Spinner<>(factory);
        spinner.setPrefWidth(100);
        spinner.setStyle("-fx-background-color: " + PANEL_BORDER + "; " +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";");
        return spinner;
    }
    
    /**
     * Creates a double spinner with specified range and step size.
     * @param defaultValue Default value
     * @param min Minimum value
     * @param max Maximum value
     * @param step Step size for increment/decrement
     * @return Configured Spinner for doubles
     */
    private Spinner<Double> createDoubleSpinner(double defaultValue, double min, double max, double step) {
        SpinnerValueFactory.DoubleSpinnerValueFactory factory = 
            new SpinnerValueFactory.DoubleSpinnerValueFactory(min, max, defaultValue, step);
        Spinner<Double> spinner = new Spinner<>(factory);
        spinner.setPrefWidth(100);
        spinner.setStyle("-fx-background-color: " + PANEL_BORDER + "; " +
                        "-fx-text-fill: " + TEXT_PRIMARY + ";");
        return spinner;
    }
    
    /**
     * Creates a styled button with professional appearance.
     * @param text Button text
     * @param colorHex Hex color code for button background
     * @return Styled Button
     */
    private Button createButton(String text, String colorHex) {
        Button button = new Button(text);
        button.setPrefWidth(240);
        button.setPrefHeight(40);
        button.setStyle(
            "-fx-background-color: " + colorHex + "; " +
            "-fx-text-fill: " + TEXT_PRIMARY + "; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 13px; " +
            "-fx-background-radius: 4px; " +
            "-fx-border-radius: 4px; " +
            "-fx-cursor: hand;"
        );
        
        // Add hover effect
        button.setOnMouseEntered(e -> {
            if (!button.isDisable()) {
                button.setStyle(
                    "-fx-background-color: " + lightenColor(colorHex) + "; " +
                    "-fx-text-fill: " + TEXT_PRIMARY + "; " +
                    "-fx-font-weight: bold; " +
                    "-fx-font-size: 13px; " +
                    "-fx-background-radius: 4px; " +
                    "-fx-border-radius: 4px; " +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        button.setOnMouseExited(e -> {
            if (!button.isDisable()) {
                button.setStyle(
                    "-fx-background-color: " + colorHex + "; " +
                    "-fx-text-fill: " + TEXT_PRIMARY + "; " +
                    "-fx-font-weight: bold; " +
                    "-fx-font-size: 13px; " +
                    "-fx-background-radius: 4px; " +
                    "-fx-border-radius: 4px; " +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        return button;
    }
    
    /**
     * Lightens a hex color for hover effects.
     * @param colorHex Original hex color
     * @return Lightened hex color
     */
    private String lightenColor(String colorHex) {
        // Simple lightening by increasing RGB values
        if (colorHex.equals(BUTTON_SUCCESS)) return "#3a9a6d";
        if (colorHex.equals(BUTTON_DANGER)) return "#a04a4a";
        if (colorHex.equals(BUTTON_NEUTRAL)) return "#5a6578";
        return colorHex;
    }
    
    /**
     * Sets up the animation timer that drives the algorithm execution.
     * The timer runs iterations at a speed controlled by the speed slider.
     */
    private void setupAnimationTimer() {
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Only run if algorithm is active and not complete
                if (solver.isRunning() && !solver.isComplete()) {
                    // Calculate delay based on speed slider (0 = fastest, 100 = slowest)
                    long speed = (long)(100 - speedSlider.getValue());
                    if (speed == 0) speed = 1; // Minimum delay
                    
                    // Execute iteration if enough time has passed
                    if (now - lastUpdate > speed * 1_000_000) { // Convert to nanoseconds
                        solver.runIteration();
                        updateStatistics();
                        drawGraph();
                        lastUpdate = now;
                        
                        // Auto-stop when complete
                        if (solver.isComplete()) {
                            stopAlgorithm();
                        }
                    }
                }
            }
        };
        animationTimer.start();
    }
    
    /**
     * Updates the node spinners when the number of nodes changes.
     * Ensures start and end node values are within valid range.
     */
    private void updateNodeSpinners() {
        int numNodes = nodesSpinner.getValue();
        int maxNode = Math.max(0, numNodes - 1);
        
        // Update spinner ranges
        SpinnerValueFactory.IntegerSpinnerValueFactory startFactory = 
            (SpinnerValueFactory.IntegerSpinnerValueFactory) startNodeSpinner.getValueFactory();
        SpinnerValueFactory.IntegerSpinnerValueFactory endFactory = 
            (SpinnerValueFactory.IntegerSpinnerValueFactory) endNodeSpinner.getValueFactory();
        
        startFactory.setMax(maxNode);
        endFactory.setMax(maxNode);
        
        // Ensure current values are valid
        if (startNodeSpinner.getValue() > maxNode) {
            startNodeSpinner.getValueFactory().setValue(0);
        }
        if (endNodeSpinner.getValue() > maxNode) {
            endNodeSpinner.getValueFactory().setValue(maxNode);
        }
        
        // Ensure start != end
        if (startNodeSpinner.getValue() == endNodeSpinner.getValue() && numNodes > 1) {
            if (endNodeSpinner.getValue() == 0) {
                endNodeSpinner.getValueFactory().setValue(1);
            } else {
                startNodeSpinner.getValueFactory().setValue(0);
            }
        }
    }
    
    /**
     * Regenerates the graph with a new random node configuration.
     * Stops any running algorithm and resets the solver.
     */
    private void regenerateGraph() {
        stopAlgorithm();
        int numNodes = nodesSpinner.getValue();
        graph = new Graph(numNodes, canvas.getWidth(), canvas.getHeight());
        solver.setGraph(graph);
        updateNodeSpinners();
        solver.setStartEndNodes(startNodeSpinner.getValue(), endNodeSpinner.getValue());
        solver.reset();
        drawGraph();
        updateStatistics();
    }
    
    /**
     * Starts the ACO algorithm execution.
     * Updates solver parameters from UI controls and begins iteration.
     */
    private void startAlgorithm() {
        if (solver.isRunning()) {
            return; // Already running
        }
        
        // Ensure start and end nodes are different
        int startNode = startNodeSpinner.getValue();
        int endNode = endNodeSpinner.getValue();
        if (startNode == endNode) {
            // Auto-adjust if same
            if (endNode > 0) {
                startNode = 0;
                startNodeSpinner.getValueFactory().setValue(0);
            } else {
                endNode = graph.getNumNodes() - 1;
                endNodeSpinner.getValueFactory().setValue(endNode);
            }
        }
        
        // Update solver with current parameter values from UI
        solver.updateParameters(
            antsSpinner.getValue(),
            evaporationSpinner.getValue(),
            alphaSpinner.getValue(),
            betaSpinner.getValue(),
            qSpinner.getValue(),
            iterationsSpinner.getValue()
        );
        
        // Set start and end nodes
        solver.setStartEndNodes(startNode, endNode);
        
        // Reset and start
        solver.reset();
        solver.setRunning(true);
        startButton.setDisable(true);
        stopButton.setDisable(false);
    }
    
    /**
     * Stops the ACO algorithm execution.
     */
    private void stopAlgorithm() {
        solver.setRunning(false);
        startButton.setDisable(false);
        stopButton.setDisable(true);
    }
    
    /**
     * Updates the statistics display with current algorithm state.
     */
    private void updateStatistics() {
        int current = solver.getCurrentIteration();
        int max = iterationsSpinner.getValue();
        double bestDist = solver.getBestDistance();
        
        // Update iteration counter
        iterationLabel.setText(String.format("Iteration: %d / %d", current, max));
        
        // Update best distance (only if a valid solution exists)
        if (bestDist < Double.MAX_VALUE) {
            bestDistanceLabel.setText(String.format("Best Distance: %.2f", bestDist));
        } else {
            bestDistanceLabel.setText("Best Distance: --");
        }
    }
    
    /**
     * Draws the graph visualization on the canvas.
     * Shows all edges in a subtle color and highlights the best path found.
     * Displays node indices and highlights start/end nodes.
     */
    private void drawGraph() {
        // Clear canvas with dark background
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.web(BACKGROUND_DARK));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        
        List<Node> nodes = graph.getNodes();
        List<Integer> bestPath = solver.getBestPath();
        int startNode = solver.getStartNode();
        int endNode = solver.getEndNode();
        
        // Draw all possible edges in subtle gray
        gc.setStroke(Color.web("#3a3a3a"));
        gc.setLineWidth(0.5);
        for (int i = 0; i < nodes.size(); i++) {
            for (int j = i + 1; j < nodes.size(); j++) {
                Node node1 = nodes.get(i);
                Node node2 = nodes.get(j);
                gc.strokeLine(node1.getX(), node1.getY(), node2.getX(), node2.getY());
            }
        }
        
        // Draw best path in accent color (if solution exists)
        if (!bestPath.isEmpty()) {
            gc.setStroke(Color.web(ACCENT_PRIMARY));
            gc.setLineWidth(3.5);
            for (int i = 0; i < bestPath.size() - 1; i++) {
                Node node1 = nodes.get(bestPath.get(i));
                Node node2 = nodes.get(bestPath.get(i + 1));
                gc.strokeLine(node1.getX(), node1.getY(), node2.getX(), node2.getY());
            }
        }
        
        // Draw nodes with indices
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        for (int i = 0; i < nodes.size(); i++) {
            Node node = nodes.get(i);
            double x = node.getX();
            double y = node.getY();
            
            // Choose color based on node type
            if (i == startNode) {
                // Start node - green
                gc.setFill(Color.web("#2d8659"));
                gc.fillOval(x - 8, y - 8, 16, 16);
            } else if (i == endNode) {
                // End node - red
                gc.setFill(Color.web("#8b3a3a"));
                gc.fillOval(x - 8, y - 8, 16, 16);
            } else {
                // Regular node - white/gray
                gc.setFill(Color.web(TEXT_PRIMARY));
                gc.fillOval(x - 6, y - 6, 12, 12);
            }
            
            // Draw node index text (white for visibility)
            gc.setFill(Color.WHITE);
            String indexText = String.valueOf(i);
            // Center text on node
            double textWidth = gc.getFont().getSize() * indexText.length() * 0.6;
            double textX = x - textWidth / 2;
            double textY = y + gc.getFont().getSize() / 3;
            gc.fillText(indexText, textX, textY);
        }
    }
    
    /**
     * Returns the root pane for the application scene.
     * @return BorderPane root container
     */
    public BorderPane getRoot() {
        return root;
    }
}
