package com.example.groupassignment;

import com.example.groupassignment.controller.AppController;
import com.example.groupassignment.model.AppModel;
import com.example.groupassignment.model.MovieRepository;

import javafx.application.Application;
import javafx.stage.Stage;

public class StreamApp extends Application // inherit app class
{
    private AppController controller; //instance variable

    @Override
    public void start(Stage stage)
    {
        //pass data directly into constructor
        AppModel model = new AppModel(MovieRepository.load());// local variable

        controller = new AppController(stage, getHostServices(), model);
        controller.start();
    }

    @Override //1st override
    public void stop() // when click X to close the window
    {
        if (controller != null)
        {
            controller.shutdown();
        }
    }
}
