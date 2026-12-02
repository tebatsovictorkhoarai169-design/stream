package com.example.groupassignment.controller;

import com.example.groupassignment.model.Movie;
import com.example.groupassignment.model.MovieCatalog;
import com.example.groupassignment.model.PlaybackStatus;
import com.example.groupassignment.model.PlayerModel;
import com.example.groupassignment.service.PlayerServer;
import com.example.groupassignment.service.SoundManager;
import com.example.groupassignment.service.SoundManager.Sfx;
import com.example.groupassignment.view.PlayerView;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.HostServices;
import javafx.concurrent.Worker;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.web.WebEngine;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Locale;

/**
 * Controller for the trailer player.
 *
 * <p>How playback works: the WebView loads our tiny local page (see {@link PlayerServer}) which embeds
 * the YouTube IFrame Player with its own controls hidden. Java sends commands by calling JavaScript
 * functions ({@code streamPlay()}, {@code streamSeek(t)} ...) and every 250 ms reads
 * {@code streamState()} to learn the state/time/duration, which it copies into the {@link PlayerModel}.
 * The {@link PlayerView} reacts to the model and shows the custom controls.
 */
public class PlayerController
{
    private static final long MIN_LOADING_MS = 1600;     // so the custom loading animation is always seen
    private static final long LOAD_TIMEOUT_MS = 18000;
    private static final String USER_AGENT = System.getProperty("stream.userAgent",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36");

    private final PlayerModel model;
    private final MovieCatalog catalog;
    private final PlayerServer server;
    private final SoundManager sound;
    private final HostServices hostServices;
    private final Stage stage;
    private final Navigator navigator;
    private final PlayerView view;
    private final WebEngine engine;
    private final Timeline poll;

    private long openedAt;
    private long readyAt;
    private boolean serverUp;

    public PlayerController(PlayerModel model, MovieCatalog catalog, PlayerServer server, SoundManager sound,
                            HostServices hostServices, Stage stage, Navigator navigator) {
        this.model = model;
        this.catalog = catalog;
        this.server = server;
        this.sound = sound;
        this.hostServices = hostServices;
        this.stage = stage;
        this.navigator = navigator;
        this.view = new PlayerView(model);
        this.engine = view.getEngine();
        engine.setUserAgent(USER_AGENT);

        poll = new Timeline(new KeyFrame(Duration.millis(250), e -> poll()));
        poll.setCycleCount(Animation.INDEFINITE);

        engine.getLoadWorker().stateProperty().addListener((o, a, state) -> {
            if (state == Worker.State.FAILED && model.getStatus() == PlaybackStatus.LOADING) {
                fail("The player page could not be loaded.");
            }
        });
        stage.fullScreenProperty().addListener((o, a, full) -> model.cinemaProperty().set(full));

        wireView();
    }

    public PlayerView getView()
    {
        return view;
    }

    private void wireView() {
        view.setOnBack(navigator::closePlayer);
        view.setOnTogglePlay(this::togglePlay);
        view.setOnSkip(this::skip);
        view.setOnSeek(this::seekFraction);
        view.setOnVolume(this::setVolume);
        view.setOnToggleMute(this::toggleMute);
        view.setOnToggleFullscreen(this::toggleFullscreen);
        view.setOnRetry(() -> {
            if (model.getMovie() != null) {
                open(model.getMovie());
            }
        });
        view.setOnOpenExternal(() -> {
            if (model.getMovie() != null) {
                hostServices.showDocument(model.getMovie().getYouTubeUrl());
            }
        });
        view.setOnSelectRelated(this::open);
    }

    // ---------------------------------------------------------------------------- open / close

    public void open(Movie movie) {
        model.begin(movie);
        view.setRelated(catalog.related(movie, 5));
        openedAt = System.currentTimeMillis();
        readyAt = 0;
        try {
            if (!serverUp) {
                server.start();
                serverUp = true;
            }
            engine.load(server.urlFor(movie.getTrailerId()));
            poll.play();
        } catch (IOException | RuntimeException e) {
            fail("Could not start the local player: " + e.getMessage());
        }
    }

    public void close() {
        poll.stop();
        engine.load("about:blank");   // stops playback and audio immediately
        if (stage.isFullScreen()) {
            stage.setFullScreen(false);
        }
        model.end();
    }

    // -------------------------------------------------------------------------------- polling

    private void poll() {
        PlaybackStatus status = model.getStatus();
        if (status == PlaybackStatus.ERROR || status == PlaybackStatus.IDLE) {
            return;
        }
        long now = System.currentTimeMillis();
        Object raw = js("streamState()");
        if (!(raw instanceof String)) {
            if (now - openedAt > LOAD_TIMEOUT_MS) {
                fail("YouTube did not respond. Check your internet connection and try again.");
            }
            return;
        }
        String[] p = ((String) raw).split("\\|", -1);
        if (p.length < 7) {
            return;
        }
        boolean ready = "1".equals(p[0]);
        int yt = parseInt(p[1], -2);
        double time = parseDouble(p[2]);
        double duration = parseDouble(p[3]);
        String err = p[6];

        if (!err.isEmpty()) {
            fail(describeError(err));
            return;
        }
        if (!ready) {
            if (now - openedAt > LOAD_TIMEOUT_MS)
            {
                fail("YouTube did not respond. Check your internet connection and try again.");
            }


            return;
        }
        if (readyAt == 0)
        {
            readyAt = now;
            pushVolume();
        }
        model.currentTimeProperty().set(time);

        if (duration > 0)
        {
            model.durationProperty().set(duration);
        }

        boolean minShown = now - openedAt >= MIN_LOADING_MS;
        switch (yt)
        {
            case 1 -> {                                   // playing
                if (minShown && status != PlaybackStatus.PLAYING) {
                    if (status == PlaybackStatus.LOADING) {
                        sound.play(Sfx.PLAY);
                    }
                    model.setStatus(PlaybackStatus.PLAYING);
                }
            }
            case 3 -> {                                   // buffering
                if (status == PlaybackStatus.PLAYING) {
                    model.setStatus(PlaybackStatus.BUFFERING);
                }
            }
            case 2 -> {                                   // paused
                if (minShown && status != PlaybackStatus.PAUSED) {
                    model.setStatus(PlaybackStatus.PAUSED);
                }
            }
            case 0 -> model.setStatus(PlaybackStatus.ENDED);
            default -> {                                  // unstarted / cued: autoplay may have been blocked
                if (status == PlaybackStatus.LOADING && now - readyAt > 4000 && minShown) {
                    js("streamPlay()");
                    if (now - readyAt > 7000) {
                        model.setStatus(PlaybackStatus.PAUSED);
                    }
                }
            }
        }
        if (yt == 1 && status == PlaybackStatus.BUFFERING) {
            model.setStatus(PlaybackStatus.PLAYING);
        }
    }

    private void fail(String message)
    {
        poll.stop();
        sound.play(Sfx.ERROR);
        model.fail(message);
    }

    private static String describeError(String code)
    {
        return switch (code.toUpperCase(Locale.ROOT))
        {
            case "YT100" -> "This trailer was removed or made private on YouTube.";
            case "YT101", "YT150" -> "The owner of this trailer does not allow it to be played inside other apps.";
            case "YT153" -> "YouTube rejected the embedded player (error 153).";
            case "YT2" -> "The trailer id in movies.csv is not a valid YouTube video id.";
            case "NET" -> "Could not reach YouTube. Check your internet connection and try again.";
            default -> "The trailer could not be played (" + code + ").";
        };
    }

    // ------------------------------------------------------------------------------- commands

    private void togglePlay() {
        switch (model.getStatus()) {
            case PLAYING, BUFFERING -> {
                js("streamPause()");
                model.setStatus(PlaybackStatus.PAUSED);
                sound.play(Sfx.PAUSE);
            }
            case PAUSED, LOADING -> {
                js("streamPlay()");
                if (model.getStatus() == PlaybackStatus.PAUSED) {
                    model.setStatus(PlaybackStatus.PLAYING);
                }
                sound.play(Sfx.PLAY);
            }
            case ENDED -> {
                js("streamSeek(0)");
                js("streamPlay()");
                model.setStatus(PlaybackStatus.PLAYING);
                sound.play(Sfx.PLAY);
            }
            default -> { }
        }
    }

    private void skip(int seconds) {
        double target = Math.max(0, model.getCurrentTime() + seconds);
        if (model.getDuration() > 0) {
            target = Math.min(target, model.getDuration() - 0.5);
        }
        js("streamSeek(" + target + ")");
        model.currentTimeProperty().set(target);
    }

    private void seekFraction(double fraction) {
        if (model.getDuration() <= 0) {
            return;
        }
        double target = fraction * model.getDuration();
        js("streamSeek(" + target + ")");
        model.currentTimeProperty().set(target);
        if (model.getStatus() == PlaybackStatus.ENDED) {
            js("streamPlay()");
            model.setStatus(PlaybackStatus.PLAYING);
        }
    }

    private void setVolume(double fraction) {
        model.volumeProperty().set(fraction);
        if (fraction > 0 && model.isMuted()) {
            model.mutedProperty().set(false);
        }
        pushVolume();
    }

    private void toggleMute() {
        model.mutedProperty().set(!model.isMuted());
        pushVolume();
    }

    private void pushVolume() {
        js("streamVolume(" + Math.round(model.getVolume() * 100) + ")");
        js("streamMute(" + model.isMuted() + ")");
    }

    /*private void pushVolume()
    {
        int vol = model.isMuted() ? 0 : (int) Math.round(model.getVolume() * 100);
        js("streamVolume(" + vol + ")");
        js("streamMute(" + model.isMuted() + ")");
    }*/

    private void toggleFullscreen() {
        stage.setFullScreenExitHint("Press ESC to leave full screen");
        stage.setFullScreen(!stage.isFullScreen());
    }

    /** Keyboard shortcuts while the player is open. Returns true when the key was used. */
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.K) {
            togglePlay();
        } else if (e.getCode() == KeyCode.LEFT) {
            skip(-10);
        } else if (e.getCode() == KeyCode.RIGHT) {
            skip(10);
        } else if (e.getCode() == KeyCode.M) {
            toggleMute();
        } else if (e.getCode() == KeyCode.F) {
            toggleFullscreen();
        } else if (e.getCode() == KeyCode.ESCAPE && !stage.isFullScreen()) {
            navigator.closePlayer();
        } else {
            return false;
        }
        return true;
    }

    // --------------------------------------------------------------------------------- helpers

    private Object js(String code) {
        try {
            return engine.executeScript(code);
        } catch (RuntimeException ex) {
            return null;      // page not ready yet / JS error: the next poll will retry
        }
    }

    private static int parseInt(String s, int fallback) {
        try {
            return (int) Math.round(Double.parseDouble(s));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static double parseDouble(String s) {
        try {
            double v = Double.parseDouble(s);
            return Double.isNaN(v) ? 0 : v;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void shutdown() {
        poll.stop();
        engine.load("about:blank");
        server.stop();
    }
}
