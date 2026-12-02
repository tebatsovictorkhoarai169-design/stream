package com.example.groupassignment.view;

import com.example.groupassignment.model.Movie;
import com.example.groupassignment.util.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.function.Consumer;

/** Compact "up next" card in the player sidebar: thumbnail on top, centered text below. */
final class RelatedItemView extends VBox {
    RelatedItemView(Movie movie, Consumer<Movie> onSelect) {
        super(8);
        setAlignment(Pos.TOP_CENTER); // Center everything inside this VBox
        setPadding(new Insets(8));
        setCursor(Cursor.HAND);
        setMaxWidth(290);

        ThumbnailView thumb = new ThumbnailView(movie, ThumbnailLoader.Quality.CARD);
        thumb.setMinSize(274, 154);
        thumb.setPrefSize(274, 154);
        thumb.setMaxSize(274, 154);
        Rectangle clip = new Rectangle(274, 154);
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        thumb.setClip(clip);

        Label title = new Label(movie.getTitle());
        title.setFont(Theme.ui(FontWeight.BOLD, 13.5));
        title.setTextFill(Theme.WHITE);
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER); // Center text if it wraps
        title.setTextAlignment(TextAlignment.CENTER);

        Label meta = new Label(movie.getYear() + "  \u2022  " + movie.getRuntimeText());
        meta.setFont(Theme.ui(FontWeight.NORMAL, 12));
        meta.setTextFill(Theme.MUTED);

        VBox text = new VBox(3, title, meta);
        text.setAlignment(Pos.CENTER); // Center the text block
        text.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(thumb, text);

        paint(false);
        setOnMouseEntered(e -> {
            UiEvent.fire(this, UiEvent.HOVER);
            paint(true);
        });
        setOnMouseExited(e -> paint(false));
        setOnMouseClicked(e -> {
            UiEvent.fire(this, UiEvent.CLICK);
            onSelect.accept(movie);
        });
    }

    private void paint(boolean hovered) {
        setBackground(new Background(new BackgroundFill(
                hovered ? Color.rgb(240, 182, 79, 0.12) : Color.rgb(255, 255, 255, 0.04), new CornerRadii(10), Insets.EMPTY)));
        setBorder(new Border(new BorderStroke(hovered ? Color.rgb(240, 182, 79, 0.55) : Color.TRANSPARENT,
                BorderStrokeStyle.SOLID, new CornerRadii(10), new BorderWidths(1))));
    }
}