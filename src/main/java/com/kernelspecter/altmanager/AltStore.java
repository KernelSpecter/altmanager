package com.kernelspecter.altmanager;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * The saved alts, in config/altmanager.json. Usernames only: offline accounts have no password or token. Every change
 * rereads the file first and is saved right away, so two games sharing the file don't undo each other's changes.
 */
public final class AltStore {
    public enum Result { ADDED, DUPLICATE, INVALID, NOT_SAVED }

    private static final Logger LOG = LogManager.getLogger("AltManager");

    private final JsonFile<Data> file;
    private final List<String> alts = new ArrayList<String>();

    public AltStore(File file) {
        this.file = new JsonFile<Data>(file, Data.class);
    }

    public List<String> alts() {
        return Collections.unmodifiableList(alts);
    }

    /** The alt at that place in the list, or null if there is none. */
    public String at(int index) {
        return index >= 0 && index < alts.size() ? alts.get(index) : null;
    }

    /** Adds and saves the name. If it can't be saved it isn't added either. */
    public Result add(String name) {
        if (!Names.valid(name)) {
            return Result.INVALID;
        }
        if (!load()) {
            return Result.NOT_SAVED;
        }
        if (contains(name)) {
            return Result.DUPLICATE;
        }
        List<String> changed = new ArrayList<String>(alts);
        changed.add(name);
        return save(changed) ? Result.ADDED : Result.NOT_SAVED;
    }

    /** Removes the name and saves. False if that can't be saved; the name then stays in the list. */
    public boolean remove(String name) {
        if (!load()) {
            return false;
        }
        List<String> changed = new ArrayList<String>(alts);
        changed.remove(name);
        return save(changed);
    }

    /** Names differing only in case count as the same alt. */
    public boolean contains(String name) {
        for (String a : alts) {
            if (a.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /** Picks up what's in the file. Missing or damaged file: the list stays as it is. False if it can't be read. */
    public boolean load() {
        Data data;
        try {
            data = file.read();
        } catch (IOException e) {
            LOG.warn("Couldn't read the saved alts", e);
            return false;
        }
        if (data != null && data.alts != null) {
            alts.clear();
            for (String a : data.alts) {
                if (Names.valid(a) && !contains(a)) {
                    alts.add(a);
                }
            }
        }
        return true;
    }

    private boolean save(List<String> changed) {
        Data data = new Data();
        data.alts = changed;
        if (!file.write(data)) {
            return false;
        }
        alts.clear();
        alts.addAll(changed);
        return true;
    }

    private static final class Data {
        List<String> alts;
    }
}
