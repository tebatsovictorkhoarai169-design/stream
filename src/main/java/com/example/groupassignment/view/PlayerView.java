package com.example.groupassignment.view;

import com.example.groupassignment.model.Movie;
import com.example.groupassignment.model.PlaybackStatus;
import com.example.groupassignment.model.PlayerModel;
import com.example.groupassignment.util.Assets;
import com.example.groupassignment.util.Theme;
import com.example.groupassignment.util.TimeFormat;
import javafx.animation.FadeTransition;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.web.WebEngine;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;


public class PlayerView extends StackPane {
    private final PlayerModel model;
    private final VideoStage stage = new VideoStage();

    private final HBox topBar = new HBox();
    private final VBox details; // Extracted to class level so fullscreen can hide it

    private final IconButton playButton = new IconButton(Theme.Icon.PLAY, 30);
    private final CustomButton back10 = new CustomButton("-10s", CustomButton.Kind.CHIP);
    private final CustomButton fwd10 = new CustomButton("+10s", CustomButton.Kind.CHIP);
    private final Label timeLabel = new Label("0:00 / 0:00");
    private final ProgressSlider seek = new ProgressSlider(300);
    private final IconButton volumeButton = new IconButton(Theme.Icon.VOLUME, 24);
    private final ProgressSlider volume = new ProgressSlider(90);
    private final IconButton fullscreenButton = new IconButton(Theme.Icon.FULLSCREEN, 24);
    private final HBox bottomControls;

    private final Label title = new Label();
    private final Label rating = new Label();
    private final Label metaLine = new Label();
    private final Label genre = new Label();
    private final Label synopsis = new Label();

    private final VBox relatedSidebar = new VBox(16);
    private final VBox relatedList = new VBox(16);
    private final CustomButton toggleSidebarBtn;

    private Runnable onTogglePlay = () -> { };
    private Runnable onBack = () -> { };
    private Runnable onToggleMute = () -> { };
    private Runnable onToggleFullscreen = () -> { };
    private IntConsumer onSkip = s -> { };
    private DoubleConsumer onSeek = f -> { };
    private DoubleConsumer onVolume = f -> { };
    private Consumer<Movie> onSelectRelated = m -> { };

    public PlayerView(PlayerModel model) {
        this.model = model;
        setBackground(Background.EMPTY);

        // ---- top bar ------------------------------------------------------------------------
        CustomButton backButton = new CustomButton("BACK", Theme.Icon.BACK, CustomButton.Kind.GHOST);
        backButton.setOnAction(() -> onBack.run());
        Label screening = new Label("\u25C8  NOW SCREENING");
        screening.setFont(Theme.ui(FontWeight.EXTRA_BOLD, 11));
        screening.setTextFill(Theme.GOLD);

        ImageView logo = new ImageView(Assets.image("logo.png"));
        logo.setFitHeight(30);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);

        toggleSidebarBtn = new CustomButton("HIDE UP NEXT", Theme.Icon.ICON_EYE, CustomButton.Kind.GHOST);
        toggleSidebarBtn.setOnAction(this::toggleSidebar);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(backButton, screening, spacer, toggleSidebarBtn, logo);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setSpacing(16);
        topBar.setPadding(new Insets(14, 32, 10, 32));

        // ---- bottom control bar -------------------------------------------------------------
        playButton.setOnAction(() -> onTogglePlay.run());
        timeLabel.setFont(Theme.ui(FontWeight.BOLD, 13));
        timeLabel.setTextFill(Theme.WHITE);
        timeLabel.setMinWidth(104);
        seek.setOnCommit(f -> onSeek.accept(f));
        HBox.setHgrow(seek, Priority.ALWAYS);
        seek.setMaxWidth(Double.MAX_VALUE);
        volumeButton.setOnAction(() -> onToggleMute.run());
        volume.setOnCommit(f -> onVolume.accept(f));
        volume.setMinWidth(90);
        volume.setPrefWidth(90);
        volume.setMaxWidth(90);
        fullscreenButton.setOnAction(() -> onToggleFullscreen.run());

        bottomControls = new HBox(16, playButton, timeLabel, seek, volumeButton, volume, fullscreenButton);
        bottomControls.setAlignment(Pos.CENTER_LEFT);
        bottomControls.setPadding(new Insets(16, 24, 16, 24));

