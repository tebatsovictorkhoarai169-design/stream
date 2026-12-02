package com.example.groupassignment.view;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ObservableDoubleValue;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.List;

public class CardTrack extends Pane {
    public static final int VISIBLE = 5;
    private static final double BLEED_Y = 24;
    private static final double NUMBER_BLEED = 40;

    private final HBox strip = new HBox();
    private final int count;
    private final double gap;
    private final ObservableDoubleValue cardWidth;
    private final IntegerProperty index = new SimpleIntegerProperty(0);
    private Timeline slide;

    private double pressX;
    private boolean dragging;
    private boolean suppressClick;
    private double wheelAccumulator;
    private long lastWheelPage;

    public CardTrack(List<? extends Node> cards, ObservableDoubleValue cardWidth, double gap, boolean isPortrait) {
        this.count = cards.size();
        this.gap = gap;
        this.cardWidth = cardWidth;

        strip.setSpacing(gap);
        strip.getChildren().addAll(cards);
        getChildren().add(strip);

        DoubleBinding width = new DoubleBinding() {
            { bind(cardWidth); }
            @Override
            protected double computeValue() {
                return VISIBLE * cardWidth.get() + (VISIBLE - 1) * gap;
            }
        };
        DoubleBinding height = new DoubleBinding() {
            { bind(cardWidth); }
            @Override
            protected double computeValue() {
                double aspect = isPortrait ? (3.0 / 2.0) : (9.0 / 16.0);
                return cardWidth.get() * aspect + MovieCardView.TEXT_HEIGHT;
            }
        };
        prefWidthProperty().bind(width);
        minWidthProperty().bind(width);
        maxWidthProperty().bind(width);
        prefHeightProperty().bind(height);
        minHeightProperty().bind(height);
        maxHeightProperty().bind(height);

        Rectangle clip = new Rectangle();
        clip.xProperty().set(-NUMBER_BLEED - gap);
        clip.yProperty().set(-BLEED_Y);
        clip.widthProperty().bind(width.add(2 * gap + NUMBER_BLEED));
        clip.heightProperty().bind(height.add(2 * BLEED_Y));
        setClip(clip);

        cardWidth.addListener((o, a, b) -> {
            if (slide == null || slide.getStatus() != Timeline.Status.RUNNING) {
                strip.setTranslateX(offsetFor(index.get()));
            }
        });

        setOnScroll(this::onScroll);
        addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            pressX = e.getSceneX();
            dragging = false;
            suppressClick = false;
        });
        addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            if (Math.abs(e.getSceneX() - pressX) > 10) {
                dragging = true;
            }
        });
        addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            if (dragging) {
                double dx = e.getSceneX() - pressX;
                if (Math.abs(dx) > 60) {
                    page(dx < 0 ? 1 : -1);
                }
                suppressClick = true;
                dragging = false;
            }
        });
        addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (suppressClick) {
                e.consume();
                suppressClick = false;
            }
        });
    }

    public ReadOnlyIntegerProperty indexProperty() { return index; }
    public int getPageCount() { return (int) Math.ceil(Math.max(0, count - VISIBLE) / (double) VISIBLE) + 1; }
    public int getCurrentPage() { return (int) Math.ceil(index.get() / (double) VISIBLE); }
    public boolean canGoPrevious() { return index.get() > 0; }
    public boolean canGoNext() { return index.get() < Math.max(0, count - VISIBLE); }

    public void page(int direction) { goTo(index.get() + direction * VISIBLE); }

    public void goTo(int newIndex) {
        int max = Math.max(0, count - VISIBLE);
        int target = Math.max(0, Math.min(max, newIndex));
        if (target == index.get()) return;
        index.set(target);
        UiEvent.fire(this, UiEvent.SCROLL);
        if (slide != null) slide.stop();
        slide = new Timeline(new KeyFrame(Duration.millis(520),
                new KeyValue(strip.translateXProperty(), offsetFor(target), Interpolator.SPLINE(0.2, 0.75, 0.2, 1))));
        slide.play();
    }

    private double offsetFor(int i) {
        return -i * (cardWidth.get() + gap);
    }

    private void onScroll(ScrollEvent e) {
        double dx = e.getDeltaX();
        if (Math.abs(dx) < 0.5 && e.isShiftDown()) dx = e.getDeltaY();
        if (Math.abs(dx) < 0.5 || Math.abs(dx) < Math.abs(e.getDeltaY()) && !e.isShiftDown()) return;
        wheelAccumulator += dx;
        long now = System.currentTimeMillis();
        if (Math.abs(wheelAccumulator) > 40 && now - lastWheelPage > 420) {
            page(wheelAccumulator < 0 ? 1 : -1);
            lastWheelPage = now;
            wheelAccumulator = 0;
        }
        e.consume();
    }
}