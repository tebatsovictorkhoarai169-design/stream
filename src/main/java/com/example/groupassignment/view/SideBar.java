package com.example.groupassignment.view;

import com.example.groupassignment.util.Assets;
import com.example.groupassignment.util.Icon;
import com.example.groupassignment.util.Theme;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SideBar extends VBox
{
    private final Map<String, NavItem> items = new HashMap<>();

    private Runnable onHome = () -> { };
    private Runnable onTrending = () -> { };
    private java.util.function.Consumer<String> onCategory = c -> { };
    private Runnable onToggleMute = () -> { };

    public SideBar(List<String> categories)
    {
        setPrefWidth(260);
        setMinWidth(260);
        setMaxWidth(260);
        setStyle("-fx-background-color: #0A0A0C; -fx-border-color: rgba(255,255,255,0.05); -fx-border-width: 0 1 0 0;");
        setPadding(new Insets(20, 20, 20, 20));
        setSpacing(8);

        // Logo
        ImageView logo = new ImageView(Assets.image("logo.png"));
        logo.setFitHeight(30);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        HBox logoBox = new HBox(logo);
        logoBox.setAlignment(Pos.CENTER_LEFT);
        logoBox.setPadding(new Insets(20, 0, 30, 10));
        logoBox.setCursor(Cursor.HAND);
        logoBox.setOnMouseClicked(e -> onHome.run());
        getChildren().add(logoBox);

        // Main Navigation
        addItem("Home", Icon.PLAY, true, () -> onHome.run());
        addItem("Settings", Icon.SETTINGS, false, () -> {});
        addItem("Sign In", Icon.PROFILE, false, () -> {});
        addItem("Trending", Icon.CHEVRON_RIGHT, true, () -> onTrending.run());

        // Bring Back Genres
        Label genreHeader = new Label("GENRES");

        genreHeader.setFont(Theme.ui(FontWeight.BOLD, 11));
        genreHeader.setTextFill(Theme.MUTED_DIM);
        genreHeader.setPadding(new Insets(20, 0, 10, 12));
        getChildren().add(genreHeader);

        for (String c : categories) {addGenreButton(c);}
    }

    public void setOnHome(Runnable r) { onHome = r; }
    public void setOnTrending(Runnable r) { onTrending = r; }
    public void setOnCategory(java.util.function.Consumer<String> c) { onCategory = c; }
    public void setOnToggleMute(Runnable r) { onToggleMute = r; }
    public void setMuted(boolean muted) { }
    public void setActive(String name) { items.forEach((k, v) -> v.setActive(k.equals(name))); }


    private void addItem(String name, String iconPath, boolean isClickable, Runnable action) {
        NavItem item = new NavItem(name, iconPath, isClickable, action);
        items.put(name, item);
        getChildren().add(item);
    }

    private void addGenreButton(String name) {
        Label label = new Label(name);
        label.setFont(Theme.ui(FontWeight.BOLD, 13));
        label.setTextFill(Theme.WHITE);

        HBox btn = new HBox(10, new Icon(Icon.CHEVRON_RIGHT, 14, Theme.WHITE), label);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(8, 14, 8, 14));
        btn.setCursor(Cursor.HAND);

        CornerRadii radii = new CornerRadii(10);
        Background baseBg = new Background(new BackgroundFill(Color.rgb(255, 255, 255, 0.03), radii, Insets.EMPTY));
        Border baseBorder = new Border(new BorderStroke(Color.rgb(255, 255, 255, 0.05), BorderStrokeStyle.SOLID, radii, new BorderWidths(1)));

        Background hoverBg = new Background(new BackgroundFill(Color.rgb(240, 182, 79, 0.15), radii, Insets.EMPTY));
        Border hoverBorder = new Border(new BorderStroke(Theme.GOLD, BorderStrokeStyle.SOLID, radii, new BorderWidths(1)));

        btn.setBackground(baseBg);
        btn.setBorder(baseBorder);

        btn.setOnMouseEntered(e -> {
            UiEvent.fire(this, UiEvent.HOVER);
            btn.setBackground(hoverBg);
            btn.setBorder(hoverBorder);
            label.setTextFill(Theme.GOLD);
            ((Icon) btn.getChildren().get(0)).setFill(Theme.GOLD);
        });

        btn.setOnMouseExited(e -> {
            btn.setBackground(baseBg);
            btn.setBorder(baseBorder);
            label.setTextFill(Theme.WHITE);
            ((Icon) btn.getChildren().get(0)).setFill(Theme.WHITE);
        });

        btn.setOnMouseClicked(e -> {
            UiEvent.fire(this, UiEvent.CLICK);
            onCategory.accept(name);
        });

        getChildren().add(btn);
    }

    private static final class NavItem extends HBox {
        private final Label label = new Label();
        private final Rectangle highlight = new Rectangle(4, 16);
        private boolean active;
        private final boolean isClickable;

        NavItem(String name, String iconPath, boolean isClickable, Runnable action) {
            super(12);
            this.isClickable = isClickable;
            setAlignment(Pos.CENTER_LEFT);
            setPadding(new Insets(10, 12, 10, 12));

            if (isClickable) setCursor(Cursor.HAND);

            Icon icon = new Icon(iconPath, 18, Color.WHITE);
            label.setText(name);
            label.setFont(Theme.ui(FontWeight.BOLD, 14));

            highlight.setArcWidth(4);
            highlight.setArcHeight(4);
            highlight.setFill(Theme.GOLD);
            highlight.setVisible(false);

            getChildren().addAll(highlight, icon, label);
            paint(false);

            setOnMouseEntered(e -> {
                UiEvent.fire(this, UiEvent.HOVER);
                if (!active) setBackground(new Background(new BackgroundFill(Color.rgb(255, 255, 255, 0.08), new CornerRadii(8), Insets.EMPTY)));
            });
            setOnMouseExited(e -> paint(false));

            setOnMouseClicked(e -> {
                if (isClickable) {
                    UiEvent.fire(this, UiEvent.CLICK);
                    action.run();
                }
            });
        }

        void setActive(boolean value) {
            active = value;
            highlight.setVisible(active);
            label.setTextFill(Color.WHITE);
            if (active) {
                setBackground(new Background(new BackgroundFill(Color.rgb(255, 255, 255, 0.12), new CornerRadii(8), Insets.EMPTY)));
            } else {
                setBackground(Background.EMPTY);
            }
        }

        private void paint(boolean hovered) {
            label.setTextFill(Color.WHITE);
            if (active) return;
            if (hovered) {
                setBackground(new Background(new BackgroundFill(Color.rgb(255, 255, 255, 0.05), new CornerRadii(8), Insets.EMPTY)));
            } else {
                setBackground(Background.EMPTY);
            }
        }
    }
}