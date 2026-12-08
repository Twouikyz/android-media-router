package com.androidmediarouter.app.infra;

import android.media.session.PlaybackState;
import com.androidmediarouter.app.model.PlaybackState.Phase;

final class AndroidPlayback {
    private AndroidPlayback() {}

    static com.androidmediarouter.app.model.PlaybackState read(PlaybackState state) {
        if (state == null) return com.androidmediarouter.app.model.PlaybackState.UNKNOWN;
        Phase phase;
        switch (state.getState()) {
            case PlaybackState.STATE_PLAYING: phase = Phase.PLAYING; break;
            case PlaybackState.STATE_PAUSED: phase = Phase.PAUSED; break;
            case PlaybackState.STATE_STOPPED: phase = Phase.STOPPED; break;
            case PlaybackState.STATE_BUFFERING: phase = Phase.BUFFERING; break;
            case PlaybackState.STATE_CONNECTING: phase = Phase.CONNECTING; break;
            default: phase = Phase.UNKNOWN;
        }
        long actions = state.getActions();
        long time = state.getLastPositionUpdateTime();
        float speed = state.getPlaybackSpeed();
        if (phase == Phase.PAUSED || phase == Phase.STOPPED || !Float.isFinite(speed)) speed = 0;
        return new com.androidmediarouter.app.model.PlaybackState(phase,
                (actions & PlaybackState.ACTION_PLAY) != 0, (actions & PlaybackState.ACTION_PAUSE) != 0,
                (actions & PlaybackState.ACTION_SKIP_TO_NEXT) != 0,
                (actions & PlaybackState.ACTION_SKIP_TO_PREVIOUS) != 0,
                time == 0 ? PlaybackState.PLAYBACK_POSITION_UNKNOWN : state.getPosition(), speed, time);
    }

    static PlaybackState write(com.androidmediarouter.app.model.PlaybackState state) {
        int phase;
        switch (state.phase) {
            case PLAYING: phase = PlaybackState.STATE_PLAYING; break;
            case PAUSED: phase = PlaybackState.STATE_PAUSED; break;
            case STOPPED: phase = PlaybackState.STATE_STOPPED; break;
            case BUFFERING: phase = PlaybackState.STATE_BUFFERING; break;
            case CONNECTING: phase = PlaybackState.STATE_CONNECTING; break;
            default: phase = PlaybackState.STATE_NONE;
        }
        long actions = (state.play ? PlaybackState.ACTION_PLAY : 0)
                | (state.pause ? PlaybackState.ACTION_PAUSE : 0)
                | (state.isStable() && state.next ? PlaybackState.ACTION_SKIP_TO_NEXT : 0)
                | (state.isStable() && state.previous ? PlaybackState.ACTION_SKIP_TO_PREVIOUS : 0);
        return new PlaybackState.Builder().setActions(actions)
                .setState(phase, state.position, state.speed, state.updatedAt).build();
    }
}
