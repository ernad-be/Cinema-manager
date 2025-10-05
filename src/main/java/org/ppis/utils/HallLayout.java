package org.ppis.utils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class HallLayout extends ScrollPane {
    private VBox mainLayout;
    private GridPane seatsGrid;
    private Set<Integer> usedSeats = new HashSet<>();
    private Consumer<Integer> onSeatClicked; 

    // Configuration constants
    private static final int SEATS_PER_ROW = 10;
    private static final double BUTTON_SIZE = 50;

    public HallLayout(int numSeats) {
        mainLayout = new VBox();
        mainLayout.setPadding(new Insets(10));
        mainLayout.setAlignment(Pos.TOP_CENTER);

        initializeLayout(numSeats);

        this.setContent(mainLayout);
        this.setFitToWidth(true);
    }

    /** Only called from constructor, not overridable */
    private void initializeLayout(int numSeats) {
        mainLayout.getChildren().clear();

        seatsGrid = new GridPane();
        seatsGrid.setHgap(10);
        seatsGrid.setVgap(10);
        seatsGrid.setMaxSize(SEATS_PER_ROW * (BUTTON_SIZE + 10) + 20, SEATS_PER_ROW * (BUTTON_SIZE + 10) + 20);

        // Fill grid with seat buttons
        for (int i = 0; i < numSeats; i++) {
            int seatNumber = i;
            int row = i / SEATS_PER_ROW;
            int col = i % SEATS_PER_ROW;

            Button seatButton = new Button(String.valueOf(i + 1));
            seatButton.setPrefSize(BUTTON_SIZE, BUTTON_SIZE);

            seatButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");

            seatButton.setOnAction(e -> {
                if (onSeatClicked != null)
                    onSeatClicked.accept(seatNumber + 1);
            });

            seatsGrid.add(seatButton, col, row);
        }

        mainLayout.getChildren().add(seatsGrid);

    }

    /** Can be called after construction to update the layout */
    public void populateLayout(int numSeats) {
        initializeLayout(numSeats);
    }

    /** Mark used seats visually */
    public void setUsedSeats(List<Integer> usedSeatList) {
        usedSeats.clear();
        usedSeats.addAll(usedSeatList);

        seatsGrid.getChildren().forEach(node -> {
            if (node instanceof Button button) {
                int seatNum = Integer.parseInt(button.getText());
                if (usedSeats.contains(seatNum)) {
                    button.setStyle("-fx-background-color: #B22222; -fx-text-fill: white;"); // red for taken
                    button.setDisable(true);
                } else {
                    button.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"); // green for free
                    button.setDisable(false);
                }
            }
        });
    }

     public void setOnSeatClicked(Consumer<Integer> handler) {
        this.onSeatClicked = handler;
    }
}
