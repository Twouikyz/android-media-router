package com.spotify.music;

import android.app.Activity;
import android.media.MediaMetadata;
import android.media.session.*;
import android.os.*;
import java.util.ArrayList;
import static android.media.session.PlaybackState.*;
import static android.media.MediaMetadata.*;

public final class Fixture extends Activity {
    private static final ArrayList<String> events = new ArrayList<>();
    private static final String run = java.util.UUID.randomUUID().toString();
    private static int generation, epoch;
    private static Track current;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (current == null) current = new Track();
    }

    private final class Track extends MediaSession.Callback {
        final int id = ++generation;
        final MediaSession session = new MediaSession(getApplicationContext(), "N3-" + id);
        long actions = ACTION_PLAY | ACTION_PAUSE | ACTION_SKIP_TO_NEXT | ACTION_SKIP_TO_PREVIOUS;
        int state = STATE_PAUSED;
        boolean manual;
        Track extra;

        Track() {
            session.setCallback(this);
            publish(state);
            session.setActive(true);
        }

        void publish(int value) {
            state = value;
            session.setPlaybackState(new PlaybackState.Builder().setActions(actions)
                    .setState(value, 0, value == STATE_PLAYING ? 1 : 0).build());
        }

        void received(String name, int next) {
            events.add((events.size()+1) + ":" + name + ":N3-" + id + ":" + SystemClock.elapsedRealtimeNanos());
            if (!manual) publish(next);
        }

        @Override public void onPlay() { received("play", STATE_PLAYING); }
        @Override public void onPause() { received("pause", STATE_PAUSED); }
        @Override public void onSkipToNext() { received("next", state); }
        @Override public void onSkipToPrevious() { received("previous", state); }

        @Override public void onCommand(String command, Bundle args, ResultReceiver reply) {
            if (reply == null) return;
            switch (command) {
                case "read": break;
                case "clear": events.clear(); epoch++; break;
                case "manual": manual = true; break;
                case "confirm": publish(args.getInt("value")); break;
                case "actions": actions = args.getInt("value"); publish(state); break;
                case "metadata":
                    session.setMetadata(new MediaMetadata.Builder()
                            .putString(METADATA_KEY_TITLE, "Orbit" + args.getInt("value"))
                            .putString(METADATA_KEY_ARTIST, "N3")
                            .putLong(METADATA_KEY_DURATION, 42000).build());
                    break;
                case "add": extra = new Track(); break;
                case "disable": extra.session.setActive(false); break;
                case "replace":
                    extra.session.release();
                    session.release();
                    current = new Track();
                    break;
                default: reply.send(1, null); return;
            }
            Bundle result = new Bundle();
            result.putString("stream", android.os.Process.myPid() + "/" + run + "/" + epoch);
            result.putString("generation", "N3-" + id);
            result.putStringArrayList("events", new ArrayList<>(events));
            reply.send(0, result);
        }
    }
}
