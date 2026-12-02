package com.example.groupassignment.view;

import com.example.groupassignment.model.AppModel;
import com.example.groupassignment.model.Screen;
import com.example.groupassignment.util.Theme;
import javafx.animation.FadeTransition;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.util.Duration;

/** Root of the scene graph: stacks the splash, home and player layers and cross-fades between them. */
public class AppView extends StackPane {
    private final HomeView home;
    private final PlayerView player;
    private final SplashView splash;

    public AppView(AppModel model, HomeView home, PlayerView player, SplashView splash) {
        this.home = home;
        this.player = player;
        this.splash = splash;
        setBackground(new Background(new BackgroundFill(Theme.BG, CornerRadii.EMPTY, Insets.EMPTY)));
        home.setVisible(false);
        player.setVisible(false);
        player.setOpacity(0);
        getChildren().addAll(home, player, splash);
        model.screenProperty().addListener((o, a, b) -> {
            switch (b) {
                case HOME -> {
                    show(home);
                    hide(player);
                    hide(splash);
                }
                case PLAYER -> {
                    show(player);
                    hide(home);
                }
                case SPLASH -> show(splash);
            }
        });
    }

    private void show(Node n) {
        n.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(380), n);
        ft.setToValue(1);
        ft.play();
    }

    private void hide(Node n) {
        if (!n.isVisible()) {
            return;
        }
        FadeTransition ft = new FadeTransition(Duration.millis(380), n);
        ft.setToValue(0);
        ft.setOnFinished(e -> n.setVisible(false));
        ft.play();
    }
}
