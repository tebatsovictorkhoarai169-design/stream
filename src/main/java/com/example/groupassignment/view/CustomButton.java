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
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * Hand-made button (the brief forbids javafx.scene.control.Button): a StackPane holding an icon and a
 * Label, with hover glow / press squash animations and its own click handling.
 */
public class CustomButton extends StackPane {

    public enum Kind { PRIMARY, GHOST, CHIP }

    private final Kind kind;
    private final Label label = new Label();
    private final Theme.Icon icon;
    private final DoubleProperty hover = new SimpleDoubleProperty();
    private final DropShadow glow = Theme.glow(Theme.GOLD, 0);
    private Timeline anim;
    private Runnable action = () -> { };
    private boolean pressed;

    public CustomButton(String text, String iconPath, Kind kind) {
        this.kind = kind;
        boolean chip = kind == Kind.CHIP;
        boolean ghost = kind == Kind.GHOST;

        double fontSize = chip ? 12 : 14;
        label.setText(text);
        label.setFont(Theme.ui(FontWeight.EXTRA_BOLD, fontSize));
        label.setTextFill(kind == Kind.PRIMARY ? Color.web("#17110F") : Theme.WHITE);

        HBox row = new HBox(chip ? 5 : 9);
        row.setAlignment(Pos.CENTER);
        if (iconPath != null) {
            icon = new Theme.Icon(iconPath, chip ? 16 : 20,
                    kind == Kind.PRIMARY ? Color.web("#17110F") : Theme.WHITE);
            row.getChildren().add(icon);
        } else {
            icon = null;
        }
        if (text != null && !text.isEmpty()) {
            row.getChildren().add(label);
        }
        getChildren().add(row);

        // Reduced padding for GHOST buttons to fit 4 on screen
        if (chip) {
            setPadding(new Insets(6, 12, 6, 12));
        } else if (ghost) {
            setPadding(new Insets(12, 16, 12, 16)); // Tighter horizontal padding
        } else {
            setPadding(new Insets(12, 26, 12, 24)); // Primary keeps its big padding
        }

        setAlignment(Pos.CENTER);
        setCursor(Cursor.HAND);
        setFocusTraversable(false);
        setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        if (kind == Kind.PRIMARY) setEffect(glow);

        hover.addListener((o, a, b) -> applyHover(b.doubleValue()));
        applyHover(0);

        setOnMouseEntered(e -> {
            UiEvent.fire(this, UiEvent.HOVER);
            animate(1);
        });
        setOnMouseExited(e -> {
            pressed = false;
            animate(0);
            setScaleX(1);
            setScaleY(1);
        });
        setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                pressed = true;
                setScaleX(0.96);
                setScaleY(0.96);
            }
        });
        setOnMouseReleased(this::released);
    }

    public CustomButton(String text, Kind kind) {
        this(text, null, kind);
    }

    public void setOnAction(Runnable action) {
        this.action = action == null ? () -> { } : action;
    }

    public void setText(String text) {
        label.setText(text);
    }

    private void released(MouseEvent e) {
        if (pressed && contains(e.getX(), e.getY())) {
            UiEvent.fire(this, UiEvent.CLICK);
            setScaleX(1 + 0.05 * hover.get());
            setScaleY(1 + 0.05 * hover.get());
            action.run();
        }
        pressed = false;
    }

    private void animate(double target) {
        if (anim != null) anim.stop();
        anim = new Timeline(new KeyFrame(Duration.millis(170),
                new KeyValue(hover, target, Interpolator.EASE_BOTH)));
        anim.play();
    }

    private void applyHover(double h) {
        if (!pressed) {
            setScaleX(1 + 0.05 * h);
            setScaleY(1 + 0.05 * h);
        }
        CornerRadii radii = new CornerRadii(kind == Kind.CHIP ? 10 : 18);
        switch (kind) {
            case PRIMARY -> {
                glow.setRadius(24 * h);
                glow.setColor(Color.rgb(240, 182, 79, 0.55 * h));
                setBackground(new Background(new BackgroundFill(Theme.ribbon(), radii, Insets.EMPTY)));
                setBorder(new Border(new BorderStroke(
                        Color.rgb(255, 213, 161, 0.15 + 0.35 * h),
                        BorderStrokeStyle.SOLID, radii, new BorderWidths(1))));
            }
            case GHOST, CHIP -> {
                setBackground(new Background(new BackgroundFill(
                        Color.rgb(255, 255, 255, 0.08 + 0.09 * h), radii, Insets.EMPTY)));
                setBorder(new Border(new BorderStroke(
                        Color.rgb(255, 213, 161, 0.18 + 0.42 * h),
                        BorderStrokeStyle.SOLID, radii, new BorderWidths(1))));
            }
        }
    }
}