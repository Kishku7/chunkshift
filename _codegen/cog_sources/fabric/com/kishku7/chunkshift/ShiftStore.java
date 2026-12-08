package com.kishku7.chunkshift;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Where a world's shift lives: chunkshift.properties in the world folder. It is only ever created for a
 * world that has not generated yet, from the Create New World screen or, on a dedicated server, from
 * config/chunkshift.properties.
 */
public final class ShiftStore {
    private static final String FILE = "chunkshift.properties";
    /** The name used before the mod was renamed; worlds made then still carry it. */
    private static final String OLD_FILE = "spawnshift.properties";
    private static final Logger LOG = LoggerFactory.getLogger("chunkshift");

    /** What the Create New World screen currently holds. */
    private static volatile @Nullable ChunkShift draft;
    /** The draft of the world being created right now. */
    private static volatile @Nullable ChunkShift pending;

    private ShiftStore() {
    }

    public static @Nullable ChunkShift draft() {
        return draft;
    }

    public static void setDraft(final @Nullable ChunkShift shift) {
        draft = shift;
    }

    public static void reset() {
        draft = null;
        pending = null;
    }

    public static void commitDraft() {
        pending = draft;
    }

    public static @Nullable ChunkShift forWorld(final Path worldFolder, final boolean newWorld, final boolean dedicated) {
        Path file = existing(worldFolder);
        ChunkShift shift = null;
        if (Files.exists(file)) {
            // A world saved before the Nether setting existed keeps its Nether where it is.
            shift = read(file, false);
        } else if (newWorld) {
            if (dedicated) {
                Path config = existing(FabricLoader.getInstance().getConfigDir());
                shift = Files.exists(config) ? read(config, true) : null;
            } else {
                shift = pending;
            }
            if (shift != null) {
                write(file, shift);
            }
        }
        pending = null;
        return shift;
    }

    private static Path existing(final Path folder) {
        Path file = folder.resolve(FILE);
        Path old = folder.resolve(OLD_FILE);
        return !Files.exists(file) && Files.exists(old) ? old : file;
    }

    public static void report(final String dimension, final ChunkShift shift) {
        LOG.info("{} shifted by {}, {}: original {}, {} is now at {}, {}", dimension,
                shift.offsetX(), shift.offsetZ(), shift.x(), shift.z(), shift.spawnX(), shift.spawnZ());
    }

    private static ChunkShift read(final Path file, final boolean netherDefault) {
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
        // A broken file must stop the load: generating unshifted chunks into a shifted world ruins it.
        return ChunkShift.parse(p.getProperty("x", ""), p.getProperty("y", ""), p.getProperty("z", ""),
                Boolean.parseBoolean(p.getProperty("nether", Boolean.toString(netherDefault)).trim()));
    }

    private static void write(final Path file, final ChunkShift shift) {
        Properties p = new Properties();
        p.setProperty("x", Integer.toString(shift.x()));
        p.setProperty("y", shift.y() == null ? "" : shift.y().toString());
        p.setProperty("z", Integer.toString(shift.z()));
        p.setProperty("nether", Boolean.toString(shift.nether()));
        try {
            Files.createDirectories(file.getParent());
            try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                p.store(out, "Chunk Shift: original coordinates moved to spawn. Do not change after chunks exist.");
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
}
