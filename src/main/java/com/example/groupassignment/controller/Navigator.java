package com.example.groupassignment.controller;

import com.example.groupassignment.model.Movie;

// any class implement this class, must have openPlayer() and closePlayer()
public interface Navigator
{
    void openPlayer(Movie movie);
    void closePlayer();
}
