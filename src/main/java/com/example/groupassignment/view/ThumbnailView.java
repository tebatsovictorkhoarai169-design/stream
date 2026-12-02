package com.example.groupassignment.view;

import com.example.groupassignment.model.Movie;
import javafx.animation.FadeTransition;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.util.Duration;

import java.util.List;

/**
 * Picture of a movie that always "covers" its box (centre-cropped, like CSS object-fit: cover).
 * A generated poster sits underneath so the layout never shows an empty hole while loading / offline.
 */
final class ThumbnailView extends Region {
    private final PosterView poster;
    private final ImageView image = new ImageView();
    private final ThumbnailLoader.Quality quality;
    private Image shown;

    ThumbnailView(Movie movie, ThumbnailLoader.Quality quality) {
        this.quality = quality;
        poster = new PosterView(movie, quality == ThumbnailLoader.Quality.CARD);
        image.setOpacity(0);
        image.setSmooth(true);
        image.setManaged(false);
        image.setMouseTransparent(true);
        getChildren().addAll(poster, image);
        setMinSize(0, 0);
        tryLoad(ThumbnailLoader.candidates(movie, quality), 0);
    }

    private void tryLoad(List<String> urls, int index) {
        if (index >= urls.size()) {
            return;
        }
        Image img = ThumbnailLoader.get(urls.get(index));
        boolean[] settled = {false};
        Runnable evaluate = () -> {
            if (settled[0]) {
                return;
            }
            if (img.isError()) {
                settled[0] = true;
                tryLoad(urls, index + 1);
            } else if (img.getProgress() >= 1.0) {
                settled[0] = true;
                // YouTube answers a missing max-res thumbnail with a tiny grey placeholder
                if (quality == ThumbnailLoader.Quality.BACKDROP && img.getWidth() < 480) {
                    tryLoad(urls, index + 1);
                } else {
                    show(img);
                }
            }
        };
        if (img.isError() || img.getProgress() >= 1.0) {
            evaluate.run();
        } else {
            img.progressProperty().addListener((o, a, b) -> evaluate.run());
            img.errorProperty().addListener((o, a, b) -> evaluate.run());
        }
    }

    private void show(Image img) {
        shown = img;
        image.setImage(img);
        requestLayout();
        FadeTransition fade = new FadeTransition(Duration.millis(320), image);
        fade.setToValue(1);
        fade.play();
    }

    @Override
    protected void layoutChildren() {
        double w = getWidth();
        double h = getHeight();
        poster.resizeRelocate(0, 0, w, h);
        if (shown == null || w <= 0 || h <= 0) {
            return;
        }
        double iw = shown.getWidth();
        double ih = shown.getHeight();
        double sx = 0;
        double sy = 0;
        // 4:3 "hqdefault" frames carry black bars top & bottom: crop to the inner 16:9 picture
        if (Math.abs(iw - 480) < 1 && Math.abs(ih - 360) < 1) {
            sy = 45;
            ih = 270;
        }
        double target = w / h;
        double ratio = iw / ih;
        Rectangle2D viewport;
        if (ratio > target) {
            double vw = ih * target;
            viewport = new Rectangle2D(sx + (iw - vw) / 2, sy, vw, ih);
        } else {
            double vh = iw / target;
            viewport = new Rectangle2D(sx, sy + (ih - vh) / 2, iw, vh);
        }
        image.setViewport(viewport);
        image.setFitWidth(w);
        image.setFitHeight(h);
        image.setPreserveRatio(false);
        image.relocate(0, 0);
    }
}
