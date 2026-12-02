package com.example.groupassignment.view;

import com.example.groupassignment.util.Theme;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.web.WebView;
import javafx.util.Duration;

/**
 * The video area.
 */
public class VideoStage extends Region {
    private final WebView web = new WebView();
    private final Region clickCatcher = new Region();
    private final LoadingAnimation loading = new LoadingAnimation();
    private final StackPane errorPanel = new StackPane();
    private final Label errorText = new Label();
    private final StackPane flash = new StackPane();
    private final Theme.Icon flashIcon = new Theme.Icon(Theme.Icon.PLAY, 46, Color.WHITE);
    private final Label buffering = new Label("BUFFERING...");
    private FadeTransition loadingFade;
    private Runnable onClick = () -> { };
    private Runnable onRetry = () -> { };
    private Runnable onOpenExternal = () -> { };

    public VideoStage() {
        setBackground(new Background(new BackgroundFill(Color.BLACK, CornerRadii.EMPTY, Insets.EMPTY)));
        web.setContextMenuEnabled(false);
        web.setPageFill(Color.web("#160F12"));
        web.setFocusTraversable(false);
        web.setManaged(false);

        clickCatcher.setManaged(false);
        clickCatcher.setCursor(Cursor.HAND);
        clickCatcher.setBackground(Background.EMPTY);
        clickCatcher.setOnMouseClicked(e -> onClick.run());

        Circle disc = new Circle(40, Color.rgb(22, 15, 18, 0.68));
        disc.setStroke(Color.rgb(255, 213, 161, 0.75));
        disc.setStrokeWidth(2);
        flash.getChildren().addAll(disc, flashIcon);
        flash.setOpacity(0);
        flash.setMouseTransparent(true);
        flash.setManaged(false);

        buffering.setFont(Theme.display(12));
        buffering.setTextFill(Theme.WHITE);
        buffering.setPadding(new Insets(5, 11, 5, 11));
        buffering.setBackground(new Background(new BackgroundFill(
                Color.rgb(22, 15, 18, 0.85), new CornerRadii(6), Insets.EMPTY)));
        buffering.setVisible(false);
        buffering.setManaged(false);
        buffering.setMouseTransparent(true);

        loading.setManaged(false);
        loading.setVisible(false);

        buildErrorPanel();
        errorPanel.setManaged(false);
        errorPanel.setVisible(false);

        getChildren().addAll(web, clickCatcher, buffering, flash, loading, errorPanel);
    }

    private void buildErrorPanel() {
        errorPanel.setBackground(new Background(new BackgroundFill(
                Color.rgb(22, 15, 18, 0.97), CornerRadii.EMPTY, Insets.EMPTY)));
        Theme.Icon warn = new Theme.Icon(Theme.Icon.WARNING, 54, Theme.GOLD);
        Label head = new Label("TRAILER UNAVAILABLE");
        head.setFont(Theme.display(22));
        head.setTextFill(Theme.WHITE);
        errorText.setFont(Theme.ui(FontWeight.NORMAL, 14));
        errorText.setTextFill(Theme.MUTED);
        errorText.setWrapText(true);
        errorText.setTextAlignment(TextAlignment.CENTER);
        errorText.setMaxWidth(440);
        CustomButton retry = new CustomButton("TRY AGAIN", Theme.Icon.REPLAY, CustomButton.Kind.PRIMARY);
        retry.setOnAction(() -> onRetry.run());
        CustomButton external = new CustomButton("WATCH ON YOUTUBE", Theme.Icon.OPEN_EXTERNAL, CustomButton.Kind.GHOST);
        external.setOnAction(() -> onOpenExternal.run());
        HBox buttons = new HBox(14, retry, external);
        buttons.setAlignment(Pos.CENTER);
        VBox box = new VBox(14, warn, head, errorText, buttons);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        errorPanel.getChildren().add(box);
    }

    public WebView getWebView() {
        return web;
    }

    public void setOnClick(Runnable r) {
        onClick = r;
    }

    public void setOnRetry(Runnable r) {
        onRetry = r;
    }

    public void setOnOpenExternal(Runnable r) {
        onOpenExternal = r;
    }

    public void setLoading(boolean on, String movieTitle) {
        if (loadingFade != null) {
            loadingFade.stop();
            loadingFade = null;
        }
        if (on) {
            loading.setMovieTitle(movieTitle);
            loading.setOpacity(1);
            loading.setVisible(true);
            loading.start();
        } else if (loading.isVisible()) {
            loadingFade = new FadeTransition(Duration.millis(450), loading);
            loadingFade.setToValue(0);
            final FadeTransition ft = loadingFade;
            loadingFade.setOnFinished(e -> {
                if (loadingFade == ft) {
                    loading.setVisible(false);
                    loading.stop();
                    loadingFade = null;
                }
            });
            loadingFade.play();
        }
    }

    public void setBuffering(boolean on) {
        buffering.setVisible(on);
    }

    public void setError(String message) {
        boolean on = message != null && !message.isEmpty();
        errorText.setText(message == null ? "" : message);
        errorPanel.setVisible(on);
    }

    public void flash(String iconPath) {
        flashIcon.setContent(iconPath);
        flash.setScaleX(0.7);
        flash.setScaleY(0.7);
        flash.setOpacity(0);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(flash.opacityProperty(), 0.95),
                        new KeyValue(flash.scaleXProperty(), 0.7), new KeyValue(flash.scaleYProperty(), 0.7)),
                new KeyFrame(Duration.millis(520), new KeyValue(flash.opacityProperty(), 0, Interpolator.EASE_IN),
                        new KeyValue(flash.scaleXProperty(), 1.5, Interpolator.EASE_OUT),
                        new KeyValue(flash.scaleYProperty(), 1.5, Interpolator.EASE_OUT)));
        t.play();
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        double bw = w;
        double bh = h;

        // Standard 16:9 letterboxing to keep the video perfectly clear and uncropped
        if (w / h > 16.0 / 9.0) {
            bw = h * 16.0 / 9.0;
        } else {
            bh = w * 9.0 / 16.0;
        }

        double x = (w - bw) / 2;
        double y = (h - bh) / 2;

        place(web, x, y, bw, bh);
        place(clickCatcher, x, y, bw, bh);
        place(loading, x, y, bw, bh);
        place(errorPanel, x, y, bw, bh);
        flash.resize(80, 80);
        flash.relocate(x + (bw - 80) / 2, y + (bh - 80) / 2);
        buffering.autosize();
        buffering.relocate(x + 14, y + bh - buffering.getHeight() - 14);
    }

    private static void place(Node n, double x, double y, double w, double h) {
        n.resizeRelocate(x, y, w, h);
    }
}