package com.example.groupassignment.controller;

import com.example.groupassignment.model.AppModel;
import com.example.groupassignment.model.Movie;

import com.example.groupassignment.view.HomeView;
import com.example.groupassignment.view.MovieActionListener;
import com.example.groupassignment.view.UiEvent;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class HomeController implements MovieActionListener
{
    private final AppModel model;
    private final Navigator navigator;
    private final HomeView view;
    private final Timeline heroTimer;

    public HomeController(AppModel model, Navigator navigator)
    {
        this.model = model;
        this.navigator = navigator;
        this.view = new HomeView(model, this);

        // setting up the HERO timer
        int heroCount = model.getCatalog().getFeatured().size();
        heroTimer = new Timeline(new KeyFrame(Duration.seconds(9),
                e ->
                {
                    if (heroCount > 0) {model.heroIndexProperty().set((model.heroIndexProperty().get() + 1) % heroCount);} //keep looping hero images
                }));

        heroTimer.setCycleCount(Animation.INDEFINITE); // loop forever

        wireSideBar(); // connect the buttons
        wireHero(); // connect the banner

        model.screenProperty().addListener((o, a, screen) ->
        {
            if (screen == com.example.groupassignment.model.Screen.HOME && heroCount > 1) {heroTimer.play();}// if we are on the homescreen, start the 9 sec timer
            else {heroTimer.pause();} // if we go to the playerscreen, pause the timer
        });
    }

    public HomeView getView() {return view;}

    @Override
    public void onMovieSelected(Movie movie) {navigator.openPlayer(movie);} // responsible to know when you have click card and go in to mediaplayer

    private void wireSideBar()
    {
        var sidebar = view.getSidebar();

        // Home Button -> Shows Hero Banner
        sidebar.setOnHome(() ->
        {
            model.searchQueryProperty().set("");       // 1. Clear the search bar.
            model.activeNavProperty().set("Home");     // 2. Highlight "Home" in the sidebar.
            view.setTrendingMode(false);               // 3. Show the big Hero Banner (hide Trending).
            view.scrollToTop();                        // 4. Scroll all the way up.
        });

        // Trending Button -> Hides Hero, Shows Gold "Trending" Badge
        sidebar.setOnTrending(() ->
        {
            model.searchQueryProperty().set("");       // 1. Clear the search bar.
            model.activeNavProperty().set("Trending"); // 2. Highlight "Trending" in the sidebar.
            view.setTrendingMode(true);                // 3. Hide the Hero Banner (show the Gold Trending pill).
            view.scrollToTop();                        // 4. Scroll all the way up.
        });

        // category button e.g., "action"
        sidebar.setOnCategory((String name) ->
        {
            model.searchQueryProperty().set("");        // 1. clear the search bar

            String categoryToScrollTo = name;
            if (name.equalsIgnoreCase("x")) {categoryToScrollTo = "y";}
            else if (name.equalsIgnoreCase("y")) {categoryToScrollTo = "x";}

            model.activeNavProperty().set(name);        // 2. Highlight the button they actually clicked
            view.setTrendingMode(false);

            final String finalCategory = categoryToScrollTo;
            javafx.application.Platform.runLater(() -> view.scrollToCategory(finalCategory));
        });

        //mute button [straight to playerview and homeview]
        sidebar.setOnToggleMute(() -> model.mutedProperty().set(!model.isMuted()));
    }

    //play button
    private void wireHero()
    {
        var hero = view.getHero();
        hero.setOnPlay(this::onMovieSelected);

        // the dots
        hero.setOnSelect((int i) -> {
            model.heroIndexProperty().set(i);
            heroTimer.playFromStart();
        });
    }

    public void start()
    {
        if (model.getCatalog().getFeatured().size() > 1) {heroTimer.play();}
    }

    public void fireSwoosh() {
        UiEvent.fire(view, UiEvent.SWOOSH);
    }
}