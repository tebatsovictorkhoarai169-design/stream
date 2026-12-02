package com.example.groupassignment.view;

import com.example.groupassignment.util.Theme;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom loading animation shown while the YouTube trailer loads.
 * A warm gold film-reel ring (dashed stroke = perforations) turns clockwise, a thin ring
 * turns the other way, a rounded play triangle pulses with a gold glow, the caption animates
 * its dots, an indeterminate gold ribbon bar slides, and two scrolling film strips frame it.
 */
public class LoadingAnimation extends StackPane {
    private final List<Animation> animations = new ArrayList<>();
    private final Label caption = new Label("LOADING TRAILER");
    private final Label movieTitle = new Label();
    private final FilmStrip topStrip = new FilmStrip(30, 16, 12, 16,
            Color.rgb(255, 213, 161, 0.04), Color.rgb(22, 15, 18));
    private final FilmStrip bottomStrip = new FilmStrip(30, 16, 12, 16,
            Color.rgb(255, 213, 161, 0.04), Color.rgb(22, 15, 18));
    private boolean running;

    public LoadingAnimation() {
        setBackground(new Background(new BackgroundFill(
                new RadialGradient(0, 0, 0.5, 0.5, 0.75, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#2A1A10")),
                        new Stop(1, Color.web("#160F12"))),
                CornerRadii.EMPTY, javafx.geometry.Insets.EMPTY)));

        // film reel ring (gold)
        Circle reel = new Circle(58);
        reel.setFill(Color.TRANSPARENT);
        reel.setStroke(Theme.GOLD);
        reel.setStrokeWidth(9);
        reel.setStrokeType(StrokeType.CENTERED);
        double circumference = 2 * Math.PI * 58;
        double period = circumference / 16;
        reel.getStrokeDashArray().addAll(period * 0.52, period * 0.48);
        DropShadow reelGlow = new DropShadow(10, Color.rgb(240, 182, 79, 0.55));
        reel.setEffect(reelGlow);

        Circle thin = new Circle(76);
        thin.setFill(Color.TRANSPARENT);
        thin.setStroke(Color.rgb(255, 213, 161, 0.30));
        thin.setStrokeWidth(2);
        thin.getStrokeDashArray().addAll(3.0, 11.0);

        SVGPath play = new SVGPath();
        play.setContent("M-12,-20 L22,0 L-12,20 Z");
        play.setFill(Color.web("#17110F"));
        play.setStroke(Color.web("#17110F"));
        play.setStrokeWidth(9);
        play.setStrokeLineJoin(StrokeLineJoin.ROUND);
        DropShadow playGlow = Theme.glow(Theme.GOLD, 10);
        play.setEffect(playGlow);

        StackPane emblem = new StackPane(thin, reel, play);
        emblem.setPrefSize(180, 180);
        emblem.setMaxSize(180, 180);

        caption.setFont(Theme.display(17));
        caption.setTextFill(Theme.WHITE);
        movieTitle.setFont(Theme.ui(FontWeight.SEMI_BOLD, 13));
        movieTitle.setTextFill(Theme.MUTED);

        Rectangle track = new Rectangle(230, 4, Color.rgb(255, 213, 161, 0.12));
        track.setArcWidth(4);
        track.setArcHeight(4);
        Rectangle seg = new Rectangle(80, 4, Theme.ribbonHorizontal());
        seg.setArcWidth(4);
        seg.setArcHeight(4);
        Pane barBox = new Pane(track, seg);
        barBox.setMinSize(230, 4);
        barBox.setPrefSize(230, 4);
        barBox.setMaxSize(230, 4);
        Rectangle barClip = new Rectangle(230, 4);
        barBox.setClip(barClip);

        VBox box = new VBox(16, emblem, caption, movieTitle, barBox);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        StackPane.setAlignment(topStrip, Pos.TOP_CENTER);
        StackPane.setAlignment(bottomStrip, Pos.BOTTOM_CENTER);
        getChildren().addAll(topStrip, bottomStrip, box);

        RotateTransition spin = new RotateTransition(Duration.seconds(3.4), reel);
        spin.setByAngle(360);
        spin.setInterpolator(Interpolator.LINEAR);
        spin.setCycleCount(Animation.INDEFINITE);

        RotateTransition counter = new RotateTransition(Duration.seconds(9), thin);
        counter.setByAngle(-360);
        counter.setInterpolator(Interpolator.LINEAR);
        counter.setCycleCount(Animation.INDEFINITE);

        ScaleTransition pulse = new ScaleTransition(Duration.millis(800), play);
        pulse.setFromX(0.88);
        pulse.setFromY(0.88);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setInterpolator(Interpolator.EASE_BOTH);

        Timeline glowPulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(playGlow.radiusProperty(), 6)),
                new KeyFrame(Duration.millis(800), new KeyValue(playGlow.radiusProperty(), 30, Interpolator.EASE_BOTH)));
        glowPulse.setAutoReverse(true);
        glowPulse.setCycleCount(Animation.INDEFINITE);

        TranslateTransition slide = new TranslateTransition(Duration.millis(1100), seg);
        slide.setFromX(-80);
        slide.setToX(230);
        slide.setInterpolator(Interpolator.EASE_BOTH);
        slide.setCycleCount(Animation.INDEFINITE);

        Timeline dots = new Timeline(
                new KeyFrame(Duration.ZERO, e -> caption.setText("LOADING TRAILER")),
                new KeyFrame(Duration.millis(350), e -> caption.setText("LOADING TRAILER .")),
                new KeyFrame(Duration.millis(700), e -> caption.setText("LOADING TRAILER ..")),
                new KeyFrame(Duration.millis(1050), e -> caption.setText("LOADING TRAILER ...")),
                new KeyFrame(Duration.millis(1400)));
        dots.setCycleCount(Animation.INDEFINITE);

        FadeTransition breathe = new FadeTransition(Duration.millis(1400), movieTitle);
        breathe.setFromValue(0.45);
        breathe.setToValue(1);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);

        animations.addAll(List.of(spin, counter, pulse, glowPulse, slide, dots, breathe));
    }

    public void setMovieTitle(String title) {
        movieTitle.setText(title == null ? "" : title);
    }

    public void start() {
        if (running) {
            return;
        }
        running = true;
        animations.forEach(Animation::play);
        topStrip.play(true, Duration.millis(900));
        bottomStrip.play(false, Duration.millis(900));
    }

    public void stop() {
        running = false;
        animations.forEach(Animation::stop);
        topStrip.stop();
        bottomStrip.stop();
    }
}