package com.example.groupassignment.view;

import com.example.groupassignment.model.Movie;
import com.example.groupassignment.util.Theme;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ObservableDoubleValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class MovieCardView extends StackPane {
    public static final double TEXT_HEIGHT = 60;
    private static final double SCALE_GAIN = 0.075;

    private final Movie movie;
    private final DoubleProperty hover = new SimpleDoubleProperty();
    private final DropShadow glow = new DropShadow();
    private Timeline hoverAnim;

    private final VBox cardBox = new VBox();
    private final StackPane thumbWrap = new StackPane();
    private final StackPane thumbBox = new StackPane();
    private final Region shade = new Region();
    private final Rectangle ring = new Rectangle();
    private final HBox info = new HBox(8);
    private final StackPane badge = new StackPane();
    private final VBox perforations = new VBox(7);
    private final Pane shinePane = new Pane();
    private final Rectangle shine = new Rectangle(54, 10);
    private final Label title = new Label();
    private final Label rankLabel = new Label();

    public MovieCardView(Movie movie, ObservableDoubleValue cardWidth, MovieActionListener listener, boolean isPortrait) {
        this.movie = movie;

        DoubleProperty w = new SimpleDoubleProperty();
        w.bind(cardWidth);
        prefWidthProperty().bind(w);
        minWidthProperty().bind(w);
        maxWidthProperty().bind(w);

        thumbBox.prefWidthProperty().bind(w);
        thumbBox.minWidthProperty().bind(w);
        thumbBox.maxWidthProperty().bind(w);

        double aspect = isPortrait ? (3.0 / 2.0) : (9.0 / 16.0);
        thumbBox.prefHeightProperty().bind(w.multiply(aspect));
        thumbBox.minHeightProperty().bind(w.multiply(aspect));
        thumbBox.maxHeightProperty().bind(w.multiply(aspect));

        rankLabel.setFont(Theme.display(180));
        rankLabel.setTextFill(Color.web("#F8F2EF", 0.08));
        rankLabel.setStyle("-fx-stroke: rgba(248, 242, 239, 0.15); -fx-stroke-width: 4px;");
        StackPane.setAlignment(rankLabel, Pos.CENTER_LEFT);
        StackPane.setMargin(rankLabel, new Insets(0, 0, 15, -35));

        ThumbnailView picture = new ThumbnailView(movie, ThumbnailLoader.Quality.CARD);

        shade.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(22, 15, 18, 0.05)),
                        new Stop(0.55, Color.rgb(33, 19, 23, 0.55)),
                        new Stop(1, Color.rgb(33, 19, 23, 0.96))),
                CornerRadii.EMPTY, Insets.EMPTY)));
        shade.setMouseTransparent(true);

        perforations.setAlignment(Pos.CENTER_LEFT);
        perforations.setPadding(new Insets(0, 0, 0, 6));
        perforations.setMaxWidth(14);
        perforations.setMouseTransparent(true);
        for (int i = 0; i < 6; i++) {
            Rectangle hole = new Rectangle(6, 9, Color.rgb(255, 213, 161, 0.72));
            hole.setArcWidth(3);
            hole.setArcHeight(3);
            perforations.getChildren().add(hole);
        }
        StackPane.setAlignment(perforations, Pos.CENTER_LEFT);

        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(Theme.GOLD);
        ring.setStrokeWidth(3.2);
        ring.setArcWidth(20);
        ring.setArcHeight(20);
        ring.widthProperty().bind(thumbBox.widthProperty());
        ring.heightProperty().bind(thumbBox.heightProperty());
        ring.setMouseTransparent(true);

        Circle disc = new Circle(21, Color.rgb(240, 182, 79, 0.94));
        disc.setStroke(Color.rgb(255, 255, 255, 0.88));
        disc.setStrokeWidth(1.5);
        badge.getChildren().addAll(disc, new Theme.Icon(Theme.Icon.PLAY, 24, Color.web("#17110F")));
        badge.setMaxSize(42, 42);
        badge.setMouseTransparent(true);

        Label rating = new Label(movie.getRating());
        rating.setFont(Theme.ui(FontWeight.EXTRA_BOLD, 10.5));
        rating.setTextFill(Theme.WHITE);
        rating.setPadding(new Insets(1, 5, 1, 5));
        rating.setBorder(new Border(new BorderStroke(Color.rgb(255, 213, 161, 0.7), BorderStrokeStyle.SOLID,
                new CornerRadii(3), new BorderWidths(1))));
        Label runtime = new Label(movie.getRuntimeText());
        runtime.setFont(Theme.ui(FontWeight.SEMI_BOLD, 11.5));
        runtime.setTextFill(Theme.WHITE);
        info.getChildren().addAll(rating, runtime);
        info.setAlignment(Pos.CENTER_LEFT);
        info.setPadding(new Insets(0, 0, 9, 12));
        info.setMaxHeight(Region.USE_PREF_SIZE);
        info.setMouseTransparent(true);
        StackPane.setAlignment(info, Pos.BOTTOM_LEFT);

        shine.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 213, 161, 0)),
                new Stop(0.5, Color.rgb(255, 213, 161, 0.32)),
                new Stop(1, Color.rgb(255, 213, 161, 0))));
        shine.setRotate(18);
        shine.heightProperty().bind(thumbBox.heightProperty().multiply(1.9));
        shine.layoutYProperty().bind(thumbBox.heightProperty().multiply(-0.45));
        shine.setX(-90);
        shinePane.getChildren().add(shine);
        shinePane.setMouseTransparent(true);

        thumbBox.getChildren().addAll(picture, shade, perforations, shinePane, info, badge, ring);
        Rectangle clip = new Rectangle();
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        clip.widthProperty().bind(thumbBox.widthProperty());
        clip.heightProperty().bind(thumbBox.heightProperty());
        thumbBox.setClip(clip);
        thumbWrap.getChildren().add(thumbBox);

        // EXACT MATCH TO SERVIA: Title on top, Year • ★ Rating on bottom
        title.setText(movie.getTitle());
        title.setFont(Theme.ui(FontWeight.BOLD, 14));
        title.setTextFill(Theme.WHITE);
        title.setMaxWidth(Double.MAX_VALUE);

        Label metaYear = new Label(movie.getYear() + "  \u2022  ");
        metaYear.setFont(Theme.ui(FontWeight.NORMAL, 12));
        metaYear.setTextFill(Theme.MUTED);

        Label metaStar = new Label("\u2605 " + movie.getRating()); // ★
        metaStar.setFont(Theme.ui(FontWeight.BOLD, 12));
        metaStar.setTextFill(Theme.GOLD);

        HBox metaRow = new HBox(2, metaYear, metaStar);
        metaRow.setAlignment(Pos.CENTER_LEFT);

        VBox text = new VBox(4, title, metaRow);
        text.setPadding(new Insets(12, 2, 0, 2));
        text.setMinHeight(TEXT_HEIGHT);
        text.setPrefHeight(TEXT_HEIGHT);
        text.setMaxHeight(TEXT_HEIGHT);

        cardBox.getChildren().addAll(thumbWrap, text);
        cardBox.setAlignment(Pos.CENTER);

        StackPane.setAlignment(cardBox, Pos.CENTER_RIGHT);
        StackPane.setMargin(cardBox, new Insets(0, 0, 0, 32));

        getChildren().addAll(rankLabel, cardBox);

        glow.setColor(Color.rgb(240, 182, 79, 0));
        glow.setRadius(0);
        glow.setSpread(0.12);

        setCursor(Cursor.HAND);
        hover.addListener((o, a, b) -> apply(b.doubleValue()));
        apply(0);

        setOnMouseEntered(e -> {
            UiEvent.fire(this, UiEvent.HOVER);
            setViewOrder(-10);
            thumbWrap.setEffect(glow);
            animateTo(1);
            sweepShine();
        });
        setOnMouseExited(e -> animateTo(0));
        setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                setScaleX(1 + SCALE_GAIN * 0.6);
                setScaleY(1 + SCALE_GAIN * 0.6);
            }
        });
        setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && !e.isConsumed()) {
                UiEvent.fire(this, UiEvent.CLICK);
                listener.onMovieSelected(movie);
            }
        });
    }

    public void updateRank(int rank) {
        rankLabel.setText(String.valueOf(rank));
    }

    public Movie getMovie() { return movie; }

    private void animateTo(double target) {
        if (hoverAnim != null) hoverAnim.stop();
        hoverAnim = new Timeline(new KeyFrame(Duration.millis(230),
                new KeyValue(hover, target, Interpolator.EASE_BOTH)));
        if (target == 0) {
            hoverAnim.setOnFinished(e -> {
                setViewOrder(0);
                thumbWrap.setEffect(null);
            });
        }
        hoverAnim.play();
    }

    private void sweepShine() {
        shine.setX(-90);
        Timeline sweep = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(shine.xProperty(), -90)),
                new KeyFrame(Duration.millis(650),
                        new KeyValue(shine.xProperty(), thumbBox.getWidth() + 60, Interpolator.EASE_BOTH)));
        sweep.play();
    }

    private void apply(double h) {
        setScaleX(1 + SCALE_GAIN * h);
        setScaleY(1 + SCALE_GAIN * h);
        shade.setOpacity(0.65 + 0.35 * h);
        ring.setOpacity(h);
        info.setOpacity(h);
        info.setTranslateY(10 * (1 - h));
        badge.setOpacity(h);
        badge.setScaleX(0.55 + 0.45 * h);
        badge.setScaleY(0.55 + 0.45 * h);
        perforations.setOpacity(0.9 * h);
        glow.setRadius(36 * h);
        glow.setColor(Color.rgb(240, 182, 79, 0.55 * h));
        title.setTextFill(Theme.WHITE.interpolate(Theme.GOLD_LIGHT, h));
        rankLabel.setTextFill(Color.web("#F8F2EF", 0.08 + 0.1 * h));
    }
}