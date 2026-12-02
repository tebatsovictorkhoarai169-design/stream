package com.example.groupassignment.view;

import com.example.groupassignment.model.Movie;
import com.example.groupassignment.util.Theme;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.TextAlignment;

/** Generated poster shown under (and instead of) a thumbnail until/unless the real image loads. */
final class PosterView extends StackPane {
    private static final String[][] PALETTE = {
            {"#3A0508", "#120203"}, {"#4A0A12", "#0E0A14"}, {"#26112E", "#0B0710"},
            {"#0F2A3A", "#071016"}, {"#33140A", "#110806"}, {"#1C1C28", "#08080C"}
    };

    PosterView(Movie movie, boolean showTitle) {
        String[] colors = PALETTE[Math.abs(movie.getTitle().hashCode()) % PALETTE.length];
        setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web(colors[0])), new Stop(1, Color.web(colors[1]))),
                CornerRadii.EMPTY, Insets.EMPTY)));

        SVGPath watermark = new SVGPath();
        watermark.setContent("M8 5v14l11-7z");
        watermark.setFill(Color.rgb(255, 26, 26, 0.10));

        Label title = new Label(movie.getTitle().toUpperCase());
        title.setWrapText(true);
        title.setTextAlignment(TextAlignment.CENTER);
        title.setTextFill(Theme.WHITE);
        title.setOpacity(0.92);

        widthProperty().addListener((o, a, b) -> {
            double w = b.doubleValue();
            title.setFont(Theme.display(Math.max(11, w * 0.075)));
            title.setMaxWidth(w * 0.82);
            double s = w / 40.0;
            watermark.setScaleX(s);
            watermark.setScaleY(s);
        });
        title.setVisible(showTitle);
        getChildren().addAll(watermark, title);
        setMinSize(0, 0);
    }
}
