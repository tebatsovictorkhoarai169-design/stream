package com.example.groupassignment.view;

import com.example.groupassignment.util.Theme;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Cursor;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.function.DoubleConsumer;

/**
 * Custom slider built from shapes (track, red ribbon fill, round handle). Used as the video seek bar
 * and the volume control. Value is a fraction 0..1.
 */
public class ProgressSlider extends Region {
    private final Rectangle track = new Rectangle();
    private final Rectangle fill = new Rectangle();
    private final Circle handle = new Circle(7);
    private final DoubleProperty value = new SimpleDoubleProperty(0);
    private final DoubleProperty grow = new SimpleDoubleProperty(0);
    private DoubleConsumer onCommit = v -> { };
    private boolean dragging;
    private Timeline anim;

    public ProgressSlider(double prefWidth) {
        setPrefSize(prefWidth, 22);
        setMinHeight(22);
        setMaxHeight(22);
        setCursor(Cursor.HAND);
        track.setFill(Color.rgb(255, 255, 255, 0.22));
        track.setArcWidth(6);
        track.setArcHeight(6);
        fill.setFill(Theme.ribbonHorizontal());
        fill.setArcWidth(6);
        fill.setArcHeight(6);
        handle.setFill(Color.WHITE);
        handle.setStroke(Theme.RED);
        handle.setStrokeWidth(2.5);
        getChildren().addAll(track, fill, handle);
        value.addListener((o, a, b) -> requestLayout());
        grow.addListener((o, a, b) -> requestLayout());

        setOnMouseEntered(e -> animate(1));
        setOnMouseExited(e -> {
            if (!dragging) {
                animate(0);
            }
        });
        setOnMousePressed(e -> {
            dragging = true;
            setFromMouse(e.getX());
        });
        setOnMouseDragged(e -> setFromMouse(e.getX()));
        setOnMouseReleased(e -> {
            dragging = false;
            setFromMouse(e.getX());
            onCommit.accept(value.get());
            if (!contains(e.getX(), e.getY())) {
                animate(0);
            }
        });
    }

    /** Called with the final fraction when the user releases the mouse. */
    public void setOnCommit(DoubleConsumer onCommit) {
        this.onCommit = onCommit == null ? v -> { } : onCommit;
    }

    /** Programmatic update (ignored while the user is dragging the handle). */
    public void setValue(double v) {
        if (!dragging) {
            value.set(Math.max(0, Math.min(1, v)));
        }
    }

    public double getValue() {
        return value.get();
    }

    private void setFromMouse(double x) {
        double w = Math.max(1, getWidth());
        value.set(Math.max(0, Math.min(1, x / w)));
    }

    private void animate(double target) {
        if (anim != null) {
            anim.stop();
        }
        anim = new Timeline(new KeyFrame(Duration.millis(140), new KeyValue(grow, target, Interpolator.EASE_BOTH)));
        anim.play();
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        double th = 4 + 3 * grow.get();
        double y = (h - th) / 2;
        track.setX(0);
        track.setY(y);
        track.setWidth(w);
        track.setHeight(th);
        fill.setX(0);
        fill.setY(y);
        fill.setWidth(w * value.get());
        fill.setHeight(th);
        handle.setCenterX(Math.max(7, Math.min(w - 7, w * value.get())));
        handle.setCenterY(h / 2);
        handle.setScaleX(0.4 + 0.6 * grow.get() + (dragging ? 0.25 : 0));
        handle.setScaleY(handle.getScaleX());
        handle.setOpacity(0.15 + 0.85 * grow.get());
    }
}
