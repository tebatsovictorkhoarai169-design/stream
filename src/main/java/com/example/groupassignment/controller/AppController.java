package com.example.groupassignment.controller;

import com.example.groupassignment.model.AppModel;
import com.example.groupassignment.model.Movie;
import com.example.groupassignment.model.Screen;

import com.example.groupassignment.service.PlayerServer;
import com.example.groupassignment.service.SoundManager;
import com.example.groupassignment.service.SoundManager.Sfx;

import com.example.groupassignment.util.Assets;
import com.example.groupassignment.util.Theme;

import com.example.groupassignment.view.AppView;
import com.example.groupassignment.view.SplashView;
import com.example.groupassignment.view.UiEvent;

import javafx.application.HostServices;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;


public class AppController implements Navigator
{
    private final Stage stage;
    private final AppModel model;
    private final SoundManager sound;
    private final PlayerServer server = new PlayerServer();
    private final HomeController home;
    private final PlayerController player;
    private final SplashView splash = new SplashView();
    private final AppView view;

    // Constructor
    public AppController(Stage stage, HostServices hostServices, AppModel model)
    {
        this.stage = stage;
        this.model = model;

        //1. creates the sound manager & gives it the state (muted or not)
        this.sound = new SoundManager(model);
        //2. control home
        this.home = new HomeController(model, this);
        //3. gives the player the catalog and state
        this.player = new PlayerController(model.getPlayer(), model.getCatalog(), server, sound, hostServices, stage, this);
        //4. creates app view
        this.view = new AppView(model, home.getView(), player.getView(), splash);
    }

    public void start()
    {
        // main canvas
        Scene scene = new Scene(view, 1280, 760, Theme.BG);
        scene.getStylesheets().add(Assets.external("stream.css"));

        // sound effects
        view.addEventHandler(UiEvent.HOVER, e -> sound.play(Sfx.HOVER));
        view.addEventHandler(UiEvent.CLICK, e -> sound.play(Sfx.CLICK));
        view.addEventHandler(UiEvent.SWOOSH, e -> sound.play(Sfx.WHOOSH));
        view.addEventHandler(UiEvent.SCROLL, e -> sound.play(Sfx.SCROLL));

        // keyboard effect
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {if (model.getScreen() == Screen.PLAYER && player.handleKey(e)) {e.consume();}});

        stage.setTitle("STREAM");
        stage.getIcons().add(Assets.image("icon.png"));
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();

        // -------------- DOWN TOP
        model.setScreen(Screen.SPLASH); // tells the AppModel, we are on the splash screen
        sound.play(Sfx.STARTUP); // play startup sound

        // play splash animation, when it is finishes:
        splash.play(() -> {
            model.setScreen(Screen.HOME); //change the state to HOME
            home.start(); // HOME controller wake up
        });
    }
    // -------------------------- rewrite methods of parent class. NB: THEY ARE THE DOORWAY OF MEDIAPLAYER
    @Override
    public void openPlayer(Movie movie)
    {
        sound.play(Sfx.WHOOSH);
        model.setScreen(Screen.PLAYER);
        player.open(movie);
    }

    @Override
    public void closePlayer()
    {
        sound.play(Sfx.WHOOSH);
        model.setScreen(Screen.HOME);
        player.close();
    }

    public void shutdown() {
        player.shutdown();
    }
}
