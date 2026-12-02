package com.example.groupassignment.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Everything the app can show: categories, featured titles, search and "related" lookups. */
public final class MovieCatalog {
    private final List<Category> categories;
    private final List<Movie> featured = new ArrayList<>();

    public MovieCatalog(List<Category> categories) {
        this.categories = new ArrayList<>(categories);
        for (Category c : categories) {
            for (Movie m : c.getMovies()) {
                if (m.isFeatured()) {
                    featured.add(m);
                }
            }
        }
        if (featured.isEmpty() && !categories.isEmpty() && !categories.get(0).getMovies().isEmpty()) {
            featured.add(categories.get(0).getMovies().get(0));
        }
    }

    public List<Category> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public List<Movie> getFeatured() {
        return Collections.unmodifiableList(featured);
    }

    public List<String> getCategoryNames() {
        List<String> names = new ArrayList<>();
        for (Category c : categories) {
            names.add(c.getName());
        }
        return names;
    }

    /** Case-insensitive match on title, genre or year. */
    public List<Movie> search(String query) {
        List<Movie> hits = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return hits;
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        for (Category c : categories) {
            for (Movie m : c.getMovies()) {
                if (m.getTitle().toLowerCase(Locale.ROOT).contains(q)
                        || m.getCategory().toLowerCase(Locale.ROOT).contains(q)
                        || String.valueOf(m.getYear()).contains(q)) {
                    hits.add(m);
                }
            }
        }
        return hits;
    }

    /** Movies from the same genre first (in catalog order), used for the "Up next" list. */
    public List<Movie> related(Movie movie, int limit) {
        List<Movie> result = new ArrayList<>();
        for (Category c : categories) {
            if (c.getName().equals(movie.getCategory())) {
                for (Movie m : c.getMovies()) {
                    if (m != movie && result.size() < limit) {
                        result.add(m);
                    }
                }
            }
        }
        return result;
    }
}
