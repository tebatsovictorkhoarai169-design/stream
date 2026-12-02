package com.example.groupassignment.model;

import com.example.groupassignment.util.TimeFormat;

// One movie / trailer. Immutable (unchangeble) data holder (the "M" of MVC knows nothing about the UI).
public final class Movie
{
    private final String title;
    private final String category;
    private final int year;
    private final String rating;
    private final int minutes;
    private final String trailerId;
    private final boolean featured;
    private final String synopsis;

    public Movie(String title, String category, int year, String rating, int minutes, String trailerId, boolean featured, String synopsis)
    {
        this.title = title;
        this.category = category;
        this.year = year;
        this.rating = rating;
        this.minutes = minutes;
        this.trailerId = trailerId;
        this.featured = featured;
        this.synopsis = synopsis;
    }

    // -------------> GETTERS
    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public int getYear() {
        return year;
    }

    public String getRating() {
        return rating;
    }

    public int getMinutes() {
        return minutes;
    }

    public String getTrailerId() {
        return trailerId;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public String getRuntimeText() {
        return TimeFormat.runtime(minutes);
    }

    public String getMetaLine() {return year + "  \u2022  " + rating + "  \u2022  " + getRuntimeText();} // "e.g., 2026  •  PG-13  •  2h 10m"

    public String getYouTubeUrl() {return "https://www.youtube.com/watch?v=" + trailerId;} // link to watch the video on YouTube e.g., https://www.youtube.com/watch?v=EXeTwQWrcwY

    public String getThumbnailUrl(String variant) {return "https://img.youtube.com/vi/" + trailerId + "/" + variant + ".jpg";} // e,g., https://img.youtube.com/vi/qSqVVswa420/mqdefault.jpg

    // -------------> use IS instead of GETTERS
    public boolean isFeatured() {return featured;}

    @Override
    public String toString() {return title + " (" + year + ")";}
}
