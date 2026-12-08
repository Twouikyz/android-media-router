package com.androidmediarouter.app.model;

public enum MediaCommand {
    PLAY, PAUSE, NEXT, PREVIOUS;

    public boolean isSkip() { return this == NEXT || this == PREVIOUS; }
}
