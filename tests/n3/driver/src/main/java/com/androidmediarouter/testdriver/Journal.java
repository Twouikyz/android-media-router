package com.androidmediarouter.testdriver;

import java.util.ArrayList;
import java.util.List;

// One window, one immutable baseline, at most one expected delivery.
final class Journal {
    enum Verdict {
        WAIT, OK, FORBIDDEN, DUPLICATE, REPLAY, WRONG_TARGET, WRONG_COMMAND,
        MISSING, LOST, IPC
    }

    private final String stream;
    private final List<String> seen;
    private final String expected;
    private final String target;
    private final long stimulus;
    private final boolean replay;
    private boolean received;
    private Verdict failure;

    Journal(String stream, List<String> baseline, long stimulus,
            String expected, String target, boolean replay) {
        if (stream == null || stream.isEmpty() || baseline == null || stimulus < 0)
            throw new IllegalArgumentException("Invalid baseline");
        this.stream = stream;
        this.seen = new ArrayList<>(baseline);
        this.stimulus = stimulus;
        this.expected = expected;
        this.target = target;
        this.replay = replay;
        long previous = -1;
        for (int i = 0; i < seen.size(); i++) {
            long time = timestamp(seen.get(i), i + 1);
            if (time <= previous || time > stimulus) throw new IllegalArgumentException("Invalid J0");
            previous = time;
        }
    }

    private static long timestamp(String event, int index) {
        if (event == null || !event.matches(index + ":(play|pause|next|previous):N3-[1-9][0-9]*:[0-9]+"))
            return -1;
        try {
            return Long.parseLong(event.substring(event.lastIndexOf(':') + 1));
        } catch (NumberFormatException invalid) {
            return -1;
        }
    }

    private Verdict reject(Verdict reason) {
        failure = reason;
        return reason;
    }

    Verdict sample(String id, List<String> events, long now, boolean last) {
        if (failure != null) return failure;
        if (events == null) return reject(Verdict.IPC);
        if (!stream.equals(id) || events.size() < seen.size()
                || !seen.equals(events.subList(0, seen.size()))) return reject(Verdict.LOST);
        for (int i = seen.size(); i < events.size(); i++) {
            String event = events.get(i);
            long time = timestamp(event, i + 1);
            if (time < stimulus || time > now || (i > 0 && time <= timestamp(events.get(i - 1), i)))
                return reject(Verdict.LOST);
            String[] fields = event.split(":");
            if (!target.equals(fields[2])) return reject(Verdict.WRONG_TARGET);
            if (expected == null) return reject(replay ? Verdict.REPLAY : Verdict.FORBIDDEN);
            if (!expected.equals(fields[1])) return reject(Verdict.WRONG_COMMAND);
            if (received) return reject(Verdict.DUPLICATE);
            seen.add(event);
            received = true;
        }
        if (!last) return Verdict.WAIT;
        if (expected != null && !received) return reject(Verdict.MISSING);
        return Verdict.OK;
    }
}
