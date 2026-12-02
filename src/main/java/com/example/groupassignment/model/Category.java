package com.example.groupassignment.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A genre row such as "Action": a name plus its movies. */
public final class Category
{
    private final String name;
    private final List<Movie> movies = new ArrayList<>();

    public Category(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void add(Movie movie) {
        movies.add(movie);
    }

    public List<Movie> getMovies() {
        return Collections.unmodifiableList(movies);
    }
}
