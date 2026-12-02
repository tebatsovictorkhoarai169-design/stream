package com.example.groupassignment.util;

import javafx.scene.image.Image;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/** Loads files from src/main/resources/assets. */
public final class Assets {
    private static final String ROOT = "/assets/";

    private Assets() {
    }

    public static URL url(String path) {
        return Assets.class.getResource(ROOT + path);
    }

    public static boolean exists(String path) {
        return url(path) != null;
    }

    public static String external(String path) {
        URL u = url(path);
        if (u == null) {
            throw new IllegalStateException("Missing asset: " + path);
        }
        return u.toExternalForm();
    }

    public static Image image(String path) {
        return new Image(external(path));
    }

    public static byte[] bytes(String path) {
        try (InputStream in = Assets.class.getResourceAsStream(ROOT + path)) {
            if (in == null) {
                throw new IllegalStateException("Missing asset: " + path);
            }
            return in.readAllBytes();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read asset " + path, e);
        }
    }
}
