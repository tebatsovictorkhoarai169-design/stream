package com.example.groupassignment.view;

import com.example.groupassignment.model.AppModel;
import com.example.groupassignment.model.Category;
import com.example.groupassignment.model.Movie;

import com.example.groupassignment.util.Icon;
import com.example.groupassignment.util.Theme;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HomeView extends HBox
{
    private static final double GAP = 14; // Space between cards.

    private final AppModel model;
    private final ScrollPane scroll = new ScrollPane(); // Main scrollable area.
    private final VBox content = new VBox(30); // Holds everything inside the scroll.

    private final HeroBanner hero; // The big banner at top.
    private final VBox trendingHeader; // The "Trending" pill heading.
    private final VBox heroContainer; // Container around the hero banner.

    private final VBox rowsBox = new VBox(34); // Holds all category rows.
    private final Map<String, CategoryRowView> rows = new LinkedHashMap<>(); // Map of category name to row.
    private final VBox searchSection = new VBox(18); // Section shown when searching.
    private final SideBar sidebar; // Left sidebar.
    private final DoubleBinding cardWidth; // Calculated width for cards.
    private final MovieActionListener listener;
    private Timeline scrollAnim; // Animation for smooth scroll.
    private double scrollTarget = -1;

    public HomeView(AppModel model, MovieActionListener listener)
    {
        this.model = model;
        this.listener = listener;

        sidebar = new SideBar(model.getCatalog().getCategoryNames());
        hero = new HeroBanner(model.getCatalog().getFeatured());

        // --- Trending Header (Gold Pill) ---
        Label trendingTitle = new Label("Trending");

        trendingTitle.setFont(Theme.display(32));
        trendingTitle.setTextFill(Color.web("#17110F"));

        StackPane trendingPill = new StackPane(trendingTitle);

        trendingPill.setPadding(new Insets(10, 30, 10, 30));
        trendingPill.setBackground(new Background(new BackgroundFill(Theme.ribbonHorizontal(), new CornerRadii(30), Insets.EMPTY)));
        trendingPill.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        trendingHeader = new VBox(trendingPill);

        trendingHeader.setPadding(new Insets(40, 40, 10, 40));
        trendingHeader.setVisible(false);
        trendingHeader.setManaged(false);

        // Calculates how wide a card should be based on viewport.
        cardWidth = Bindings.createDoubleBinding(() ->
        {
            double w = scroll.getViewportBounds().getWidth() - 80;
            return Math.max(140, Math.floor((w - 4 * GAP) / 5.0));
        }, scroll.viewportBoundsProperty());

        HBox topBar = createTopBar();

        heroContainer = new VBox(hero);
        heroContainer.setPadding(new Insets(0, 40, 0, 40));

        // Build one row for each category.
        for (Category c : model.getCatalog().getCategories())
        {
            CategoryRowView row = new CategoryRowView(c, cardWidth, listener, true);
            rows.put(c.getName(), row);
            rowsBox.getChildren().add(row);
        }
        rowsBox.setPadding(new Insets(0, 40, 40, 40));

        // filtering
        searchSection.setPadding(new Insets(100, 40, 60, 40));
        searchSection.setMinHeight(520);
        searchSection.setVisible(false);
        searchSection.setManaged(false);

        content.getChildren().addAll(topBar, heroContainer, trendingHeader, rowsBox, searchSection);
        content.setFillWidth(true);

        scroll.setContent(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        //scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setFocusTraversable(false);
        scroll.getStyleClass().add("stream-scroll");
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setDisable(true); // FREEZE IT:
        installSmoothWheel();

        setStyle("-fx-background-color: #0A0A0C;");
        getChildren().addAll(sidebar, scroll);
        HBox.setHgrow(scroll, Priority.ALWAYS);

        // React to model changes.
        model.heroIndexProperty().addListener((o, a, b) -> hero.show(b.intValue(), true));
        model.searchQueryProperty().addListener((o, a, b) -> showSearch(b));
        model.mutedProperty().addListener((o, a, b) -> sidebar.setMuted(b));
        model.activeNavProperty().addListener((o, a, b) -> sidebar.setActive(b));
        scroll.vvalueProperty().addListener((o, a, b) -> onScrolled());

        hero.show(0, false);
    }

    public SideBar getSidebar() { return sidebar; }
    public HeroBanner getHero() { return hero; }

    // Toggles between showing the Hero banner and the Trending heading.
    public void setTrendingMode(boolean isTrending) {
        heroContainer.setVisible(!isTrending);
        heroContainer.setManaged(!isTrending);

        trendingHeader.setVisible(isTrending);
        trendingHeader.setManaged(isTrending);
    }

    public void scrollToTop() { animateScrollTo(0); }

    public void scrollToCategory(String name) {
        CategoryRowView row = rows.get(name);
        if (row != null) {
            animateScrollTo(rowsBox.getBoundsInParent().getMinY() + row.getBoundsInParent().getMinY() - 150);
        }
    }

    private HBox createTopBar() {
        HBox box = new HBox(20);
        box.setMinWidth(Region.USE_PREF_SIZE);
        box.setPadding(new Insets(30, 40, 10, 40));
        box.setAlignment(Pos.CENTER_LEFT);

        Label dropdown = new Label("Movies  \u25BE");
        dropdown.setMinWidth(Region.USE_PREF_SIZE);
        dropdown.setFont(Theme.ui(FontWeight.BOLD, 13));
        dropdown.setTextFill(Theme.WHITE);
        dropdown.setPadding(new Insets(10, 20, 10, 20));
        dropdown.setBackground(new Background(new BackgroundFill(Color.rgb(255,255,255,0.08), new CornerRadii(20), Insets.EMPTY)));
        dropdown.setCursor(Cursor.HAND);

        // Search bar.
        HBox searchBar = new HBox(12);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(10, 20, 10, 20));
        searchBar.setBackground(new Background(new BackgroundFill(Color.rgb(255,255,255,0.05), new CornerRadii(20), Insets.EMPTY)));
        searchBar.setMinWidth(150);
        searchBar.setPrefWidth(450);
        HBox.setHgrow(searchBar, Priority.ALWAYS);

        TextField searchField = new TextField();
        searchField.setPromptText("Movies, series, shows...");
        searchField.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-prompt-text-fill: rgba(255,255,255,0.4);");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.textProperty().addListener((o, a, b) -> model.searchQueryProperty().set(b));

        searchBar.getChildren().addAll(new Icon(Icon.SEARCH, 18, Theme.MUTED), searchField);

        // Volume toggle button.
        IconButton volumeBtn = new IconButton(model.isMuted() ? Icon.MUTE : Icon.VOLUME, 18);

        volumeBtn.setMinWidth(Region.USE_PREF_SIZE);
        volumeBtn.setPadding(new Insets(10));
        volumeBtn.setBackground(new Background(new BackgroundFill(Color.rgb(255,255,255,0.05), new CornerRadii(20), Insets.EMPTY)));
        volumeBtn.setOnAction(() -> {
            model.mutedProperty().set(!model.isMuted());
            volumeBtn.setIcon(model.isMuted() ? Icon.MUTE : Icon.VOLUME);
        });

        CustomButton signInBtn = new CustomButton("SIGN IN", Icon.PROFILE, CustomButton.Kind.GHOST);
        signInBtn.setMinWidth(Region.USE_PREF_SIZE);

        box.getChildren().addAll(dropdown, searchBar, volumeBtn, signInBtn);
        return box;
    }

    private double maxScroll() {
        return Math.max(1, content.getHeight() - scroll.getViewportBounds().getHeight());
    }

    // Smoothly scrolls to a pixel position.
    private void animateScrollTo(double pixelY)
    {
        double target = Math.max(0, Math.min(maxScroll(), pixelY));
        scrollTarget = target;
        if (scrollAnim != null) scrollAnim.stop();
        scrollAnim = new Timeline(new KeyFrame(Duration.millis(520),
                new KeyValue(scroll.vvalueProperty(), target / maxScroll(), Interpolator.SPLINE(0.2, 0.75, 0.2, 1))));
        scrollAnim.setOnFinished(e -> scrollTarget = -1);
        scrollAnim.play();
    }

    // Custom wheel scrolling for smooth behavior.
    private void installSmoothWheel()
    {
        scroll.addEventFilter(ScrollEvent.SCROLL, e -> {
            if (e.isShiftDown() || Math.abs(e.getDeltaX()) > Math.abs(e.getDeltaY())) return;

            // COMMENT OUT THESE TWO LINES:
            //double base = scrollTarget >= 0 ? scrollTarget : scroll.getVvalue() * maxScroll();
            //animateScrollTo(base - e.getDeltaY() * 2.2);

            e.consume();
        });
    }

    private void onScrolled() { }

    // Shows the search results section.
    private void showSearch(String query) {
        boolean searching = query != null && !query.isBlank();
        heroContainer.setVisible(!searching && !trendingHeader.isVisible());
        heroContainer.setManaged(!searching && !trendingHeader.isVisible());

        trendingHeader.setVisible(!searching && trendingHeader.isVisible());
        trendingHeader.setManaged(!searching && trendingHeader.isVisible());

        rowsBox.setVisible(!searching);
        rowsBox.setManaged(!searching);
        searchSection.setVisible(searching);
        searchSection.setManaged(searching);
        if (!searching) return;
        scroll.setVvalue(0);
        List<Movie> hits = model.getCatalog().search(query);
        searchSection.getChildren().clear();

        Label heading = new Label("Results for \u201C" + query.trim() + "\u201D");
        heading.setFont(Theme.display(24));
        heading.setTextFill(Theme.WHITE);
        searchSection.getChildren().add(heading);

        if (hits.isEmpty()) {
            Label none = new Label("No trailers match your search.");
            none.setFont(Theme.ui(FontWeight.NORMAL, 16));
            none.setTextFill(Theme.MUTED);
            searchSection.getChildren().add(none);
            return;
        }
        FlowPane grid = new FlowPane(GAP, 30);
        grid.prefWrapLengthProperty().bind(Bindings.createDoubleBinding(
                () -> 5 * cardWidth.get() + 4 * GAP + 4, cardWidth));
        for (Movie m : hits) {
            grid.getChildren().add(new MovieCardView(m, cardWidth, listener, true));
        }
        searchSection.getChildren().add(grid);
    }
}