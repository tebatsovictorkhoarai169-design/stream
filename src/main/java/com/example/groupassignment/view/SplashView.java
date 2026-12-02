package com.example.groupassignment.view;

import com.example.groupassignment.util.Assets;
import com.example.groupassignment.util.Theme;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * Intro animation: film strips roll, a red glow blooms, the STREAM logo is wiped in from the left
 * with a light sweep across it, then the tagline fades in while a ribbon line fills. About 3 seconds.
 */
public class SplashView extends StackPane {
    private static final double LOGO_WIDTH = 560;

    private final FilmStrip top = new FilmStrip(42, 22, 16, 20, Color.web("#121216"), Color.web("#0A0A0C"));
    private final FilmStrip bottom = new FilmStrip(42, 22, 16, 20, Color.web("#121216"), Color.web("#0A0A0C"));
    private final Circle glow = new Circle(300);
    private final ImageView logo = new ImageView();
    private final Rectangle reveal = new Rectangle();
    private final Rectangle sweep = new Rectangle(70, 0);
    private final Label tagline = new Label("WATCH THE TRAILER.  FEEL THE STORY.");
    private final Rectangle progress = new Rectangle(0, 3, Theme.ribbonHorizontal());

    public SplashView() {
        setBackground(new Background(new BackgroundFill(Theme.BG, CornerRadii.EMPTY, javafx.geometry.Insets.EMPTY)));

        glow.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 26, 26, 0.38)), new Stop(1, Color.rgb(255, 26, 26, 0))));
        glow.setOpacity(0);
        glow.setMouseTransparent(true);

        Image img = Assets.image("logo.png");
        logo.setImage(img);
        logo.setFitWidth(LOGO_WIDTH);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        double logoHeight = LOGO_WIDTH * img.getHeight() / img.getWidth();

        sweep.setHeight(logoHeight * 1.6);
        sweep.setRotate(20);
        sweep.setLayoutY(-logoHeight * 0.3);
        sweep.setX(-140);
        sweep.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 255, 255, 0)),
                new Stop(0.5, Color.rgb(255, 255, 255, 0.55)),
                new Stop(1, Color.rgb(255, 255, 255, 0))));
        Pane logoLayer = new Pane(logo, sweep);
        logoLayer.setPrefSize(LOGO_WIDTH, logoHeight);
        logoLayer.setMaxSize(LOGO_WIDTH, logoHeight);
        logoLayer.setMinSize(LOGO_WIDTH, logoHeight);
        reveal.setHeight(logoHeight);
        reveal.setWidth(0);
        logoLayer.setClip(reveal);
        logoLayer.setOpacity(0);

        tagline.setFont(Theme.display(14));
        tagline.setTextFill(Theme.MUTED);
        tagline.setOpacity(0);

        StackPane bar = new StackPane();
        Rectangle barTrack = new Rectangle(340, 3, Color.rgb(255, 255, 255, 0.10));
        bar.getChildren().addAll(barTrack, progress);
        bar.setMaxSize(340, 3);
        StackPane.setAlignment(progress, Pos.CENTER_LEFT);
        bar.setOpacity(0);

        VBox column = new VBox(26, logoLayer, tagline, bar);
        column.setAlignment(Pos.CENTER);
        column.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        StackPane.setAlignment(top, Pos.TOP_CENTER);
        StackPane.setAlignment(bottom, Pos.BOTTOM_CENTER);
        getChildren().addAll(glow, top, bottom, column);
        setUserData(new Object[]{logoLayer, bar});
    }

    /** Runs the intro; {@code onFinished} is invoked once the fade-out has completed. */
    public void play(Runnable onFinished) {
        Object[] parts = (Object[]) getUserData();
        Pane logoLayer = (Pane) parts[0];
        StackPane bar = (StackPane) parts[1];

        top.play(true, Duration.millis(700));
        bottom.play(false, Duration.millis(700));

        Timeline glowIn = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glow.opacityProperty(), 0), new KeyValue(glow.scaleXProperty(), 0.6), new KeyValue(glow.scaleYProperty(), 0.6)),
                new KeyFrame(Duration.millis(1100), new KeyValue(glow.opacityProperty(), 1, Interpolator.EASE_OUT), new KeyValue(glow.scaleXProperty(), 1.1, Interpolator.EASE_OUT), new KeyValue(glow.scaleYProperty(), 1.1, Interpolator.EASE_OUT)));

        logoLayer.setScaleX(0.9);
        logoLayer.setScaleY(0.9);
        Timeline logoIn = new Timeline(
                new KeyFrame(Duration.millis(500), new KeyValue(logoLayer.opacityProperty(), 0), new KeyValue(reveal.widthProperty(), 0), new KeyValue(logoLayer.scaleXProperty(), 0.9), new KeyValue(logoLayer.scaleYProperty(), 0.9)),
                new KeyFrame(Duration.millis(1050), new KeyValue(logoLayer.opacityProperty(), 1, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(1500), new KeyValue(reveal.widthProperty(), LOGO_WIDTH + 20, Interpolator.EASE_OUT), new KeyValue(logoLayer.scaleXProperty(), 1, Interpolator.EASE_OUT), new KeyValue(logoLayer.scaleYProperty(), 1, Interpolator.EASE_OUT)));

        Timeline light = new Timeline(
                new KeyFrame(Duration.millis(1350), new KeyValue(sweep.xProperty(), -140)),
                new KeyFrame(Duration.millis(2050), new KeyValue(sweep.xProperty(), LOGO_WIDTH + 120, Interpolator.EASE_BOTH)));

        Timeline tag = new Timeline(
                new KeyFrame(Duration.millis(1500), new KeyValue(tagline.opacityProperty(), 0), new KeyValue(tagline.translateYProperty(), 10)),
                new KeyFrame(Duration.millis(2000), new KeyValue(tagline.opacityProperty(), 1, Interpolator.EASE_OUT), new KeyValue(tagline.translateYProperty(), 0, Interpolator.EASE_OUT)));

        Timeline fill = new Timeline(
                new KeyFrame(Duration.millis(300), new KeyValue(bar.opacityProperty(), 0), new KeyValue(progress.widthProperty(), 0)),
                new KeyFrame(Duration.millis(500), new KeyValue(bar.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(2700), new KeyValue(progress.widthProperty(), 340, Interpolator.EASE_BOTH)));

        FadeTransition out = new FadeTransition(Duration.millis(450), this);
        out.setDelay(Duration.millis(3000));
        out.setToValue(0);
        out.setOnFinished(e -> {
            top.stop();
            bottom.stop();
            onFinished.run();
        });

        new ParallelTransition(glowIn, logoIn, light, tag, fill, out).play();
    }
}
