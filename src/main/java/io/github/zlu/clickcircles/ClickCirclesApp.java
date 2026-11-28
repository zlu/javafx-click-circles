package io.github.zlu.clickcircles;

import javafx.application.Application;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

/**
 * Click empty pane to add a circle. Click a circle to select it.
 * Grow scales every circle via a shared DoubleProperty bind.
 * Clear unbinds then removes children. Status listens to getChildren().
 */
public class ClickCirclesApp extends Application {

    private static final Color FILL_NORMAL = Color.web("#3b82f6", 0.7);
    private static final Color FILL_SELECTED = Color.web("#f97316", 0.85);
    private static final Color STROKE_SELECTED = Color.web("#c2410c");
    private static final double GROW_FACTOR = 1.25;
    private static final double INITIAL_RADIUS = 20;

    private final DoubleProperty radius = new SimpleDoubleProperty(INITIAL_RADIUS);
    private final ObjectProperty<Circle> selected = new SimpleObjectProperty<>();

    private Pane drawing;
    private Label status;

    @Override
    public void start(Stage stage) {
        drawing = new Pane();
        drawing.setPrefSize(640, 400);
        drawing.setStyle("-fx-background-color: #f8fafc;");

        Button grow = new Button("Grow");
        Button clear = new Button("Clear");
        status = new Label();
        updateStatus();

        grow.setOnAction(e -> radius.set(radius.get() * GROW_FACTOR));
        clear.setOnAction(e -> clearCircles());

        drawing.addEventFilter(MouseEvent.MOUSE_CLICKED, this::onDrawingClicked);

        drawing.getChildren().addListener((ListChangeListener<Node>) change -> updateStatus());

        selected.addListener((obs, prev, next) -> {
            if (prev != null) {
                styleNormal(prev);
            }
            if (next != null) {
                styleSelected(next);
            }
        });

        HBox top = new HBox(8, grow, clear, status);
        top.setPadding(new Insets(8));
        top.setStyle("-fx-alignment: center-left;");

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(drawing);

        stage.setTitle("Click circles");
        stage.setScene(new Scene(root));
        stage.show();
    }

    /**
     * Filter on the pane so we see every click in the drawing area.
     * Target is the circle when the pointer is over one; otherwise the pane.
     */
    private void onDrawingClicked(MouseEvent e) {
        if (e.getTarget() instanceof Circle c && drawing.getChildren().contains(c)) {
            selected.set(c);
            e.consume();
            return;
        }
        Circle c = new Circle(e.getX(), e.getY(), radius.get());
        c.setFill(FILL_NORMAL);
        c.setStrokeWidth(2);
        c.setStroke(Color.TRANSPARENT);
        c.radiusProperty().bind(radius);
        drawing.getChildren().add(c);
        selected.set(c);
    }

    private void clearCircles() {
        selected.set(null);
        for (Node n : drawing.getChildren()) {
            if (n instanceof Circle c) {
                c.radiusProperty().unbind();
            }
        }
        drawing.getChildren().clear();
        radius.set(INITIAL_RADIUS);
    }

    private void updateStatus() {
        long circles = drawing.getChildren().stream().filter(n -> n instanceof Circle).count();
        status.setText(circles + (circles == 1 ? " circle" : " circles"));
    }

    private static void styleNormal(Circle c) {
        c.setFill(FILL_NORMAL);
        c.setStroke(Color.TRANSPARENT);
    }

    private static void styleSelected(Circle c) {
        c.setFill(FILL_SELECTED);
        c.setStroke(STROKE_SELECTED);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
