package com.example.groupassignment.view;

import com.example.groupassignment.model.Movie;
import com.example.groupassignment.util.Assets;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the picture for a movie. Order of preference:
 *  1. a local file assets/thumbs/&lt;youtubeId&gt;.jpg if the team dropped one in,
 *  2. YouTube's thumbnail CDN (loaded in the background, cached),
 * and the view falls back to a generated poster if neither works (e.g. offline).
 */
final class ThumbnailLoader {
    enum Quality { CARD, BACKDROP }

    private static final Map<String, Image> CACHE = new HashMap<>();

    private ThumbnailLoader() {
    }

    static List<String> candidates(Movie movie, Quality quality) {
        List<String> urls = new ArrayList<>();
        String local = "thumbs/" + movie.getTrailerId() + ".jpg";
        if (Assets.exists(local)) {
            urls.add(Assets.external(local));
        }
        if (quality == Quality.BACKDROP) {
            urls.add(movie.getThumbnailUrl("maxresdefault"));
            urls.add(movie.getThumbnailUrl("hqdefault"));
        } else {
            urls.add(movie.getThumbnailUrl("mqdefault"));
            urls.add(movie.getThumbnailUrl("hqdefault"));
        }
        return urls;
    }

    static Image get(String url) {
        return CACHE.computeIfAbsent(url, u -> new Image(u, 0, 0, true, true, true));
    }
}
