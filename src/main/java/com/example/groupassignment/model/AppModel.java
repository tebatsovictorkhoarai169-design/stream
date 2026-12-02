package com.example.groupassignment.model;

import javafx.beans.property.*;

public final class AppModel // holds the current state of the app in memory
{
    private final MovieCatalog catalog;
    private final PlayerModel player = new PlayerModel();
    private final ObjectProperty<Screen> screen = new SimpleObjectProperty<>(Screen.SPLASH);
    private final BooleanProperty muted = new SimpleBooleanProperty(false);
    private final StringProperty searchQuery = new SimpleStringProperty("");
    private final IntegerProperty heroIndex = new SimpleIntegerProperty(0);
    private final StringProperty activeNav = new SimpleStringProperty("Home");

    // Constructor
    public AppModel(MovieCatalog catalog) {this.catalog = catalog;/*take the catalog passed in, and save it to this class's var*/};

    // Getters (Read-only access)
    public MovieCatalog getCatalog() {return catalog;}
    public PlayerModel getPlayer() {return player;}

    // ----------------> Property Getters (for the VIEW: GUI)
    public ObjectProperty<Screen> screenProperty() {return screen;}

    public BooleanProperty mutedProperty() {return muted;}

    public StringProperty searchQueryProperty() {return searchQuery;}

    public IntegerProperty heroIndexProperty() {return heroIndex;}

    public StringProperty activeNavProperty() {return activeNav;}

    // ----------------> Getters & Setters (for the CONTROLLER: logic)
    public Screen getScreen() {return screen.get();}

    public void setScreen(Screen s) {screen.set(s);}

    public boolean isMuted() {return muted.get();}

}
