package com.androidmediarouter.app.infra;

import com.androidmediarouter.app.application.MetadataCache;
import com.androidmediarouter.app.model.TrackMetadata;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UTFDataFormatException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;
import java.util.zip.CheckedOutputStream;

public final class MetadataCacheFile implements MetadataCache.Storage {
    private static final int FORMAT = 0x4D445431; // MDT1
    private final Supplier<Path> destination;

    public MetadataCacheFile(Supplier<Path> destination) { this.destination = destination; }

    @Override public TrackMetadata read() throws IOException {
        try (CheckedInputStream bytes = new CheckedInputStream(
                Files.newInputStream(destination.get()), new CRC32());
             DataInputStream input = new DataInputStream(bytes)) {
            if (input.readInt() != FORMAT) return null;
            String title = input.readUTF();
            String artist = input.readUTF();
            long duration = input.readLong();
            long checksum = bytes.getChecksum().getValue();
            if (input.readLong() != checksum || input.read() != -1 || duration < 0) return null;
            return new TrackMetadata(title, artist, duration);
        } catch (NoSuchFileException | EOFException | UTFDataFormatException absentOrCorrupt) {
            return null;
        }
    }

    @Override public void write(TrackMetadata track) throws IOException {
        Path target = destination.get();
        Path temporary = target.resolveSibling(target.getFileName() + ".new");
        try {
            try (FileOutputStream stream = new FileOutputStream(temporary.toFile());
                 CheckedOutputStream bytes = new CheckedOutputStream(stream, new CRC32());
                 DataOutputStream output = new DataOutputStream(bytes)) {
                output.writeInt(FORMAT);
                output.writeUTF(track.title);
                output.writeUTF(track.artist);
                output.writeLong(track.durationMs.orElse(0));
                output.writeLong(bytes.getChecksum().getValue());
                output.flush();
                stream.getFD().sync();
            }
            // Same-directory atomic replacement. Failure never falls back to in-place writing.
            Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException | RuntimeException error) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException | RuntimeException cleanupError) {
                error.addSuppressed(cleanupError);
            }
            throw error;
        }
    }
}
