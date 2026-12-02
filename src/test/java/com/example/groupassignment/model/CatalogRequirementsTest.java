package com.example.groupassignment.model;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Executable version of the brief's data requirements (rubric items 3 and 4). */
class CatalogRequirementsTest {

    private final MovieCatalog catalog = MovieRepository.load();

    @Test
    void hasAtLeastThreeCategories() {
        assertTrue(catalog.getCategories().size() >= 3);
    }

    @Test
    void everyCategoryHasAtLeastEightMovies() {
        for (Category c : catalog.getCategories()) {
            assertTrue(c.getMovies().size() >= 8, c.getName() + " has only " + c.getMovies().size());
        }
    }

    @Test
    void everyMovieHasATrailerIdAndTitle() {
        Set<String> ids = new HashSet<>();
        for (Category c : catalog.getCategories()) {
            for (Movie m : c.getMovies()) {
                assertFalse(m.getTitle().isBlank());
                assertTrue(m.getTrailerId().matches("[A-Za-z0-9_-]{11}"), m.getTitle() + " has a malformed YouTube id");
                assertTrue(ids.add(m.getTrailerId()), "duplicate trailer id for " + m.getTitle());
            }
        }
    }

    @Test
    void searchFindsByTitleAndGenre() {
        assertFalse(catalog.search("dune").isEmpty());
        assertFalse(catalog.search("horror").isEmpty());
        assertTrue(catalog.search("zzzzzz").isEmpty());
    }

    @Test
    void featuredListIsNotEmpty() {
        assertFalse(catalog.getFeatured().isEmpty());
    }
}
