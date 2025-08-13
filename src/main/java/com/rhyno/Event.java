package com.rhyno;

import java.io.Serializable;

public class Event implements Serializable {
    public String id;
    public long timestamp;
    public String message;

    public Event() {}

    public Event(String id, long timestamp, String message) {
        this.id = id;
        this.timestamp = timestamp;
        this.message = message;
    }
}
