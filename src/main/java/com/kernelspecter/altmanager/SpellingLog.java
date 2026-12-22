package com.kernelspecter.altmanager;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * When each spelling (upper/lower case) of a name last logged in to a server, in config/altmanager-spellings.json, and
 * the pick of one that hasn't in the last two days. Older logins are cleared. Two games can share the file.
 */
public final class SpellingLog {
    private static final Logger LOG = LogManager.getLogger("AltManager");
    private static final long MINUTE = 60 * 1000L;
    private static final long HOLD = 2 * 24 * 60 * MINUTE;
    /** 65536 spellings; Minecraft names aren't longer than this anyway. */
    private static final int MAX_LETTERS = 16;

    private final JsonFile<Data> file;
    private final Map<String, Long> lastLogin = new TreeMap<String, Long>();

    public SpellingLog(File file) {
        this.file = new JsonFile<Data>(file, Data.class);
    }

    /** Starts the two days for this exact spelling. False if it's only remembered until the game closes. */
    public boolean markUsed(String name, long now) {
        boolean readable = refresh(now);
        lastLogin.put(name, now);
        Data data = new Data();
        data.lastLogin = lastLogin;
        return readable && file.write(data);
    }

    /** A random spelling of the name, other than this one, that is free to use. Null if there is none. */
    public String next(String current, long now, Random random) {
        refresh(now);
        int count = 1 << Math.min(letters(current), MAX_LETTERS);
        int start = random.nextInt(count);
        for (int i = 0; i < count; i++) {
            String name = spell(current, (start + i) % count);
            if (!name.equals(current) && !lastLogin.containsKey(name)) {
                return name;
            }
        }
        return null;
    }

    /** Why {@link #next} has nothing to give for this name. */
    public String whyNone(String current, long now) {
        if (letters(current) == 0) {
            return current + " has no letters, so there is no other way to spell it.";
        }
        long wait = HOLD;
        for (Map.Entry<String, Long> e : lastLogin.entrySet()) {
            if (e.getKey().equalsIgnoreCase(current) && !e.getKey().equals(current)) {
                wait = Math.min(wait, e.getValue() + HOLD - now);
            }
        }
        return "Every spelling of " + current + " was used in the last 2 days. The next one is free in "
                + duration(wait) + ".";
    }

    /** Adds what another game has logged since, and clears logins that are two days old. */
    private boolean refresh(long now) {
        boolean readable = true;
        try {
            Data data = file.read();
            if (data != null && data.lastLogin != null) {
                for (Map.Entry<String, Long> e : data.lastLogin.entrySet()) {
                    Long known = lastLogin.get(e.getKey());
                    if (e.getValue() != null && (known == null || known < e.getValue())) {
                        lastLogin.put(e.getKey(), e.getValue());
                    }
                }
            }
        } catch (IOException e) {
            LOG.warn("Couldn't read the used spellings", e);
            readable = false;
        }
        for (Iterator<Long> it = lastLogin.values().iterator(); it.hasNext();) {
            if (now - it.next() >= HOLD) {
                it.remove();
            }
        }
        return readable;
    }

    /** Bit n of the mask makes the name's nth letter upper case. */
    private static String spell(String name, int mask) {
        StringBuilder out = new StringBuilder(name);
        int letter = 0;
        for (int i = 0; i < name.length() && letter < MAX_LETTERS; i++) {
            if (isLetter(name.charAt(i))) {
                boolean upper = (mask >> letter++ & 1) == 1;
                out.setCharAt(i, upper ? Character.toUpperCase(name.charAt(i)) : Character.toLowerCase(name.charAt(i)));
            }
        }
        return out.toString();
    }

    private static int letters(String name) {
        int n = 0;
        for (int i = 0; i < name.length(); i++) {
            if (isLetter(name.charAt(i))) {
                n++;
            }
        }
        return n;
    }

    private static boolean isLetter(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
    }

    /** "1d 23h", "5h 20m" or "3m", rounded up to a minute. */
    private static String duration(long ms) {
        long minutes = (ms + MINUTE - 1) / MINUTE;
        long hours = minutes / 60;
        if (hours >= 24) {
            return hours / 24 + "d " + hours % 24 + "h";
        }
        return hours > 0 ? hours + "h " + minutes % 60 + "m" : minutes + "m";
    }

    private static final class Data {
        Map<String, Long> lastLogin;
    }
}
