package com.kernelspecter.altmanager;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class SpellingLogTest {
    private static final long MINUTE = 60 * 1000L;
    private static final long HOUR = 60 * MINUTE;
    private static final long TWO_DAYS = 48 * HOUR;
    private static final long NOW = 1800000000000L;

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private final Random random = new Random(1);
    private File file;
    private SpellingLog log;

    @Before
    public void setUp() {
        file = new File(tmp.getRoot(), "spellings.json");
        log = new SpellingLog(file);
    }

    @Test
    public void givesTheSameNameSpelledDifferently() {
        for (int i = 0; i < 200; i++) {
            String next = log.next("SwiftFox_48", NOW, random);
            assertNotNull(next);
            assertTrue(next, next.equalsIgnoreCase("SwiftFox_48"));
            assertFalse(next, next.equals("SwiftFox_48"));
        }
    }

    @Test
    public void goesThroughEverySpellingOnceAndThenRunsOut() {
        Set<String> seen = new HashSet<String>();
        String name = "ab1";
        log.markUsed(name, NOW);
        seen.add(name);
        for (int i = 0; i < 3; i++) {
            name = log.next(name, NOW, random);
            assertNotNull("ran out after " + seen, name);
            log.markUsed(name, NOW);
            seen.add(name);
        }
        assertEquals(new HashSet<String>(Arrays.asList("ab1", "Ab1", "aB1", "AB1")), seen);
        assertNull(log.next(name, NOW, random));
    }

    @Test
    public void aSpellingIsFreeAgainTwoDaysAfterItsLastLogin() {
        log.markUsed("A_1", NOW);
        assertNull(log.next("a_1", NOW + TWO_DAYS - 1, random));
        assertEquals("A_1", log.next("a_1", NOW + TWO_DAYS, random));
    }

    @Test
    public void loggingInAgainRestartsTheTwoDays() {
        log.markUsed("A_1", NOW);
        log.markUsed("A_1", NOW + 24 * HOUR);
        assertNull(log.next("a_1", NOW + TWO_DAYS, random));
        assertEquals("A_1", log.next("a_1", NOW + 24 * HOUR + TWO_DAYS, random));
    }

    @Test
    public void remembersAfterARestart() {
        assertTrue(log.markUsed("A_1", NOW));
        assertNull(new SpellingLog(file).next("a_1", NOW + HOUR, random));
    }

    @Test
    public void twoGamesSharingTheFileSeeEachOthersLogins() {
        SpellingLog other = new SpellingLog(file);
        log.markUsed("A_1", NOW);
        other.markUsed("B_1", NOW);
        assertNull(other.next("a_1", NOW, random));
        assertNull(log.next("b_1", NOW, random));
    }

    @Test
    public void oldLoginsAreClearedFromTheFile() throws Exception {
        log.markUsed("OldName", NOW);
        log.markUsed("NewName", NOW + TWO_DAYS);
        String json = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        assertFalse(json, json.contains("OldName"));
        assertTrue(json, json.contains("NewName"));
    }

    @Test
    public void stillRemembersThisSessionWhenTheFileCannotBeSaved() throws Exception {
        SpellingLog s = new SpellingLog(new File(tmp.newFile("blocker"), "spellings.json"));
        assertFalse(s.markUsed("A_1", NOW));
        assertNull(s.next("a_1", NOW, random));
    }

    @Test
    public void saysWhenTheNextSpellingIsFree() {
        log.markUsed("A_1", NOW);
        assertEquals("Every spelling of a_1 was used in the last 2 days. The next one is free in 1d 23h.",
                log.whyNone("a_1", NOW + HOUR));
        assertEquals("Every spelling of a_1 was used in the last 2 days. The next one is free in 5h 20m.",
                log.whyNone("a_1", NOW + TWO_DAYS - 5 * HOUR - 20 * MINUTE));
        assertEquals("Every spelling of a_1 was used in the last 2 days. The next one is free in 1m.",
                log.whyNone("a_1", NOW + TWO_DAYS - 1));
    }

    @Test
    public void aNameWithoutLettersHasNoOtherSpelling() {
        assertNull(log.next("123_456", NOW, random));
        assertEquals("123_456 has no letters, so there is no other way to spell it.", log.whyNone("123_456", NOW));
    }
}
