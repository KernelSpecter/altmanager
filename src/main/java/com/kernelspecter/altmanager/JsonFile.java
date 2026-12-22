package com.kernelspecter.altmanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** One object stored as a JSON file in the config folder. */
final class JsonFile<T> {
    private static final Logger LOG = LogManager.getLogger("AltManager");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final File file;
    private final Class<T> type;

    JsonFile(File file, Class<T> type) {
        this.file = file;
        this.type = type;
    }

    /**
     * Null if there is no file, or if it's damaged (it is then kept as {@code <name>.bad}).
     *
     * @throws IOException if the file is there but can't be read right now, so it must not be overwritten
     */
    T read() throws IOException {
        if (!file.isFile()) {
            return null;
        }
        String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        try {
            return GSON.fromJson(json, type);
        } catch (JsonParseException e) {
            File bad = new File(file.getPath() + ".bad");
            bad.delete();
            boolean moved = file.renameTo(bad);
            LOG.warn(file + " is damaged" + (moved ? "; kept it as " + bad.getName() : ""), e);
            return null;
        }
    }

    /** Writes a new file and swaps it in, so a crash halfway can't damage the old one. False if it couldn't. */
    boolean write(T data) {
        Path temp = null;
        try {
            Path target = file.getAbsoluteFile().toPath();
            Files.createDirectories(target.getParent());
            temp = Files.createTempFile(target.getParent(), file.getName(), ".tmp");
            Files.write(temp, GSON.toJson(data).getBytes(StandardCharsets.UTF_8));
            Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            LOG.error("Couldn't save " + file, e);
            if (temp != null) {
                temp.toFile().delete();
            }
            return false;
        }
    }
}
