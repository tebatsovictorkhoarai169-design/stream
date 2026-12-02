package com.example.groupassignment.service;

import com.example.groupassignment.model.AppModel;
import javafx.scene.media.AudioClip;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/**
 * Plays the app's sound effects. Clips are synthesised once at start-up, written to a temp folder
 * and loaded as {@link AudioClip}s (low-latency, can overlap). Honours the mute switch in the model.
 * If the machine has no audio device the manager silently turns itself off.
 */
public final class SoundManager {

    public enum Sfx {
        STARTUP(0.9), HOVER(0.35), CLICK(0.6), WHOOSH(0.55), SCROLL(0.45), PLAY(0.6), PAUSE(0.6), ERROR(0.6);

        private final double volume;

        Sfx(double volume) {
            this.volume = volume;
        }
    }

    private final AppModel model;
    private final Map<Sfx, AudioClip> clips = new EnumMap<>(Sfx.class);
    private final Map<Sfx, Long> lastPlayed = new EnumMap<>(Sfx.class);

    public SoundManager(AppModel model) {
        this.model = model;
        try {
            Path dir = Files.createTempDirectory("stream-sfx");
            dir.toFile().deleteOnExit();
            register(dir, Sfx.STARTUP, SoundSynth.startup());
            register(dir, Sfx.HOVER, SoundSynth.hover());
            register(dir, Sfx.CLICK, SoundSynth.click());
            register(dir, Sfx.WHOOSH, SoundSynth.whoosh());
            register(dir, Sfx.SCROLL, SoundSynth.scroll());
            register(dir, Sfx.PLAY, SoundSynth.play());
            register(dir, Sfx.PAUSE, SoundSynth.pause());
            register(dir, Sfx.ERROR, SoundSynth.error());
        } catch (IOException | RuntimeException e) {
            System.err.println("[STREAM] Sound effects disabled: " + e.getMessage());
        }
    }

    private void register(Path dir, Sfx sfx, byte[] wav) {
        try {
            Path file = dir.resolve(sfx.name().toLowerCase() + ".wav");
            Files.write(file, wav);
            file.toFile().deleteOnExit();
            clips.put(sfx, new AudioClip(file.toUri().toString()));
        } catch (IOException | RuntimeException | LinkageError e) {
            System.err.println("[STREAM] Could not load sound " + sfx + ": " + e.getMessage());
        }
    }

    public void play(Sfx sfx) {
        AudioClip clip = clips.get(sfx);
        if (clip == null || model.isMuted()) {
            return;
        }
        long now = System.currentTimeMillis();
        long minGap = sfx == Sfx.HOVER ? 60 : sfx == Sfx.SCROLL ? 120 : 0;
        Long last = lastPlayed.get(sfx);
        if (last != null && now - last < minGap) {
            return;
        }
        lastPlayed.put(sfx, now);
        try {
            clip.play(sfx.volume);
        } catch (RuntimeException ignored) {
            // no audio device - ignore
        }
    }
}
