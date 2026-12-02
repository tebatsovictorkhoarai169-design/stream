package com.example.groupassignment.view;

import com.example.groupassignment.model.Movie;
import com.example.groupassignment.util.Icon;
import com.example.groupassignment.util.Theme;
import javafx.animation.*;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Big featured banner: slow-zooming backdrop under a warm spotlight, gold badge, diamond page dots.
 * Features a typewriter effect for the synopsis, which auto-slides to the next movie when done.
 */
public class HeroBanner extends StackPane {
    private final List<Movie> featured;
    private final StackPane backdrops = new StackPane();
    private final Label tag = new Label("\u25C6  NOW SHOWING");
    private final Label genre = new Label();
    private final Label title = new Label();
    private final Label meta = new Label();
    private final Label synopsis = new Label();
    private final VBox content = new VBox(14);
    private final HBox dots = new HBox(10);

    private Movie current;
    private ScaleTransition currentZoom;
    private Timeline typewriter;
    private PauseTransition autoAdvance;
    private Consumer<Movie> onPlay = m -> { };
    private Runnable onExplore = () -> { };
    private IntConsumer onSelect = i -> { };

    public HeroBanner(List<Movie> featured) {
        this.featured = featured;

        // Height configuration
        prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> Math.max(420, Math.min(580, getWidth() * 0.40)), widthProperty()));
        minHeightProperty().bind(prefHeightProperty());
        maxHeightProperty().bind(prefHeightProperty());

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
        setAlignment(Pos.BOTTOM_LEFT);

        // Gradient overlay for text readability at the bottom
        Region leftShade = new Region();
        leftShade.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(33, 19, 23, 0.96)),
                        new Stop(0.45, Color.rgb(33, 19, 23, 0.62)),
                        new Stop(1, Color.rgb(33, 19, 23, 0.05))),
                CornerRadii.EMPTY, Insets.EMPTY)));

        Region bottomShade = new Region();
        bottomShade.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0.55, Color.rgb(33, 19, 23, 0)),
                        new Stop(1, Color.rgb(33, 19, 23, 1))),
                CornerRadii.EMPTY, Insets.EMPTY)));

        leftShade.setMouseTransparent(true);
        bottomShade.setMouseTransparent(true);

        // Badge
        tag.setFont(Theme.ui(FontWeight.EXTRA_BOLD, 11));
        tag.setTextFill(Color.web("#17110F"));
        tag.setPadding(new Insets(5, 12, 5, 12));
        tag.setBackground(new Background(new BackgroundFill(
                Theme.ribbonHorizontal(), new CornerRadii(10), Insets.EMPTY)));
        genre.setFont(Theme.ui(FontWeight.BOLD, 13));
        genre.setTextFill(Theme.GOLD_LIGHT);
        HBox tagRow = new HBox(12, tag, genre);
        tagRow.setAlignment(Pos.CENTER_LEFT);

        // Text
        title.setFont(Theme.display(54));
        title.setTextFill(Theme.WHITE);
        title.setWrapText(true);
        title.setMaxWidth(640);
        title.setEffect(new DropShadow(20, Color.rgb(0, 0, 0, 0.75)));
        Theme.slant(title);

        meta.setFont(Theme.ui(FontWeight.BOLD, 14));
        meta.setTextFill(Theme.GOLD_LIGHT);

        synopsis.setFont(Theme.ui(FontWeight.NORMAL, 15.5));
        synopsis.setTextFill(Color.rgb(248, 242, 239, 0.92));
        synopsis.setWrapText(true);
        synopsis.setMaxWidth(560);
        synopsis.setLineSpacing(2);
        synopsis.setMinHeight(50); // Reserve space so layout doesn't jump

        // Buttons
        CustomButton play = new CustomButton("PLAY TRAILER", Icon.PLAY, CustomButton.Kind.PRIMARY);
        play.setOnAction(() -> {
            if (current != null) {
                onPlay.accept(current);
            }
        });
        CustomButton explore = new CustomButton("EXPLORE", Icon.COMPASS, CustomButton.Kind.GHOST);
        explore.setOnAction(() -> onExplore.run());
        HBox buttons = new HBox(14, play, explore);
        buttons.setPadding(new Insets(8, 0, 0, 0));

        content.getChildren().addAll(tagRow, title, meta, synopsis, buttons);
        content.setMaxWidth(680);
        content.setPadding(new Insets(0, 0, 58, Theme.MARGIN));
        content.setMaxHeight(Region.USE_PREF_SIZE);

        dots.setAlignment(Pos.CENTER_RIGHT);
        dots.setPadding(new Insets(0, Theme.MARGIN, 30, 0));
        dots.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(dots, Pos.BOTTOM_RIGHT);
        StackPane.setAlignment(content, Pos.BOTTOM_LEFT);

        getChildren().addAll(backdrops, leftShade, bottomShade, content, dots);
        buildDots(0);
    }

    public void setOnPlay(Consumer<Movie> c) {
        onPlay = c;
    }

    public void setOnExplore(Runnable r) {
        onExplore = r;
    }

    public void setOnSelect(IntConsumer c) {
        onSelect = c;
    }

    public void show(int index, boolean animate) {
        if (typewriter != null) typewriter.stop();
        if (autoAdvance != null) autoAdvance.stop();

        Movie movie = featured.get(index);
        current = movie;
        ThumbnailView next = new ThumbnailView(movie, ThumbnailLoader.Quality.BACKDROP);
        next.setOpacity(animate ? 0 : 1);
        backdrops.getChildren().add(next);

        if (currentZoom != null) {
            currentZoom.stop();
        }
        currentZoom = new ScaleTransition(Duration.seconds(14), next);
        currentZoom.setFromX(1);
        currentZoom.setFromY(1);
        currentZoom.setToX(1.09);
        currentZoom.setToY(1.09);
        currentZoom.setInterpolator(Interpolator.LINEAR);
        currentZoom.play();

        if (animate) {
            FadeTransition in = new FadeTransition(Duration.millis(700), next);
            in.setToValue(1);
            in.setOnFinished(e -> {
                while (backdrops.getChildren().size() > 1) {
                    backdrops.getChildren().remove(0);
                }
            });
            in.play();
            FadeTransition textOut = new FadeTransition(Duration.millis(200), content);
            textOut.setToValue(0);
            textOut.setOnFinished(e -> {
                fillText(movie);
                FadeTransition textIn = new FadeTransition(Duration.millis(380), content);
                textIn.setToValue(1);
                textIn.play();
            });
            textOut.play();
        } else {
            fillText(movie);
        }
        buildDots(index);
    }

    private void fillText(Movie m) {
        genre.setText(m.getCategory().toUpperCase());
        title.setText(m.getTitle().toUpperCase());
        title.setFont(Theme.display(m.getTitle().length() > 22 ? 40 : 54));
        meta.setText(m.getMetaLine());

        // --- Typewriter Effect ---
        synopsis.setText("");
        String fullText = m.getSynopsis();

        typewriter = new Timeline();
        typewriter.setCycleCount(1);

        KeyFrame kf = new KeyFrame(Duration.millis(30), e -> {
            int len = synopsis.getText().length();
            if (len < fullText.length()) {
                synopsis.setText(fullText.substring(0, len + 1));
            }
        });
        typewriter.getKeyFrames().add(kf);
        typewriter.setCycleCount(fullText.length());

        // Auto-advance after typing
        typewriter.setOnFinished(e -> {
            autoAdvance = new PauseTransition(Duration.seconds(5));
            autoAdvance.setOnFinished(event -> {
                int nextIndex = (featured.indexOf(current) + 1) % featured.size();
                onSelect.accept(nextIndex);
            });
            autoAdvance.play();
        });

        typewriter.play();
    }

    private void buildDots(int active) {
        dots.getChildren().clear();
        for (int i = 0; i < featured.size(); i++) {
            final int idx = i;
            boolean on = i == active;
            Rectangle d = new Rectangle(on ? 10 : 8, on ? 10 : 8);
            d.setArcWidth(on ? 3 : 8);
            d.setArcHeight(on ? 3 : 8);
            d.setRotate(on ? 45 : 0);
            d.setFill(on ? Theme.GOLD : Color.rgb(248, 242, 239, 0.32));
            d.setCursor(Cursor.HAND);
            d.setOnMouseEntered(e -> UiEvent.fire(d, UiEvent.HOVER));
            d.setOnMouseClicked(e -> {
                UiEvent.fire(d, UiEvent.CLICK);
                onSelect.accept(idx);
            });
            dots.getChildren().add(d);
        }
    }
}