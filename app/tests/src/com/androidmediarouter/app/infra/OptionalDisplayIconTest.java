package com.androidmediarouter.app.infra;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class OptionalDisplayIconTest {
    @Test void reusesOneIconAcrossFallbackRestorationAndTrackChangeWithoutChangingBaseFields() {
        Object bitmap = new Object();
        AtomicInteger loads = new AtomicInteger();
        OptionalDisplayIcon<Object> icon = new OptionalDisplayIcon<>(() -> {
            loads.incrementAndGet();
            return bitmap;
        }, message -> fail(message));
        Map<String, Object> fallback = Collections.singletonMap("title", "Media Routeur");
        Map<String, Object> restored = track("Titre restauré", "Artiste restauré", 121_000L);
        Map<String, Object> received = track("Nouveau morceau", "Nouvel artiste", null);
        List<Map<String, Object>> sent = new ArrayList<>();

        icon.publish(fallback, OptionalDisplayIconTest::decorate, sent::add);
        icon.publish(restored, OptionalDisplayIconTest::decorate, sent::add);
        icon.publish(received, OptionalDisplayIconTest::decorate, sent::add);

        assertEquals(1, loads.get());
        assertEquals(decorate(fallback, bitmap), sent.get(0));
        assertEquals(decorate(restored, bitmap), sent.get(1));
        assertEquals(decorate(received, bitmap), sent.get(2));
        assertSame(bitmap, sent.get(2).get("display-icon"));
        assertEquals(track("Titre restauré", "Artiste restauré", 121_000L), restored);
        assertEquals(track("Nouveau morceau", "Nouvel artiste", null), received);
    }

    @Test void loadFailureIsAttemptedOnlyOnceAndBaseMetadataStillPublishes() {
        AtomicInteger loads = new AtomicInteger();
        List<String> diagnostics = new ArrayList<>();
        OptionalDisplayIcon<Object> icon = new OptionalDisplayIcon<>(() -> {
            loads.incrementAndGet();
            throw new IOException("message privé");
        }, diagnostics::add);
        Map<String, Object> base = track("Morceau", "Artiste", 100_000L);
        List<Map<String, Object>> sent = new ArrayList<>();
        icon.publish(base, OptionalDisplayIconTest::decorate, sent::add);
        icon.publish(base, OptionalDisplayIconTest::decorate, sent::add);
        assertEquals(1, loads.get());
        assertEquals(2, sent.size());
        assertSame(base, sent.get(0));
        assertSame(base, sent.get(1));
        assertEquals(Collections.singletonList("Icône de session indisponible"), diagnostics);
    }

    @Test void nullDecodePublishesBaseMetadata() {
        OptionalDisplayIcon<Object> icon = new OptionalDisplayIcon<>(() -> null, ignored -> {});
        Map<String, Object> base = Collections.singletonMap("title", "Media Routeur");
        List<Map<String, Object>> sent = new ArrayList<>();
        icon.publish(base, OptionalDisplayIconTest::decorate, sent::add);
        assertSame(base, sent.get(0));
    }

    @Test void decorationFailureDisablesArtworkAndKeepsTheOriginalTrio() {
        OptionalDisplayIcon<Object> icon = new OptionalDisplayIcon<>(Object::new, ignored -> {});
        Map<String, Object> base = track("Morceau", "Artiste", 100_000L);
        List<Map<String, Object>> sent = new ArrayList<>();
        icon.publish(base, (metadata, bitmap) -> { throw new OutOfMemoryError(); }, sent::add);
        icon.publish(base, OptionalDisplayIconTest::decorate, sent::add);
        assertEquals(2, sent.size());
        assertSame(base, sent.get(0));
        assertSame(base, sent.get(1));
    }

    @Test void rejectedPublicationRetriesWithoutArtworkAndDoesNotMaskABaseFailure() {
        OptionalDisplayIcon<Object> icon = new OptionalDisplayIcon<>(Object::new, ignored -> {});
        Map<String, Object> base = track("Morceau", "Artiste", 100_000L);
        List<Map<String, Object>> sent = new ArrayList<>();
        icon.publish(base, OptionalDisplayIconTest::decorate, metadata -> {
            if (metadata.containsKey("display-icon")) throw new IllegalStateException("Bitmap refusé");
            sent.add(metadata);
        });
        assertSame(base, sent.get(0));
        IllegalStateException baseFailure = new IllegalStateException("Session indisponible");
        assertSame(baseFailure, assertThrows(IllegalStateException.class,
                () -> icon.publish(base, OptionalDisplayIconTest::decorate, metadata -> {
                    throw baseFailure;
                })));
    }

    private static Map<String, Object> track(String title, String artist, Long duration) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("title", title);
        fields.put("artist", artist);
        if (duration != null) fields.put("duration", duration);
        return Collections.unmodifiableMap(fields);
    }

    private static Map<String, Object> decorate(Map<String, Object> base, Object icon) {
        Map<String, Object> publication = new HashMap<>(base);
        publication.put("display-icon", icon);
        return publication;
    }
}
