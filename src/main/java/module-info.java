module com.example.groupassignment {
    requires javafx.controls;
    requires javafx.web;
    requires javafx.media;
    requires jdk.httpserver;   // tiny local web server that hosts the YouTube player page
    requires java.net.http;    // used by the trailer-link verifier

    exports com.example.groupassignment;
    exports com.example.groupassignment.model;
    exports com.example.groupassignment.view;
    exports com.example.groupassignment.controller;
    exports com.example.groupassignment.service;
    exports com.example.groupassignment.util;
}
