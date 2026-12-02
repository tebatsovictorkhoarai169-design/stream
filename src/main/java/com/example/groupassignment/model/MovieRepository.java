package com.example.groupassignment.model;

import com.example.groupassignment.util.Assets;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MovieRepository // this class read "movies.csv" file.
{
    private static final String FILE = "data/movies.csv";

    private MovieRepository() {}// constructor

    public static MovieCatalog load() // main method
    {
        Map<String, Category> byName = new LinkedHashMap<>(); // MAPS datatype: groups movies by their categories

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new java.io.ByteArrayInputStream(Assets.bytes(FILE)), StandardCharsets.UTF_8)))
        {
            String line;
            int lineNo = 0;

            // keep reading the lines until the readline() returns null
            while ((line = reader.readLine()) != null)
            {
                lineNo++; // increment the line counter
                line = line.trim(); // remove any extra space before line and after it

                if (line.isEmpty() || line.startsWith("#")) {continue;}

                String[] p = line.split("\\|", 8); // limit of lines 8

                if (p.length < 8) {throw new IllegalStateException(FILE + " line " + lineNo + ": expected 8 fields");}

                // creating new movie object in this FORMAT: p[0]category| p[1]tittle| p[2]yr| p[3]rating| p[4]minutes| p[5]youtubeId| p[6]featured| p[7]synopsis
                Movie movie = new Movie(p[1].trim(), p[0].trim(), Integer.parseInt(p[2].trim()), p[3].trim(),
                        Integer.parseInt(p[4].trim()), p[5].trim(), Boolean.parseBoolean(p[6].trim()), p[7].trim());

                byName.computeIfAbsent(movie.getCategory(), Category::new).add(movie);
            }
        }
        catch (IOException e) {throw new IllegalStateException("Cannot read " + FILE, e);}

        return new MovieCatalog(new ArrayList<>(byName.values())); // put them in the list on the App
    }
}
