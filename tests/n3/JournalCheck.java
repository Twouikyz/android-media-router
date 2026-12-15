package com.androidmediarouter.testdriver;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static com.androidmediarouter.testdriver.Journal.Verdict.*;

// Standalone JVM checks of the driver, without Android or a connected device.
public final class JournalCheck {
    private static final String STREAM = "process-1/0";
    private static final String FIRST = "1:pause:N3-1:10";
    private static final String PLAY = "2:play:N3-1:30";
    private static final List<String> BASE = Collections.singletonList(FIRST);
    private static final List<String> ONE = Arrays.asList(FIRST, PLAY);

    private static Journal window(String expected) {
        return new Journal(STREAM, BASE, 20, expected, "N3-1", false);
    }

    private static void check(String label, Journal.Verdict expected, Journal.Verdict actual) {
        if (actual != expected) throw new AssertionError(label + " expected " + expected + ", got " + actual);
        System.out.println(label + " " + actual);
    }

    private static void run() {
        check("silence", OK, window(null).sample(STREAM, BASE, 50, true));
        check("unique", OK, window("play").sample(STREAM, ONE, 50, true));
        check("forbidden-first-read", FORBIDDEN, window(null).sample(STREAM, ONE, 50, true));
        check("immediate", DUPLICATE, window("play").sample(STREAM,
                Arrays.asList(FIRST, PLAY, "3:play:N3-1:31"), 50, true));
        Journal delayed = window("play");
        check("not-finished", WAIT, delayed.sample(STREAM, ONE, 50, false));
        check("delayed", DUPLICATE, delayed.sample(STREAM,
                Arrays.asList(FIRST, PLAY, "3:play:N3-1:20000000030"), 21000000000L, true));
        check("sticky", DUPLICATE, delayed.sample(STREAM, ONE, 22000000000L, true));
        check("wrong-session", WRONG_TARGET, window("play").sample(STREAM,
                Arrays.asList(FIRST, "2:play:N3-2:30"), 50, true));
        check("wrong-command", WRONG_COMMAND, window("pause").sample(STREAM, ONE, 50, true));
        Journal closed = new Journal(STREAM, ONE, 40, null, "N3-1", true);
        check("after-cancel", REPLAY, closed.sample(STREAM,
                Arrays.asList(FIRST, PLAY, "3:play:N3-1:45"), 50, true));
        check("purge", LOST, window(null).sample(STREAM, Collections.emptyList(), 50, true));
        check("reset-even-if-identical", LOST, window(null).sample("process-1/1", BASE, 50, true));
        check("restart", LOST, window(null).sample("process-2/0", BASE, 50, true));
        check("prefix", LOST, window(null).sample(STREAM, Collections.singletonList("1:play:N3-1:10"), 50, true));
        check("index", LOST, window("play").sample(STREAM, Arrays.asList(FIRST, "3:play:N3-1:30"), 50, true));
        check("before-stimulus", LOST, window("play").sample(STREAM, Arrays.asList(FIRST, "2:play:N3-1:15"), 50, true));
        check("missing", MISSING, window("play").sample(STREAM, BASE, 50, true));
        check("ipc", IPC, window(null).sample(STREAM, null, 50, true));
    }

    public static void main(String[] args) {
        run();
    }
}
