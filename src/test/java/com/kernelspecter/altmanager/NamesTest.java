package com.kernelspecter.altmanager;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Random;
import org.junit.Test;

public class NamesTest {
    @Test
    public void followsMinecraftsRules() {
        assertTrue(Names.valid("abc"));
        assertTrue(Names.valid("Some_Name_123456"));
        assertFalse(Names.valid("ab"));
        assertFalse(Names.valid("Some_Name_1234567"));
        assertFalse(Names.valid("bad name"));
        assertFalse(Names.valid("bad-name"));
        assertFalse(Names.valid("näme"));
        assertFalse(Names.valid(""));
        assertFalse(Names.valid(null));
    }

    @Test
    public void randomNamesAreAlwaysValid() {
        Random r = new Random(42);
        for (int i = 0; i < 5000; i++) {
            String n = Names.random(r);
            assertTrue(n, Names.valid(n));
        }
    }

    @Test
    public void randomNamesComeInManyStyles() {
        String[] styles = {
                "[A-Z][a-z]+[A-Z][a-z]+\\d{1,3}", // SwiftFox482
                "[a-z]+_[a-z]+", // swift_fox
                "[a-z]+\\d{2,4}", // falcon4821
                "xX_?[A-Z][a-z]+_?Xx", // xX_Falcon_Xx
                "(Its|Not|The|Mr|Im|Real)[A-Z][a-z]+", // ItsFalcon
                "[A-Z][a-z]+(PvP|MC|YT|Plays|HD|Gaming)", // FalconPvP
                "[A-Z][a-z]+_?20[01]\\d", // Jake_2009
                "[A-Z][a-z]+", // Zorvexa, made up
                "[A-Za-z]*[a-zA-Z][013457][a-z][A-Za-z0-9]*", // F4lc0n
                "[vzi][A-Z][a-z]+[A-Z][a-z]+", // zSwiftFox
        };
        int[] seen = new int[styles.length];
        Random r = new Random(7);
        for (int i = 0; i < 5000; i++) {
            String name = Names.random(r);
            for (int s = 0; s < styles.length; s++) {
                if (name.matches(styles[s])) {
                    seen[s]++;
                }
            }
        }
        for (int s = 0; s < styles.length; s++) {
            assertTrue(styles[s] + " came up " + seen[s] + " times in 5000", seen[s] > 100);
        }
    }
}
