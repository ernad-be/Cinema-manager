package org.ppis.utils;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.ppis.controllers.MovieDetailsController;
import org.ppis.dao.MovieDAO;
import org.ppis.models.Movie;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

public class MovieCarousel extends ScrollPane {

    private final HBox moviesRow;
    private MovieDAO movieDAO;

    public MovieCarousel() {
        moviesRow = new HBox(20);
        moviesRow.setAlignment(Pos.CENTER_LEFT);
        moviesRow.setStyle("-fx-padding: 10;");
        setContent(moviesRow);

        setHbarPolicy(ScrollBarPolicy.AS_NEEDED);
        setVbarPolicy(ScrollBarPolicy.NEVER);
        setFitToHeight(true);

        // Horizontal scrolling via mouse wheel
        addEventFilter(ScrollEvent.SCROLL, event -> {
            if (event.getDeltaY() != 0) {
                double delta = event.getDeltaY() > 0 ? -0.1 : 0.1;
                setHvalue(Math.min(Math.max(getHvalue() + delta, 0), 1));
                event.consume();
            }
        });

        movieDAO = new MovieDAO();
    }

    public void loadMovies(List<Movie> movies, String posterFolderPath) {
        moviesRow.getChildren().clear();

        for (Movie movie : movies) {
            StackPane card = createMovieCard(movie, posterFolderPath);
            moviesRow.getChildren().add(card);
        }
    }

    private StackPane createMovieCard(Movie movie, String posterFolderPath) {
        StackPane stack = new StackPane();
        stack.setPrefWidth(120);

        VBox content = new VBox(5);
        content.setAlignment(Pos.CENTER);

        // Poster
        File posterFile = movie.getPosterFile(posterFolderPath);
        ImageView poster = new ImageView();
        if (posterFile != null && posterFile.exists()) {
            poster.setImage(new Image(posterFile.toURI().toString()));
        }
        poster.setFitWidth(120);
        poster.setFitHeight(180);
        //poster.setPreserveRatio(true);

        // Title
        Label title = new Label(movie.getTitle());
        title.setWrapText(true);
        title.setTextAlignment(TextAlignment.CENTER);
        title.setMaxWidth(120);

        content.getChildren().addAll(poster, title);

        // Hover overlay
        VBox overlay = new VBox(5);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-padding: 5;");
        overlay.setPrefSize(120, 180);
        overlay.setVisible(false);

        Label year = new Label("Year: " + movie.getReleaseYear());
        year.setTextFill(Color.WHITE);
        Label duration = new Label("Duration: " + movie.getDuration() + " min");
        duration.setTextFill(Color.WHITE);
        Button details = new Button("Details");
        details.setOnAction(e -> openMovieDetails(movie));

        overlay.getChildren().addAll(year, duration, details);

        stack.getChildren().addAll(content, overlay);

        // Show overlay on hover
        stack.setOnMouseEntered(e -> overlay.setVisible(true));
        stack.setOnMouseExited(e -> overlay.setVisible(false));

        return stack;
    }

    private void openMovieDetails(Movie movie) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/ppis/widgets/movieDetails.fxml"));
            DialogPane pane = loader.load();

            MovieDetailsController controller = loader.getController();
            controller.setMovie(movie);

            Dialog<Movie> dialog = new Dialog<>();
            dialog.setDialogPane(pane);
            dialog.setTitle("Movie Details");

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton != null && dialogButton.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                    return controller.getMovie();
                }
                return null;
            });
        
            // Now show and get the result
            Optional<Movie> result = dialog.showAndWait();
        
            // Process the result
            result.ifPresent(updatedMovie -> {
                System.out.println("Movie saved: " + updatedMovie.getTitle());
                movieDAO.updateMovie(movie);
                movieDAO.setActors(movie.getId(), movie.getActors());
            });
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void scrollLeft() {
        setHvalue(Math.max(getHvalue() - 0.2, 0));
    }

    public void scrollRight() {
        setHvalue(Math.min(getHvalue() + 0.2, 1));
    }
}

