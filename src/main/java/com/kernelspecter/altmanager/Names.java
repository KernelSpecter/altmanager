package com.kernelspecter.altmanager;

import java.util.Random;

/** Minecraft username rules, and random names for the Random button. */
public final class Names {
    private static final String[] ADJECTIVES = {
            "Swift", "Silent", "Lucky", "Frosty", "Crimson", "Shadow", "Brave", "Clever", "Wild", "Mellow",
            "Rapid", "Sneaky", "Golden", "Stormy", "Cosmic", "Fuzzy", "Quiet", "Bold", "Icy", "Rusty",
            "Turbo", "Hollow", "Sleepy", "Toxic", "Neon", "Royal", "Grumpy", "Salty", "Mystic", "Lazy",
            "Dizzy", "Epic", "Spicy", "Feral", "Lunar", "Solar", "Hasty", "Jolly", "Savage", "Tiny"};
    private static final String[] NOUNS = {
            "Fox", "Wolf", "Otter", "Falcon", "Tiger", "Raven", "Panda", "Cobra", "Moose", "Lynx",
            "Badger", "Hawk", "Shark", "Bison", "Gecko", "Koala", "Viper", "Crane", "Moth", "Yak",
            "Dragon", "Knight", "Ninja", "Wizard", "Pirate", "Archer", "Ghost", "Reaper", "Miner", "Hunter",
            "Potato", "Waffle", "Cookie", "Noodle", "Pickle", "Comet", "Blaze", "Storm", "Ember", "Pixel"};
    private static final String[] FIRST_NAMES = {
            "Jake", "Emma", "Liam", "Noah", "Mia", "Alex", "Ryan", "Lily", "Max", "Zoe",
            "Ethan", "Lucas", "Ella", "Tyler", "Ruby", "Oscar", "Leo", "Chloe", "Finn", "Maya",
            "Dylan", "Aaron", "Kevin", "Nina", "Toby", "Sam", "Jonas", "Clara", "Hugo", "Ivy"};
    private static final String[] BEFORE = {"Its", "Not", "The", "Mr", "Im", "Real"};
    private static final String[] AFTER = {"PvP", "MC", "YT", "Plays", "HD", "Gaming"};
    private static final String[] CLAN = {"v", "z", "i"};
    private static final String[] STARTS = {
            "Z", "K", "V", "Dr", "Kr", "Th", "M", "N", "R", "Sh", "T", "L", "Br", "X", "J", "Gr"};
    private static final String[] MIDDLES = {"l", "r", "v", "x", "nd", "rk", "z", "m", "lth", "st", "n", "k"};
    private static final String[] ENDS = {"a", "o", "ix", "en", "us", "or", "yn", "ar", "eth", "is", "ion", "ex"};
    private static final String VOWELS = "aeiouy";
    private static final String LEET_FROM = "aeiost";
    private static final String LEET_TO = "431057";
    private static final int STYLES = 10;

    private Names() {}

    /** 3-16 letters, digits or underscores: what Minecraft and servers accept. */
    public static boolean valid(String name) {
        return name != null && name.matches("[A-Za-z0-9_]{3,16}");
    }

    /** A valid name in one of ten styles, each as likely as the others. */
    public static String random(Random r) {
        int style = r.nextInt(STYLES);
        String name;
        do {
            name = inStyle(style, r);
        } while (!valid(name));
        return name;
    }

    private static String inStyle(int style, Random r) {
        String adjective = pick(ADJECTIVES, r);
        String noun = pick(NOUNS, r);
        switch (style) {
            case 0: // SwiftFox482
                return adjective + noun + r.nextInt(1000);
            case 1: // swift_fox, Swift_Fox
                return r.nextBoolean() ? (adjective + "_" + noun).toLowerCase() : adjective + "_" + noun;
            case 2: // falcon4821
                return noun.toLowerCase() + (10 + r.nextInt(9990));
            case 3: // xX_Falcon_Xx, xXFalconXx
                return r.nextBoolean() ? "xX_" + noun + "_Xx" : "xX" + noun + "Xx";
            case 4: // ItsFalcon
                return pick(BEFORE, r) + noun;
            case 5: // FalconPvP
                return noun + pick(AFTER, r);
            case 6: // Jake_2009, Emma2011
                return pick(FIRST_NAMES, r) + (r.nextBoolean() ? "_" : "") + (2000 + r.nextInt(15));
            case 7: // Zorvexa
                return madeUp(r);
            case 8: // F4lc0n
                return leet(r.nextBoolean() ? noun : adjective + noun, r);
            default: // zSwiftFox
                return pick(CLAN, r) + adjective + noun;
        }
    }

    private static String madeUp(Random r) {
        StringBuilder name = new StringBuilder(pick(STARTS, r));
        for (int i = 1 + r.nextInt(2); i > 0; i--) {
            name.append(VOWELS.charAt(r.nextInt(VOWELS.length()))).append(pick(MIDDLES, r));
        }
        return name.append(pick(ENDS, r)).toString();
    }

    /** Swaps about half the letters that look like a digit for that digit. */
    private static String leet(String word, Random r) {
        StringBuilder name = new StringBuilder(word);
        for (int i = 0; i < word.length(); i++) {
            int digit = LEET_FROM.indexOf(word.charAt(i));
            if (digit >= 0 && r.nextBoolean()) {
                name.setCharAt(i, LEET_TO.charAt(digit));
            }
        }
        return name.toString();
    }

    private static String pick(String[] from, Random r) {
        return from[r.nextInt(from.length)];
    }
}
