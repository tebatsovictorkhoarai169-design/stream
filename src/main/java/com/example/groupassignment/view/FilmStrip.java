package com.example.groupassignment.view;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * A strip of 35mm film perforations that scrolls endlessly - a nod to the film-reel holes on the
 * left of the STREAM logo. Used by the splash screen and the loading overlay.
 */
public class FilmStrip extends Pane {
    private final HBox holes = new HBox();
    private final double step;
    private TranslateTransition anim;

    public FilmStrip(double bandHeight, double holeW, double holeH, double gap, Color band, Color hole) {
        setMinHeight(bandHeight);
        setPrefHeight(bandHeight);
        setMaxHeight(bandHeight);
        setMouseTransparent(true);

        Rectangle bg = new Rectangle(0, bandHeight, band);
        bg.widthProperty().bind(widthProperty());

        holes.setSpacing(gap);
        holes.setLayoutY((bandHeight - holeH) / 2);
        for (int i = 0; i < 220; i++) {
            Rectangle r = new Rectangle(holeW, holeH, hole);
            r.setArcWidth(5);
            r.setArcHeight(5);
            holes.getChildren().add(r);
        }
        step = holeW + gap;

        Rectangle clip = new Rectangle(0, bandHeight);
        clip.widthProperty().bind(widthProperty());
        setClip(clip);
        getChildren().addAll(bg, holes);
    }

    public void play(boolean rightToLeft, Duration period) {
        stop();
        anim = new TranslateTransition(period, holes);
        anim.setFromX(rightToLeft ? 0 : -step);
        anim.setToX(rightToLeft ? -step : 0);
        anim.setInterpolator(Interpolator.LINEAR);
        anim.setCycleCount(Animation.INDEFINITE);
        anim.play();
    }

    public void stop() {
        if (anim != null) {
            anim.stop();
            anim = null;
        }
        holes.setTranslateX(0);
    }
}