        bottomControls.setBackground(new Background(new BackgroundFill(
                new LinearGradient(0, 1, 0, 0, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(15, 10, 12, 0.95)),
                        new Stop(0.8, Color.rgb(15, 10, 12, 0.5)),
                        new Stop(1, Color.TRANSPARENT)),
                CornerRadii.EMPTY, Insets.EMPTY)));

        // ---- Floating Skip Buttons ----------------------------------------------------------
        back10.setOnAction(() -> onSkip.accept(-10));
        fwd10.setOnAction(() -> onSkip.accept(10));

        StackPane skipLeft = new StackPane(back10);
        skipLeft.setPadding(new Insets(0, 0, 0, 32));
        StackPane.setAlignment(skipLeft, Pos.CENTER_LEFT);

        StackPane skipRight = new StackPane(fwd10);
        skipRight.setPadding(new Insets(0, 32, 0, 0));
        StackPane.setAlignment(skipRight, Pos.CENTER_RIGHT);

        // ---- stage & video layout -----------------------------------------------------------
        stage.setOnClick(() -> onTogglePlay.run());
        VBox.setVgrow(stage, Priority.ALWAYS);

        BorderPane videoOverlay = new BorderPane();
        videoOverlay.setCenter(stage);
        videoOverlay.setBottom(bottomControls);
        videoOverlay.setLeft(skipLeft);
        videoOverlay.setRight(skipRight);

        StackPane stageArea = new StackPane(videoOverlay);

        // Auto-hide all controls when the mouse leaves
        FadeTransition hideControls = new FadeTransition(Duration.millis(300), bottomControls);
        hideControls.setToValue(0.0);
        FadeTransition showControls = new FadeTransition(Duration.millis(300), bottomControls);
        showControls.setToValue(1.0);

        FadeTransition hideLeft = new FadeTransition(Duration.millis(300), skipLeft);
        hideLeft.setToValue(0.0);
        FadeTransition showLeft = new FadeTransition(Duration.millis(300), skipLeft);
        showLeft.setToValue(1.0);

        FadeTransition hideRight = new FadeTransition(Duration.millis(300), skipRight);
        hideRight.setToValue(0.0);
        FadeTransition showRight = new FadeTransition(Duration.millis(300), skipRight);
        showRight.setToValue(1.0);

        stageArea.setOnMouseEntered(e -> {
            showControls.playFromStart();
            showLeft.playFromStart();
            showRight.playFromStart();
        });
        stageArea.setOnMouseExited(e -> {
            hideControls.playFromStart();
            hideLeft.playFromStart();
            hideRight.playFromStart();
        });

        // ---- details below the video (CENTERED) --------------------------------------------
        title.setFont(Theme.display(26));
        title.setTextFill(Theme.WHITE);
        title.setWrapText(true);
        title.setTextAlignment(TextAlignment.CENTER);

        rating.setFont(Theme.ui(FontWeight.EXTRA_BOLD, 12));
        rating.setTextFill(Color.web("#17110F"));
        rating.setPadding(new Insets(2, 7, 2, 7));
        rating.setBackground(new Background(new BackgroundFill(
                Theme.ribbonHorizontal(), new CornerRadii(4), Insets.EMPTY)));

        metaLine.setFont(Theme.ui(FontWeight.BOLD, 13.5));
        metaLine.setTextFill(Theme.WHITE);

        genre.setFont(Theme.ui(FontWeight.EXTRA_BOLD, 11.5));
        genre.setTextFill(Color.web("#17110F"));
        genre.setPadding(new Insets(3, 10, 3, 10));
        genre.setBackground(new Background(new BackgroundFill(
                Theme.ribbonHorizontal(), new CornerRadii(5), Insets.EMPTY)));

        HBox metaRow = new HBox(10, rating, metaLine, genre);
        metaRow.setAlignment(Pos.CENTER);

        synopsis.setFont(Theme.ui(FontWeight.NORMAL, 14.5));
        synopsis.setTextFill(Color.rgb(248, 242, 239, 0.9));
        synopsis.setWrapText(true);
        synopsis.setLineSpacing(3);
        synopsis.setTextAlignment(TextAlignment.CENTER);

        details = new VBox(14, title, metaRow, synopsis);
        details.setAlignment(Pos.CENTER);
        details.setPadding(new Insets(20, 64, 32, 64));

        VBox leftColumn = new VBox(0, stageArea, details);
        VBox.setVgrow(stageArea, Priority.ALWAYS);
        VBox.setVgrow(leftColumn, Priority.ALWAYS);

        Rectangle leftClip = new Rectangle();
        leftClip.setArcWidth(24);
        leftClip.setArcHeight(24);
        leftClip.widthProperty().bind(leftColumn.widthProperty());
        leftClip.heightProperty().bind(leftColumn.heightProperty());
        leftColumn.setClip(leftClip);

        // ---- right sidebar (Up Next) -------------------------------------------------------
        Rectangle marker = new Rectangle(5, 18);
        marker.setArcWidth(5);
        marker.setArcHeight(5);
        marker.setFill(Theme.ribbon());

        Label upNext = new Label("MORE FROM THIS GENRE");
        upNext.setFont(Theme.display(16));
        upNext.setTextFill(Theme.WHITE);
        HBox upNextRow = new HBox(10, marker, upNext);
        upNextRow.setAlignment(Pos.CENTER_LEFT);

        ScrollPane relatedScroll = new ScrollPane(relatedList);
        relatedScroll.setFitToWidth(true);
        relatedScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        relatedScroll.getStyleClass().add("stream-scroll");
        relatedScroll.setFocusTraversable(false);
        VBox.setVgrow(relatedScroll, Priority.ALWAYS);

        relatedSidebar.getChildren().addAll(upNextRow, relatedScroll);
        relatedSidebar.setPadding(new Insets(24, 32, 24, 16));
        relatedSidebar.setPrefWidth(340);
        relatedSidebar.setMinWidth(340);
        relatedSidebar.setMaxWidth(340);
        relatedSidebar.setStyle("-fx-border-color: rgba(240,182,79,0.15); -fx-border-width: 0 0 0 1;");

        HBox contentArea = new HBox(leftColumn, relatedSidebar);
        HBox.setHgrow(leftColumn, Priority.ALWAYS);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        VBox root = new VBox(topBar, contentArea);
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        getChildren().add(root);

        bindModel();
    }

    public WebEngine getEngine() { return stage.getWebView().getEngine(); }
    public VideoStage getStage() { return stage; }
    public void setOnTogglePlay(Runnable r) { onTogglePlay = r; }
    public void setOnBack(Runnable r) { onBack = r; }
    public void setOnToggleMute(Runnable r) { onToggleMute = r; }
    public void setOnToggleFullscreen(Runnable r) { onToggleFullscreen = r; }
    public void setOnSkip(IntConsumer c) { onSkip = c; }
    public void setOnSeek(DoubleConsumer c) { onSeek = c; }
    public void setOnVolume(DoubleConsumer c) { onVolume = c; }
    public void setOnSelectRelated(Consumer<Movie> c) { onSelectRelated = c; }
    public void setOnRetry(Runnable r) { stage.setOnRetry(r); }
    public void setOnOpenExternal(Runnable r) { stage.setOnOpenExternal(r); }

    public void setRelated(List<Movie> movies) {
        relatedList.getChildren().clear();
        for (Movie m : movies) {
            relatedList.getChildren().add(new RelatedItemView(m, mm -> onSelectRelated.accept(mm)));
        }
    }

    private void toggleSidebar() {
        boolean show = !relatedSidebar.isVisible();
        relatedSidebar.setVisible(show);
        relatedSidebar.setManaged(show);
        toggleSidebarBtn.setText(show ? "HIDE UP NEXT" : "SHOW UP NEXT");
    }

    private void bindModel() {
        model.movieProperty().addListener((o, a, m) -> showMovie(m));
        model.statusProperty().addListener((o, was, is) -> {
            boolean loading = is == PlaybackStatus.LOADING;
            stage.setLoading(loading, model.getMovie() == null ? "" : model.getMovie().getTitle());
            stage.setBuffering(is == PlaybackStatus.BUFFERING);
            stage.setError(is == PlaybackStatus.ERROR ? model.errorMessageProperty().get() : "");
            playButton.setIcon(is == PlaybackStatus.PLAYING || is == PlaybackStatus.BUFFERING ? Theme.Icon.PAUSE
                    : is == PlaybackStatus.ENDED ? Theme.Icon.REPLAY : Theme.Icon.PLAY);
            if (was == PlaybackStatus.PLAYING && is == PlaybackStatus.PAUSED) {
                stage.flash(Theme.Icon.PAUSE);
            } else if (was == PlaybackStatus.PAUSED && is == PlaybackStatus.PLAYING) {
                stage.flash(Theme.Icon.PLAY);
            }
        });
        ChangeListener<Number> clock = (o, a, b) -> refreshClock();
        model.currentTimeProperty().addListener(clock);
        model.durationProperty().addListener(clock);
        model.volumeProperty().addListener((o, a, b) -> volume.setValue(model.isMuted() ? 0 : b.doubleValue()));

        model.mutedProperty().addListener((o, a, muted) -> {
            volumeButton.setIcon(muted ? Theme.Icon.MUTE : Theme.Icon.VOLUME);
            volume.setValue(muted ? 0 : model.getVolume());
        });
        volume.setValue(model.getVolume());

        // Hides all UI elements (including the details text) when going fullscreen
        model.cinemaProperty().addListener((o, a, cinema) -> {
            topBar.setVisible(!cinema);
            topBar.setManaged(!cinema);
            relatedSidebar.setVisible(!cinema);
            relatedSidebar.setManaged(!cinema);
            details.setVisible(!cinema); // Hide the text
            details.setManaged(!cinema); // Collapse the space it occupied
            fullscreenButton.setIcon(cinema ? Theme.Icon.FULLSCREEN_EXIT : Theme.Icon.FULLSCREEN);
        });
    }

    private void showMovie(Movie m) {
        if (m == null) {
            return;
        }
        title.setText(m.getTitle().toUpperCase());
        rating.setText(m.getRating());
        metaLine.setText(m.getYear() + "  \u2022  " + m.getRuntimeText());
        genre.setText(m.getCategory().toUpperCase());
        synopsis.setText(m.getSynopsis());
    }

    private void refreshClock() {
        double cur = model.getCurrentTime();
        double dur = model.getDuration();
        timeLabel.setText(TimeFormat.clock(cur) + " / " + TimeFormat.clock(dur));
        seek.setValue(dur > 0 ? cur / dur : 0);
    }
}