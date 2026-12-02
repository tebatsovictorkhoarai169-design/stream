package com.example.groupassignment.view;

import com.example.groupassignment.util.Theme;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** Icon-only custom button (play/pause, volume, arrows...). Turns red and grows slightly on hover. */
public class IconButton extends StackPane {
    private final Theme.Icon icon;
    private final DoubleProperty hover = new SimpleDoubleProperty();
    private Timeline anim;
    private Runnable action = () -> { };
    private boolean pressed;

    public IconButton(String path, double size) {
        icon = new Theme.Icon(path, size, Color.WHITE);
        getChildren().add(icon);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(6));
        setCursor(Cursor.HAND);
        setFocusTraversable(false);
        hover.addListener((o, a, b) -> {
            double h = b.doubleValue();
            setScaleX(1 + 0.16 * h);
            setScaleY(1 + 0.16 * h);
            icon.setFill(Color.WHITE.interpolate(Theme.RED_LIGHT, h));
        });
        setOnMouseEntered(e -> {
            UiEvent.fire(this, UiEvent.HOVER);
            animate(1);
        });
        setOnMouseExited(e -> {
            pressed = false;
            animate(0);
        });
        setOnMousePressed(e -> pressed = e.getButton() == MouseButton.PRIMARY);
        setOnMouseReleased(e -> {
            if (pressed && contains(e.getX(), e.getY())) {
                UiEvent.fire(this, UiEvent.CLICK);
                action.run();
            }
            pressed = false;
        });
    }

    public void setOnAction(Runnable action) {
        this.action = action == null ? () -> { } : action;
    }

    public void setIcon(String path) {
        icon.setContent(path);
    }

    private void animate(double target) {
        if (anim != null) {
            anim.stop();
        }
        anim = new Timeline(new KeyFrame(Duration.millis(140), new KeyValue(hover, target, Interpolator.EASE_BOTH)));
        anim.play();
    }
}
