package com.example.groupassignment.view;

import com.example.groupassignment.model.Category;
import com.example.groupassignment.model.Movie;
import com.example.groupassignment.util.Theme;
import javafx.animation.FadeTransition;
import javafx.beans.value.ObservableDoubleValue;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class CategoryRowView extends VBox {
    private static final double GAP = 14;

    private final Category category;
    private final CardTrack track;
    private final HBox dots = new HBox(6);
    private final Arrow left;
    private final Arrow right;

    public CategoryRowView(Category category, ObservableDoubleValue cardWidth, MovieActionListener listener, boolean isPortrait) {
        this.category = category;
        setSpacing(12);

        Rectangle marker = new Rectangle(5, 22);
        marker.setArcWidth(5);
        marker.setArcHeight(5);
        marker.setFill(Theme.ribbon());
        Label name = new Label(category.getName().toUpperCase());
        name.setFont(Theme.display(19));
        name.setTextFill(Theme.WHITE);
        Theme.slant(name);
        Label count = new Label(category.getMovies().size() + " trailers");
        count.setFont(Theme.ui(FontWeight.SEMI_BOLD, 12));
        count.setTextFill(Theme.MUTED);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        dots.setAlignment(Pos.CENTER_RIGHT);
        HBox header = new HBox(11, marker, name, count, spacer, dots);
        header.setAlignment(Pos.CENTER_LEFT);

        List<MovieCardView> cards = new ArrayList<>();
        int rank = 1;
        for (Movie m : category.getMovies()) {
            MovieCardView card = new MovieCardView(m, cardWidth, listener, isPortrait);
            card.updateRank(rank++);
            cards.add(card);
        }
        track = new CardTrack(cards, cardWidth, GAP, isPortrait);

        left = new Arrow(true, cardWidth, isPortrait);
        right = new Arrow(false, cardWidth, isPortrait);
        left.setOnAction(() -> track.page(-1));
        right.setOnAction(() -> track.page(1));
        StackPane.setAlignment(left, Pos.TOP_LEFT);
        StackPane.setAlignment(right, Pos.TOP_RIGHT);
        StackPane stack = new StackPane(track, left, right);
        stack.setAlignment(Pos.TOP_LEFT);
        stack.setMaxWidth(Region.USE_PREF_SIZE);

        getChildren().addAll(header, stack);

        track.indexProperty().addListener((o, a, b) -> refreshArrowsAndDots(stack.isHover()));
        stack.hoverProperty().addListener((o, a, b) -> refreshArrowsAndDots(b));
        refreshArrowsAndDots(false);
    }

    public Category getCategory() { return category; }

    private void refreshArrowsAndDots(boolean rowHovered) {
        left.fadeTo(rowHovered && track.canGoPrevious() ? 1 : 0);
        right.fadeTo(rowHovered && track.canGoNext() ? 1 : 0);
        dots.getChildren().clear();
        int pages = track.getPageCount();
        if (pages > 1) {
            for (int i = 0; i < pages; i++) {
                Rectangle d = new Rectangle(i == track.getCurrentPage() ? 22 : 12, 4);
                d.setArcWidth(4);
                d.setArcHeight(4);
                d.setFill(i == track.getCurrentPage() ? Theme.RED : Color.rgb(255, 255, 255, 0.28));
                dots.getChildren().add(d);
            }
        }
    }

    private static final class Arrow extends StackPane {
        private Runnable action = () -> { };
        private boolean visibleTarget;

        Arrow(boolean leftSide, ObservableDoubleValue cardWidth, boolean isPortrait) {
            setPrefWidth(54);
            setMinWidth(54);
            setMaxWidth(54);

            double aspect = isPortrait ? (3.0 / 2.0) : (9.0 / 16.0);
            prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                    () -> cardWidth.get() * aspect, cardWidth));
            maxHeightProperty().bind(prefHeightProperty());
            minHeightProperty().bind(prefHeightProperty());

            double a = 0.88;
            Stop[] stops = leftSide
                    ? new Stop[]{new Stop(0, Color.rgb(10, 10, 12, a)), new Stop(1, Color.rgb(10, 10, 12, 0))}
                    : new Stop[]{new Stop(0, Color.rgb(10, 10, 12, 0)), new Stop(1, Color.rgb(10, 10, 12, a))};
            setBackground(new Background(new BackgroundFill(
                    new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, stops), CornerRadii.EMPTY, Insets.EMPTY)));
            Theme.Icon chevron = new Theme.Icon(leftSide ? Theme.Icon.CHEVRON_LEFT : Theme.Icon.CHEVRON_RIGHT, 38, Color.WHITE);
            getChildren().add(chevron);
            setCursor(Cursor.HAND);
            setOpacity(0);
            setMouseTransparent(true);
            setOnMouseEntered(e -> {
                UiEvent.fire(this, UiEvent.HOVER);
                chevron.setFill(Theme.RED_LIGHT);
                chevron.setScaleX(1.2);
                chevron.setScaleY(1.2);
            });
            setOnMouseExited(e -> {
                chevron.setFill(Color.WHITE);
                chevron.setScaleX(1);
                chevron.setScaleY(1);
            });
            setOnMouseClicked(e -> {
                UiEvent.fire(this, UiEvent.CLICK);
                action.run();
                e.consume();
            });
        }

        void setOnAction(Runnable r) { action = r; }

        void fadeTo(double target) {
            boolean show = target > 0;
            if (show == visibleTarget) return;
            visibleTarget = show;
            setMouseTransparent(!show);
            FadeTransition ft = new FadeTransition(Duration.millis(180), this);
            ft.setToValue(target);
            ft.play();
        }
    }
}