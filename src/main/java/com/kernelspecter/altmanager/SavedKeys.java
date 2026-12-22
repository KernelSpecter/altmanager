package com.kernelspecter.altmanager;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The mod's own copy of its key binds, in config/altmanager-keys.json. The game's options.txt loses them whenever
 * Minecraft runs without the mod.
 */
final class SavedKeys {
    private static final Logger LOG = LogManager.getLogger("AltManager");
    private static final int NONE = 0;

    private final JsonFile<Data> file;
    private final Map<String, Integer> saved = new TreeMap<String, Integer>();
    private final Map<String, Integer> settled = new TreeMap<String, Integer>();

    SavedKeys(File file) {
        this.file = new JsonFile<Data>(file, Data.class);
        try {
            Data data = this.file.read();
            if (data != null && data.keys != null) {
                for (Map.Entry<String, Integer> e : data.keys.entrySet()) {
                    if (e.getValue() != null) {
                        saved.put(e.getKey(), e.getValue());
                    }
                }
            }
        } catch (IOException e) {
            LOG.warn("Couldn't read the saved keys", e);
        }
    }

    /**
     * The code the key should have. The first time it's the saved one; after that a different code means the player
     * changed the key in Controls, and it is saved.
     */
    int settle(String key, int current) {
        Integer last = settled.get(key);
        if (last == null && saved.containsKey(key)) {
            current = saved.get(key);
        } else if (last == null ? current != NONE : last != current) {
            saved.put(key, current);
            Data data = new Data();
            data.keys = saved;
            file.write(data);
        }
        settled.put(key, current);
        return current;
    }

    private static final class Data {
        Map<String, Integer> keys;
    }
}
