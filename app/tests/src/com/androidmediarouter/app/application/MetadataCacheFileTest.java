package com.androidmediarouter.app.application;

import com.androidmediarouter.app.infra.MetadataCacheFile;
import com.androidmediarouter.app.model.TrackMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

final class MetadataCacheFileTest {
    @TempDir Path directory;

    @Test void firstWriteAndReplacementRestoreExactlyOneTrioAcrossInstances() throws IOException {
        Path path = directory.resolve("track.bin");
        MetadataCacheFile cache = new MetadataCacheFile(() -> path);
        assertNull(cache.read());
        TrackMetadata first = new TrackMetadata("Camélia", "別", 330_000);
        cache.write(first);
        assertEquals(first, new MetadataCacheFile(() -> path).read());
        TrackMetadata second = new TrackMetadata("Autre titre", null);
        cache.write(second);
        assertEquals(second, new MetadataCacheFile(() -> path).read());
        try (Stream<Path> files = Files.list(directory)) {
            assertEquals(1, files.count());
        }
    }

    @Test void allTextCombinationsRoundTripWithAndWithoutDuration() throws IOException {
        Path path = directory.resolve("track.bin");
        MetadataCacheFile cache = new MetadataCacheFile(() -> path);
        for (String title : new String[] { null, "Titre" }) {
            for (String artist : new String[] { null, "Artiste" }) {
                for (long duration : new long[] { 0, 181_552 }) {
                    TrackMetadata track = new TrackMetadata(title, artist, duration);
                    cache.write(track);
                    TrackMetadata restored = cache.read();
                    assertEquals(track, restored);
                    assertEquals(title == null ? "Titre inconnu" : title, restored.title);
                    assertEquals(artist == null ? "Artiste inconnu" : artist, restored.artist);
                }
            }
        }
        TrackMetadata unknown = new TrackMetadata(null, null);
        cache.write(unknown);
        assertEquals(unknown, cache.read(), "Un trio inconnu n’est pas un cache absent");
    }

    @Test void corruptedOrTruncatedDataIsIgnoredAndCanBeReplaced() throws IOException {
        Path path = directory.resolve("track.bin");
        MetadataCacheFile cache = new MetadataCacheFile(() -> path);
        TrackMetadata track = new TrackMetadata("Piste", "Artiste", 100_000);
        cache.write(track);
        byte[] bytes = Files.readAllBytes(path);
        Files.write(path, Arrays.copyOf(bytes, bytes.length - 1));
        assertNull(cache.read());
        bytes[6] ^= 1; // Change a title byte without invalidating the binary framing.
        Files.write(path, bytes);
        assertNull(cache.read(), "Le contrôle d’intégrité détecte aussi un fichier complet altéré");
        cache.write(track);
        assertEquals(track, cache.read());
    }

    @Test void uncommittedStagingFileIsIgnoredAndWriteFailurePreservesPreviousRecord() throws IOException {
        Path path = directory.resolve("track.bin");
        Path staging = directory.resolve("track.bin.new");
        MetadataCacheFile cache = new MetadataCacheFile(() -> path);
        TrackMetadata staged = new TrackMetadata("Non validé", "Artiste");
        new MetadataCacheFile(() -> staging).write(staged);
        assertNull(cache.read(), "Le fichier temporaire n’est jamais une source de restauration");
        TrackMetadata old = new TrackMetadata("Durable", "Artiste", 142_000);
        cache.write(old);
        char[] tooLong = new char[65_536];
        Arrays.fill(tooLong, 'x');
        assertThrows(IOException.class, () -> cache.write(new TrackMetadata(new String(tooLong), "Artiste")));
        assertEquals(old, cache.read());
        assertFalse(Files.exists(staging));
    }

    @Test void unknownFormatAndTrailingBytesInvalidateTheWholeRecord() throws IOException {
        Path path = directory.resolve("track.bin");
        MetadataCacheFile cache = new MetadataCacheFile(() -> path);
        TrackMetadata track = new TrackMetadata("A", "B", 1);
        cache.write(track);
        byte[] valid = Files.readAllBytes(path);
        byte[] otherFormat = valid.clone();
        otherFormat[0] ^= 1;
        Files.write(path, otherFormat);
        assertNull(cache.read());
        Files.write(path, Arrays.copyOf(valid, valid.length + 1));
        assertNull(cache.read());
        cache.write(track);
        assertEquals(track, new MetadataCacheFile(() -> path).read());
    }

    @Test void negativeStoredDurationIsRejectedEvenWithMatchingChecksum() throws IOException {
        Path path = directory.resolve("track.bin");
        MetadataCacheFile cache = new MetadataCacheFile(() -> path);
        cache.write(new TrackMetadata("A", "B", 1));
        byte[] bytes = Files.readAllBytes(path);
        // MDT1 ends with two longs: duration and CRC32 of all preceding data.
        java.nio.ByteBuffer record = java.nio.ByteBuffer.wrap(bytes);
        record.putLong(bytes.length - 16, -1L);
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(bytes, 0, bytes.length - 8);
        record.putLong(bytes.length - 8, crc.getValue());
        Files.write(path, bytes);
        assertNull(cache.read());
    }
}
