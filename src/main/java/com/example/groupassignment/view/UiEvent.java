package com.example.groupassignment.view;

import javafx.event.Event;
import javafx.event.EventType;
import javafx.scene.Node;

/**
 * Custom event the views fire ("something worth a sound happened"). It bubbles up the scene graph to
 * the root, where AppController turns it into a sound effect. This keeps views free of any audio code.
 */
public class UiEvent extends Event {
    public static final EventType<UiEvent> ANY = new EventType<>(Event.ANY, "STREAM_UI");
    public static final EventType<UiEvent> HOVER = new EventType<>(ANY, "STREAM_HOVER");
    public static final EventType<UiEvent> CLICK = new EventType<>(ANY, "STREAM_CLICK");
    public static final EventType<UiEvent> SWOOSH = new EventType<>(ANY, "STREAM_SWOOSH");
    public static final EventType<UiEvent> SCROLL = new EventType<>(ANY, "STREAM_SCROLL");

    public UiEvent(EventType<UiEvent> type) {
        super(type);
    }

    public static void fire(Node source, EventType<UiEvent> type) {
        Event.fireEvent(source, new UiEvent(type));
    }
}
