package com.example.groupassignment.util;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.*;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Shear;


public final class Theme
{

    // ---- stage
    public static final Color BG          = Color.web("#211317"); // main app background

    // ---- accents ----------------------------------------------------------------------------
    public static final Color GOLD        = Color.web("#F0B64F"); // main highlight color
    public static final Color GOLD_LIGHT  = Color.web("#FFD5A1"); // lighter gold for hover state
    public static final Color RED         = Color.web("#E0483F"); // error/alert red
    public static final Color RED_LIGHT   = Color.web("#FF6A60"); // hover/lighter red

    // ---- text
    public static final Color WHITE       = Color.web("#F8F2EF"); // primary text (warm white, not pure #FFF)
    public static final Color MUTED       = Color.web("#C4B5B4"); // secondary text
    public static final Color MUTED_DIM   = Color.web("#8B7C7B"); // disabled text

    // Horizontal page margin used by the nav bar, hero and category rows
    public static final double MARGIN = 56;

    // Family name of the loaded display font (resolved once at class load).
    private static final String DISPLAY_FAMILY;

    // Static initializer: runs once when the class is first referenced.
    static
    {
        Font loaded = null;

        try
        {
            // Load a custom TTF from an external assets path at base size 12.
            loaded = Font.loadFont(Assets.external("fonts/RussoOne-Regular.ttf"), 12);
        }
        catch (RuntimeException ignored) {} // fall back to the system font if loading fails

        // Use the loaded font's family, or "System" if it couldn't be loaded.
        DISPLAY_FAMILY = loaded != null ? loaded.getFamily() : "System";
    }

    // Private constructor: utility class, not meant to be instantiated.
    private Theme() {}

    // Wide, heavy display face (Russo One, SIL OFL)
    public static Font display(double size) {return Font.font(DISPLAY_FAMILY, size);}

    // System UI font with explicit weight and size.
    public static Font ui(FontWeight weight, double size) {return Font.font("System", weight, size);}

    // Warm gold ribbon - primary accent everywhere
    public static LinearGradient ribbon()
    {
        // Diagonal light-gold -> gold -> dim-gold gradient.
        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#FFD5A1")),
                new Stop(0.55, Color.web("#F0B64F")),
                new Stop(1, Color.web("#B98C3E")));
    }

    // Horizontal variant of the gold ribbon gradient.
    public static LinearGradient ribbonHorizontal()
    {
        return new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#FFD5A1")),
                new Stop(1, Color.web("#B98C3E")));
    }

    /** Burgundy-to-warm-black stage gradient used on the root and player. */
    public static LinearGradient stage() {
        // Vertical top->bottom burgundy to near-black gradient.
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#641D2B")),
                new Stop(0.52, Color.web("#451923")),
                new Stop(1, Color.web("#211317")));
    }

    /** Warm spotlight overlay behind the hero backdrop. */
    public static LinearGradient spotlight() {
        // Diagonal gradient: faint warm gold near top-left, fading to transparent.
        return new LinearGradient(0.2, 0.1, 0.9, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(240, 182, 79, 0.14)),
                new Stop(0.55, Color.TRANSPARENT),
                new Stop(1, Color.TRANSPARENT));
    }

    // Build a DropShadow configured as a soft glow of the given color/radius.
    public static DropShadow glow(Color color, double radius) {
        DropShadow shadow = new DropShadow();
        shadow.setColor(color);
        shadow.setRadius(radius);
        shadow.setSpread(0.08); // small spread so glow stays soft
        return shadow;
    }

    /** Slants a node to the right, like the italic wordmark in the logo. */
    public static void slant(Node node)
    {
        Shear shear = new Shear(-0.2, 0); // negative x-shear slants right
        // Keep the pivot vertically centered as the node's height changes.
        node.layoutBoundsProperty().addListener((o, a, b) -> shear.setPivotY(b.getHeight() / 2));
        node.getTransforms().add(shear);
    }

    public static final class Icon extends Group {
        // ---- Icon path data (each is a 24x24 SVG path string) ----
        public static final String PLAY = "M8 5v14l11-7z";
        public static final String PAUSE = "M6 19h4V5H6v14zm8-14v14h4V5h-4z";
        public static final String REPLAY = "M12 5V1L7 6l5 5V7c3.31 0 6 2.69 6 6s-2.69 6-6 6-6-2.69-6-6H4c0 4.42 3.58 8 8 8s8-3.58 8-8-3.58-8-8-8z";
        public static final String VOLUME = "M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z";
        public static final String MUTE = "M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z";
        public static final String FULLSCREEN = "M7 14H5v5h5v-2H7v-3zm-2-4h2V7h3V5H5v5zm12 7h-3v2h5v-5h-2v3zM14 5v2h3v3h2V5h-5z";
        public static final String FULLSCREEN_EXIT = "M5 16h3v3h2v-5H5v2zm3-8H5v2h5V5H8v3zm6 11h2v-3h3v-2h-5v5zm2-11V5h-2v5h5V8h-3z";
        public static final String SEARCH = "M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z";
        public static final String CHEVRON_LEFT = "M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z";
        public static final String CHEVRON_RIGHT = "M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z";
        public static final String BACK = "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z";
        public static final String OPEN_EXTERNAL = "M19 19H5V5h7V3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14c1.1 0 2-.9 2-2v-7h-2v7zM14 3v2h3.59l-9.83 9.83 1.41 1.41L19 6.41V10h2V3h-7z";
        public static final String CLOSE = "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z";
        public static final String WARNING = "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z";
        public static final String COMPASS = "M12 10.9c-.61 0-1.1.49-1.1 1.1s.49 1.1 1.1 1.1c.61 0 1.1-.49 1.1-1.1s-.49-1.1-1.1-1.1zM12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm2.19 12.19L6 18l3.81-8.19L18 6l-3.81 8.19z";
        public static final String ICON_EYE = "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z";

        // The SVG path node that actually renders the shape.
        private final SVGPath path = new SVGPath();

        // Builds an icon: set path data, apply fill, scale from 24x24 to requested size.
        public Icon(String content, double size, Paint fill) {
            path.setContent(content);
            path.setFill(fill);
            double scale = size / 24.0; // icons defined at 24x24, so scale relative to that
            path.setScaleX(scale);
            path.setScaleY(scale);
            getChildren().add(path);
            setMouseTransparent(true); // clicks should hit the parent button, not the icon
        }

        // Replace the icon's shape at runtime (e.g. swap PLAY <-> PAUSE).
        public void setContent(String content) {
            path.setContent(content);
        }

        // Change the icon color at runtime.
        public void setFill(Paint fill) {
            path.setFill(fill);
        }
    }
}