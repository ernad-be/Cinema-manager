package org.ppis.utils;

import java.time.LocalDate;
import java.time.LocalTime;

import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;

public class TimePicker extends HBox {
    private final ComboBox<Integer> hourBox;
    private final ComboBox<Integer> minuteBox;

    public TimePicker() {
        setSpacing(5);

        hourBox = new ComboBox<>(FXCollections.observableArrayList());
        minuteBox = new ComboBox<>(FXCollections.observableArrayList());

        // Fill hours and minutes
        for (int h = 0; h < 24; h++) hourBox.getItems().add(h);
        for (int m = 0; m < 60; m += 5) minuteBox.getItems().add(m); // steps of 5 min

        hourBox.setPrefWidth(70);
        minuteBox.setPrefWidth(70);

        getChildren().addAll(hourBox, new Text(":"), minuteBox);

        // Set to current time by default
        LocalTime now = LocalTime.now();
        hourBox.setValue(now.getHour());
        minuteBox.setValue((now.getMinute() / 5) * 5);
    }

    public LocalTime getTime() {
        return LocalTime.of(hourBox.getValue(), minuteBox.getValue());
    }

    public void setLowerLimit(LocalTime time) {
        // Disable past hours
        hourBox.getItems().removeIf(h -> h < time.getHour());

        // If current hour selected, disable past minutes
        hourBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            minuteBox.getItems().clear();
            for (int m = 0; m < 60; m += 5) {
                if (newVal.equals(time.getHour()) && m < time.getMinute()) continue;
                minuteBox.getItems().add(m);
            }
        });
    }
}

