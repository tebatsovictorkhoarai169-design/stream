package com.example.groupassignment.model;

import javafx.beans.property.*;

/**
 * Observable state of the trailer player. The PlayerController writes to it (from YouTube's
 * reported state and from user input) and the PlayerView simply reacts to changes.
 */
public final class PlayerModel {
    private final ObjectProperty<Movie> movie = new SimpleObjectProperty<>();
    private final ObjectProperty<PlaybackStatus> status = new SimpleObjectProperty<>(PlaybackStatus.IDLE);
    private final DoubleProperty currentTime = new SimpleDoubleProperty();
    private final DoubleProperty duration = new SimpleDoubleProperty();
    private final DoubleProperty volume = new SimpleDoubleProperty(0.8);
    private final BooleanProperty muted = new SimpleBooleanProperty(false);
    private final BooleanProperty cinema = new SimpleBooleanProperty(false);
    private final StringProperty errorMessage = new SimpleStringProperty("");

    public ObjectProperty<Movie> movieProperty() {
        return movie;
    }

    public ObjectProperty<PlaybackStatus> statusProperty() {
        return status;
    }

    public DoubleProperty currentTimeProperty() {
        return currentTime;
    }

    public DoubleProperty durationProperty() {return duration;}

    public DoubleProperty volumeProperty() {
        return volume;
    }

    public BooleanProperty mutedProperty() {
        return muted;
    }

    public BooleanProperty cinemaProperty() {
        return cinema;
    }

    public StringProperty errorMessageProperty() {
        return errorMessage;
    }

    public Movie getMovie() {
        return movie.get();
    }

    public PlaybackStatus getStatus() {
        return status.get();
    }

    public void setStatus(PlaybackStatus s) {
        status.set(s);
    }

    public double getCurrentTime() {
        return currentTime.get();
    }

    public double getDuration() {
        return duration.get();
    }

    public double getVolume() {
        return volume.get();
    }

    public boolean isMuted() {
        return muted.get();
    }

    /** Prepare the model for a freshly opened trailer. */
    public void begin(Movie m) {
        errorMessage.set("");
        currentTime.set(0);
        duration.set(0);
        status.set(PlaybackStatus.LOADING);
        movie.set(m);
    }

    public void fail(String message) {
        errorMessage.set(message);
        status.set(PlaybackStatus.ERROR);
    }

    public void end() {
        status.set(PlaybackStatus.IDLE);
        cinema.set(false);
    }
}
