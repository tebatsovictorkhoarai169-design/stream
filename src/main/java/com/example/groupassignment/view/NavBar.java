package com.example.groupassignment.view;

import com.example.groupassignment.util.Assets;
import com.example.groupassignment.util.Theme;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;


public class NavBar extends StackPane
{
    private final Region gradientLayer = new Region();
    private final Region solidLayer = new Region();
    private final Map<String, NavItem> items = new LinkedHashMap<>();
    private final SearchBox search = new SearchBox();
    private final IconButton soundButton = new IconButton(Theme.Icon.VOLUME, 24);
    private boolean scrolled;

    private Runnable onHome = () -> { };
    private Consumer<String> onCategory = c -> { };
    private Consumer<String> onSearch = q -> { };
    private Runnable onToggleMute = () -> { };

    public NavBar(List<String> categories)
    {
        setMinHeight(70);
        setPrefHeight(70);
        setMaxHeight(70);

        gradientLayer.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(10, 10, 12, 0.92)), new Stop(1, Color.rgb(10, 10, 12, 0))),
                CornerRadii.EMPTY, Insets.EMPTY)));
        solidLayer.setBackground(new Background(new BackgroundFill(Color.rgb(10, 10, 12, 0.97), CornerRadii.EMPTY, Insets.EMPTY)));
        solidLayer.setBorder(new Border(new BorderStroke(Color.TRANSPARENT, Color.TRANSPARENT, Color.rgb(255, 26, 26, 0.45),
                Color.TRANSPARENT, BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID,
                BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0, 0, 1.5, 0), Insets.EMPTY)));
        solidLayer.setOpacity(0);
        gradientLayer.setMouseTransparent(true);
        solidLayer.setMouseTransparent(true);

        ImageView logo = new ImageView(Assets.image("logo.png"));
        logo.setFitHeight(34);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        logo.setCursor(Cursor.HAND);
        logo.setOnMouseClicked(e -> {
            UiEvent.fire(this, UiEvent.CLICK);
            onHome.run();
        });

        HBox links = new HBox(26);
        links.setAlignment(Pos.CENTER_LEFT);
        addItem(links, "Home", () -> onHome.run());
        for (String c : categories) {
            addItem(links, c, () -> onCategory.accept(c));
        }

        soundButton.setOnAction(() -> onToggleMute.run());
        search.setOnQuery(q -> onSearch.accept(q));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox content = new HBox(34, logo, links, spacer, search, soundButton);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(0, Theme.MARGIN, 0, Theme.MARGIN));

        getChildren().addAll(gradientLayer, solidLayer, content);
        setActive("Home");
    }

    public void setOnHome(Runnable r) {
        onHome = r;
    }

    public void setOnCategory(Consumer<String> c) {
        onCategory = c;
    }

    public void setOnSearch(Consumer<String> c) {
        onSearch = c;
    }

    public void setOnToggleMute(Runnable r) {
        onToggleMute = r;
    }

    public void setMuted(boolean muted) {
        soundButton.setIcon(muted ? Theme.Icon.MUTE : Theme.Icon.VOLUME);
    }

    public void setActive(String name) {
        items.forEach((k, v) -> v.setActive(k.equals(name)));
    }

    public void clearSearch() {
        search.clear();
    }

    public void setScrolled(boolean value)
    {
        if (value == scrolled) {
            return;
        }
        scrolled = value;
        FadeTransition ft = new FadeTransition(Duration.millis(220), solidLayer);
        ft.setToValue(value ? 1 : 0);
        ft.play();
    }

    private void addItem(HBox parent, String name, Runnable action)
    {
        NavItem item = new NavItem(name, action);
        items.put(name, item);
        parent.getChildren().add(item);
    }

    /** Text link with a red ribbon underline on the active section. */
    private static final class NavItem extends VBox
    {
        private final Label label = new Label();
        private final Rectangle underline = new Rectangle(0, 3, Theme.ribbonHorizontal());
        private boolean active;

        NavItem(String name, Runnable action) {
            label.setText(name);
            label.setFont(Theme.ui(FontWeight.BOLD, 14));
            underline.setArcWidth(3);
            underline.setArcHeight(3);
            setSpacing(4);
            setAlignment(Pos.CENTER);
            getChildren().addAll(label, underline);
            setCursor(Cursor.HAND);
            paint(false);
            setOnMouseEntered(e -> {
                UiEvent.fire(this, UiEvent.HOVER);
                paint(true);
            });
            setOnMouseExited(e -> paint(false));
            setOnMouseClicked(e -> {
                UiEvent.fire(this, UiEvent.CLICK);
                action.run();
            });
        }

        void setActive(boolean value)
        {
            active = value;
            paint(isHover());
        }

        private void paint(boolean hovered)
        {
            label.setTextFill(active || hovered ? Color.WHITE : Theme.MUTED);
            double target = active ? Math.max(18, label.getLayoutBounds().getWidth()) : 0;
            Timeline t = new Timeline(new KeyFrame(Duration.millis(200),
                    new KeyValue(underline.widthProperty(), target, Interpolator.EASE_BOTH)));
            t.play();
        }
    }

    /** Magnifier that expands into a text field (a TextField is allowed - only Button is banned). */
    private static final class SearchBox extends HBox
    {
        private final TextField field = new TextField();
        private final Theme.Icon glass = new Theme.Icon(Theme.Icon.SEARCH, 24, Color.WHITE);
        private final StackPane glassBox = new StackPane(glass);
        private Consumer<String> onQuery = q -> { };
        private boolean open;

        SearchBox()
        {
            setAlignment(Pos.CENTER_LEFT);
            field.getStyleClass().add("stream-search");
            field.setPromptText("Titles, genres, years");
            field.setPrefWidth(0);
            field.setMinWidth(0);
            field.setOpacity(0);
            field.setManaged(true);
            glassBox.setPadding(new Insets(6));
            glassBox.setCursor(Cursor.HAND);
            getChildren().addAll(glassBox, field);
            setPadding(new Insets(2, 6, 2, 4));
            applyBorder(false);

            glassBox.setOnMouseEntered(e -> UiEvent.fire(this, UiEvent.HOVER));
            glassBox.setOnMouseClicked(e -> {
                UiEvent.fire(this, UiEvent.CLICK);
                expand(!open || field.getText().isEmpty() && !field.isFocused());
            });
            field.textProperty().addListener((o, a, b) -> onQuery.accept(b));
            field.focusedProperty().addListener((o, a, focused) -> {
                if (!focused && field.getText().isEmpty()) {
                    expand(false);
                }
            });
            field.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    field.clear();
                    expand(false);
                    getParent().requestFocus();
                }
            });
        }

        void setOnQuery(Consumer<String> c) {
            onQuery = c;
        }

        void clear() {
            field.clear();
            expand(false);
        }

        private void expand(boolean value) {
            open = value;
            applyBorder(value);
            Timeline t = new Timeline(new KeyFrame(Duration.millis(260),
                    new KeyValue(field.prefWidthProperty(), value ? 230 : 0, Interpolator.EASE_BOTH),
                    new KeyValue(field.opacityProperty(), value ? 1 : 0)));
            t.play();
            if (value) {
                field.requestFocus();
            }
        }

        private void applyBorder(boolean on) {
            setBackground(on ? new Background(new BackgroundFill(Color.rgb(0, 0, 0, 0.55), new CornerRadii(8), Insets.EMPTY)) : Background.EMPTY);
            setBorder(on ? new Border(new BorderStroke(Color.rgb(255, 255, 255, 0.55), BorderStrokeStyle.SOLID,
                    new CornerRadii(8), new BorderWidths(1))) : Border.EMPTY);
        }
    }
}
